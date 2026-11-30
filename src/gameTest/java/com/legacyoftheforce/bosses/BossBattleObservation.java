package com.legacyoftheforce.bosses;

import java.util.List;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** Observes real effects on controlled native targets; never drives the production combat controller. */
final class BossBattleObservation {
    final IlumBossEntity boss;
    final List<ServerPlayer> actors;
    CompoundTag phaseTwo = new CompoundTag(), signature = new CompoundTag();
    final ListTag damage = new ListTag();
    private Vec3 vaultStart;
    private boolean phaseTwoDamage, signatureDamage;
    boolean signatureStarted;

    BossBattleObservation(IlumBossEntity boss, List<ServerPlayer> actors) { this.boss = boss; this.actors = actors; }
    static BossAttack signature(BossKind kind) {
        return switch (kind) {
            case GUARDIAN -> BossAttack.HEAVY; case FROST_LORD -> BossAttack.NOVA;
            case WANDERING_KNIGHT -> BossAttack.CROSSCUT; case DESERT_EXILE -> BossAttack.SAND_RING;
            case NATURE_KEEPER -> BossAttack.CANOPY_WAVE; case NIGHT_ASSASSIN -> BossAttack.AMBUSH;
            case RUINS_PROTECTOR -> BossAttack.RUIN_BREAKER; case FLAME_LORD -> BossAttack.ERUPTION;
            case FORCE_HERMIT -> BossAttack.MIRE_WAVE; case ILLUSION_MASTER -> BossAttack.SHADOW_CHORUS;
            case TEMPLE_GUARDIAN -> BossAttack.TEMPLE_WAVE; case RELIC_LORD -> BossAttack.RELIC_STORM;
        };
    }
    private CompoundTag state() { return boss.saveWithoutId(new CompoundTag()).getCompound("lotfBoss"); }
    private CompoundTag evidence(String effect) {
        var result = new CompoundTag(); result.putString("effect", effect); result.putLong("tick", boss.worldTime());
        result.put("boss", boss.saveWithoutId(new CompoundTag()));
        result.putInt("objects", boss.serverLevel().getEntitiesOfClass(ArenaIceEntity.class, BossArenaService.bounds(boss.altar()), e -> e.isAlive() && boss.getUUID().equals(e.owner())).size());
        result.putInt("illusions", boss.serverLevel().getEntitiesOfClass(ArenaIllusionEntity.class, BossArenaService.bounds(boss.altar()), e -> e.isAlive() && boss.getUUID().equals(e.owner())).size());
        return result;
    }
    void damage(LivingDamageEvent.Post event) {
        if (!actors.contains(event.getEntity()) || event.getSource().getEntity() != boss || event.getNewDamage() <= 0) return;
        var state = state();
        boolean specialTwo = boss.phase() == 2 && switch (boss.kind()) {
            case ILLUSION_MASTER -> boss.attack() == BossAttack.MENTAL_SPIKE;
            case RELIC_LORD -> boss.attack() == BossAttack.RELIC_DRAIN;
            default -> false;
        };
        boolean specialThree = boss.phase() == 3 && (boss.attack() == signature(boss.kind()) || switch (boss.kind()) {
            case FLAME_LORD -> state.getCompound("volcanicCombat").getList("zones", Tag.TAG_COMPOUND).stream().anyMatch(raw -> ((CompoundTag) raw).getString("action").equals("ERUPTION"));
            case ILLUSION_MASTER -> state.getCompound("swampCombat").getInt("chorusTicks") > 0;
            case RELIC_LORD -> state.getCompound("sacredCombat").getInt("channelTicks") > 0 && state.getCompound("sacredCombat").getString("channelAction").equals("RELIC_STORM");
            default -> false;
        });
        phaseTwoDamage |= specialTwo; signatureDamage |= specialThree;
        var entry = new CompoundTag(); entry.putUUID("target", event.getEntity().getUUID()); entry.putFloat("amount", event.getNewDamage());
        entry.putInt("phase", boss.phase()); entry.putString("attack", boss.attack().name()); entry.putBoolean("phaseTwoEffect", specialTwo);
        entry.putBoolean("signatureEffect", specialThree); entry.putLong("tick", boss.worldTime()); damage.add(entry);
        if (specialThree && signature.isEmpty()) signature = evidence(signature(boss.kind()).name());
    }
    void tick() {
        if (boss.phase() == 3 && boss.attack() == signature(boss.kind()) && boss.windup() > 0) signatureStarted = true;
        if (boss.phase() != 2 || !phaseTwo.isEmpty()) return;
        var state = state(); var capture = evidence("pending"); boolean observed = false; String effect;
        switch (boss.kind()) {
            case GUARDIAN, FROST_LORD -> { effect = "arena_objects"; observed = capture.getInt("objects") > 0; }
            case WANDERING_KNIGHT -> {
                effect = "vault_displacement";
                if (boss.attack() == BossAttack.VAULT && boss.windup() == 1) vaultStart = boss.position();
                if (vaultStart != null && boss.attack() == BossAttack.NONE && boss.position().distanceToSqr(vaultStart) > .04) {
                    observed = true; capture.putDouble("displacementSquared", boss.position().distanceToSqr(vaultStart));
                }
            }
            case DESERT_EXILE -> { effect = "sandstorm"; observed = state.getCompound("desertCombat").getInt("stormTicks") > 0; }
            case NATURE_KEEPER -> { effect = "root_snare"; observed = !state.getCompound("forestCombat").getList("rootRecovery", Tag.TAG_COMPOUND).isEmpty(); }
            case NIGHT_ASSASSIN -> { effect = "shadow_double"; observed = capture.getInt("illusions") > 0; }
            case RUINS_PROTECTOR, FLAME_LORD -> {
                effect = boss.kind() == BossKind.RUINS_PROTECTOR ? "TERRAIN_SEAL" : "HEAT_POOL";
                final String expected = effect;
                observed = state.getCompound("volcanicCombat").getList("zones", Tag.TAG_COMPOUND).stream().anyMatch(raw -> ((CompoundTag) raw).getString("action").equals(expected));
            }
            case FORCE_HERMIT -> { effect = "perception_trial"; observed = state.getCompound("swampCombat").getInt("trialTicks") > 0 && capture.getInt("illusions") > 0; }
            case ILLUSION_MASTER -> { effect = "mental_spike_damage"; observed = phaseTwoDamage; }
            case TEMPLE_GUARDIAN -> { effect = "temple_ward"; observed = state.getCompound("sacredCombat").getInt("wardTicks") > 0 && capture.getInt("objects") > 0; }
            case RELIC_LORD -> { effect = "relic_drain_damage"; observed = phaseTwoDamage && (state.getCompound("sacredCombat").getInt("drainPhases") & 4) != 0; }
            default -> throw new IllegalStateException("Unspecified boss effect");
        }
        if (observed) { capture.putString("effect", effect); phaseTwo = capture; }
    }
    boolean phaseTwoComplete() { return !phaseTwo.isEmpty(); }
    boolean signatureComplete() { return signatureStarted && signatureDamage && !signature.isEmpty(); }
}
