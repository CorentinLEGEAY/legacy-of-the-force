package com.legacyoftheforce.force;

import com.legacyoftheforce.core.api.*;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.SpectralArrow;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A paid directional defense using the collision shapes of real, transactionally held blocks. */
final class DebrisShieldController {
    static final String POWER = "legacyoftheforce:debris_shield";
    private static final int MAX_SHAPES = 256;
    private final PlayerProgressService progress;
    private final ProtectedWorldService protection;
    private final Function<ServerPlayer, List<AABB>> cover;
    private final BiConsumer<ServerPlayer, UUID> committed;
    private final Map<UUID, Lease> leases = new LinkedHashMap<>();
    private record Lease(ResourceKey<Level> dimension, long end, int remaining) {}
    private long sweepTick = Long.MIN_VALUE;
    private int sweeps;

    DebrisShieldController(PlayerProgressService progress, ProtectedWorldService protection,
                          Function<ServerPlayer, List<AABB>> cover, BiConsumer<ServerPlayer, UUID> committed) {
        this.progress = progress; this.protection = protection; this.cover = cover; this.committed = committed;
    }

    ForceResult check(ServerPlayer actor, PowerDefinition definition) {
        if (!leases.containsKey(actor.getUUID()) && leases.size() >= ForceConfig.DEBRIS_SHIELDS.get()) return ForceResult.no("budget");
        double radius = Math.min(definition.range(), ForceRules.range(progress, actor));
        return cover.apply(actor).stream().anyMatch(shape -> shape.getCenter().distanceToSqr(actor.getEyePosition()) <= radius * radius)
                ? ForceResult.yes("debris_armed") : ForceResult.no("debris_needs_blocks");
    }

    void begin(ServerPlayer actor, PowerDefinition definition) {
        leases.put(actor.getUUID(), new Lease(actor.level().dimension(),
                actor.server.overworld().getGameTime() + definition.duration(), (int)Math.clamp(definition.magnitude(), 1, 40)));
    }

    /** Called before the native arrow tick, so a block several ticks before the victim still intercepts. */
    boolean beforeArrow(AbstractArrow arrow) {
        if (!(arrow.level() instanceof ServerLevel world) || !world.getServer().isSameThread() || leases.isEmpty()
                || arrow.isRemoved() || arrow.inGround || arrow.isNoPhysics()
                || !(arrow instanceof Arrow || arrow instanceof SpectralArrow)
                || arrow.pickup != AbstractArrow.Pickup.DISALLOWED || !(arrow.getOwner() instanceof Mob owner)) return false;
        var start = arrow.position(); var end = start.add(arrow.getDeltaMovement());
        if (!Double.isFinite(start.lengthSqr()) || !Double.isFinite(end.lengthSqr())
                || start.distanceToSqr(end) <= 1e-10 || start.distanceToSqr(end) > 1024) return false;
        long now = world.getServer().overworld().getGameTime();
        if (sweepTick != now) { sweepTick = now; sweeps = 0; }
        if (++sweeps > ForceConfig.DEBRIS_RAY_BUDGET.get()) return false;
        var definition = progress.power(POWER); if (definition.isEmpty()) return false;
        var def = definition.get();
        ServerPlayer defender = null; Vec3 nearest = null;
        double nativeCollision = Double.NaN;
        for (var entry : List.copyOf(leases.entrySet())) {
            var actor = world.getServer().getPlayerList().getPlayer(entry.getKey()); var lease = entry.getValue();
            if (!valid(actor, lease, now) || actor.level() != world || !(owner instanceof Enemy || owner.getTarget() == actor)) continue;
            double radius = Math.min(def.range(), ForceRules.range(progress, actor));
            var envelope = actor.getBoundingBox().inflate(radius);
            if (!envelope.contains(start) && envelope.clip(start, end).isEmpty()) continue;
            if (!MobForceController.loadedRay(actor, start, end)) continue;
            // Defer this native query until a loaded, eligible shield is near the flight segment.
            if (Double.isNaN(nativeCollision)) nativeCollision = firstNativeCollision(arrow, start, end);
            var shapes = cover.apply(actor); if (shapes.size() > MAX_SHAPES) continue;
            for (var shape : shapes) {
                if (shape.getCenter().distanceToSqr(actor.getEyePosition()) > radius * radius) continue;
                var hit = shape.contains(start) ? Optional.of(start) : shape.clip(start, end);
                // Native impacts win ties. A block behind a victim must not erase the victim's hit.
                if (hit.isPresent() && hit.get().distanceToSqr(start) >= nativeCollision) continue;
                if (hit.isEmpty() || !protection.mayModify(actor, world, BlockPos.containing(hit.get()), ModificationKind.MOVE_THROUGH)) continue;
                if (nearest == null || hit.get().distanceToSqr(start) < nearest.distanceToSqr(start)) {
                    defender = actor; nearest = hit.get();
                }
            }
        }
        if (defender == null) return false;
        var lease = leases.get(defender.getUUID());
        if (lease == null || !valid(defender, lease, now)) return false;
        double cost = ForceConfig.DEBRIS_HIT_COST.get() * ForceRules.distanceCost(defender, nearest)
                * progress.mastery(defender.getUUID(), POWER).energyMultiplier() * CrystalAffinityAccess.get(defender).advancedCost();
        if (!progress.trySpendForceEnergy(defender.getUUID(), cost)) { end(defender); return false; }
        int remaining = lease.remaining() - 1;
        if (remaining == 0) leases.remove(defender.getUUID());
        else leases.put(defender.getUUID(), new Lease(lease.dimension(), lease.end(), remaining));
        // Only non-recoverable mob arrows are consumed: never a player's arrow, potion, trident or explosive.
        arrow.discard();
        world.sendParticles(ParticleTypes.CRIT, nearest.x, nearest.y, nearest.z, 4, .08, .08, .08, .01);
        defender.displayClientMessage(Component.translatable("force.legacyoftheforce.debris_blocked", remaining), true);
        committed.accept(defender, owner.getUUID());
        return true;
    }

    /** Squared flight distance to the first native obstacle; this query never applies an impact. */
    static double firstNativeCollision(AbstractArrow arrow, Vec3 start, Vec3 end) {
        var obstacle = arrow.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, arrow));
        var limit = obstacle.getLocation();
        double distance = obstacle.getType() == HitResult.Type.MISS ? Double.POSITIVE_INFINITY : start.distanceToSqr(limit);
        var entityHit = arrow.findHitEntity(start, limit);
        if (entityHit == null) return distance;
        // The native helper returns an EntityHitResult at the entity centre, not at the ray entry.
        // Its collision expansion is 0.3F in the pinned ProjectileUtil implementation.
        var contact = entityHit.getEntity().getBoundingBox().inflate((double)0.3F).clip(start, limit);
        return Math.min(distance, contact.map(start::distanceToSqr).orElse(0d));
    }

    private boolean valid(ServerPlayer actor, Lease lease, long now) {
        return actor != null && actor.isAlive() && !actor.hasDisconnected() && !actor.isRemoved() && !actor.isSpectator() && !actor.isFakePlayer()
                && PlayerInventoryHooks.ready(actor) && actor.level().dimension().equals(lease.dimension())
                && now < lease.end() && lease.remaining() > 0 && progress.hasLearnedPower(actor.getUUID(), POWER);
    }

    void tick(MinecraftServer server) {
        long now = server.overworld().getGameTime();
        for (var entry : List.copyOf(leases.entrySet())) {
            var actor = server.getPlayerList().getPlayer(entry.getKey());
            if (!valid(actor, entry.getValue(), now) || cover.apply(actor).isEmpty()) {
                if (actor == null) leases.remove(entry.getKey()); else end(actor);
            }
        }
    }
    private void end(ServerPlayer actor) {
        if (leases.remove(actor.getUUID()) != null && !actor.hasDisconnected())
            actor.displayClientMessage(Component.translatable("force.legacyoftheforce.debris_ended"), true);
    }
    void cancel(UUID actor) { leases.remove(actor); }
    int diagnosticLeases() { return leases.size(); }
    void stop() { leases.clear(); sweepTick = Long.MIN_VALUE; sweeps = 0; }

    static List<AABB> shapes(BlockState state, ServerLevel world, BlockPos source, Vec3 origin) {
        if (!Double.isFinite(origin.lengthSqr())) return List.of();
        var local = state.getCollisionShape(world, source).toAabbs();
        if (local.size() > 16) return List.of();
        var result = new ArrayList<AABB>();
        for (var shape : local) {
            var moved = shape.move(origin);
            var cells = BlockPos.betweenClosedStream(moved).iterator();
            while (cells.hasNext()) {
                var cell = cells.next();
                if (!world.isInWorldBounds(cell) || !world.hasChunkAt(cell)) return List.of();
            }
            result.add(moved);
        }
        return List.copyOf(result);
    }
}
