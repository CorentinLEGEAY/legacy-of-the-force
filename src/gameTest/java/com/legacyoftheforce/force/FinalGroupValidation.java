package com.legacyoftheforce.force;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.api.PlayerInventoryHooks;
import com.legacyoftheforce.core.api.RuntimeDiagnostics;
import com.legacyoftheforce.core.config.ServerConfig;
import com.legacyoftheforce.core.operation.*;
import com.legacyoftheforce.rpg.ProgressAttachments;
import com.legacyoftheforce.rpg.ProgressEvents;
import com.mojang.brigadier.arguments.LongArgumentType;
import java.lang.management.ManagementFactory;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** One finite native-socket journey followed by an owned process cut and a separate recovery boot. */
@EventBusSubscriber(modid = "legacyoftheforce")
public final class FinalGroupValidation {
    private static final Map<MinecraftServer, Session> SESSIONS = new IdentityHashMap<>();
    private static final AABB AREA = new AABB(188, 65, 188, 220, 80, 220);
    private static final BlockPos LOG = new BlockPos(200, 68, 204);
    private static final BlockPos DEPOSIT = new BlockPos(200, 67, 197);
    private static final List<BlockPos> THREE = List.of(LOG, LOG.east(), LOG.east().south());
    private static final List<BlockPos> DESTINATION = List.of(DEPOSIT, DEPOSIT.south(), DEPOSIT.south().west());
    private enum Stage {
        FACE, GRAB, HELD_VIEW, ROTATE, ROTATED_VIEW, FARTHER, FAR_VIEW, NEARER, NEAR_VIEW,
        FACE_DROP, DROP, DEPOSIT_VIEW, REGRAB_FACE, REGRAB, AIM_THROW, THROW, LAND,
        THROW_VIEW, FACE32, GRAB32, HELD32_VIEW, ARM_CUT, RECOVERY_VIEW, FINISH
    }
    private static final class Session {
        final MinecraftServer server;
        final Path root;
        final long started;
        final boolean recovery;
        final List<ServerPlayer> actors = new ArrayList<>();
        final Set<BlockPos> sources32 = new LinkedHashSet<>();
        final Map<Long, UUID> pending = new LinkedHashMap<>();
        final ListTag sockets = new ListTag(), initialPlayers = new ListTag(), frames = new ListTag(), damage = new ListTag();
        final CompoundTag proof = new CompoundTag();
        CompoundTag old;
        Stage stage;
        long sequence, entered;
        boolean finished;
        UUID target;
        double initialDistance, farDistance, nearDistance, initialEnergy;
        Session(MinecraftServer server, Path root, boolean recovery) {
            this.server = server; this.root = root; this.recovery = recovery; started = now();
            for (int x = 208; x < 212; x++) for (int y = 67; y < 69; y++) for (int z = 200; z < 204; z++)
                sources32.add(new BlockPos(x, y, z));
        }
        long now() { return server.overworld().getGameTime(); }
        void action(int role, String kind, String value) {
            long id = ++sequence; pending.put(id, actors.get(role).getUUID());
            actors.get(role).sendSystemMessage(Component.literal("LOTF_FINAL_ACTION " + id + " " + kind + " " + value));
        }
        void both(String kind, String value) { for (int i = 0; i < 2; i++) action(i, kind, value); }
        void stage(Stage next) { stage = next; entered = now(); LegacyOfTheForce.LOGGER.info("FINAL_GROUP_STEP {}", next); }
    }
    private static boolean enabled() { return Boolean.getBoolean("lotf.validation.finalGroups"); }
    private static void require(boolean valid, String message) { if (!valid) throw new IllegalStateException(message); }

    @SubscribeEvent public static void commands(RegisterCommandsEvent event) {
        if (!enabled()) return;
        event.getDispatcher().register(Commands.literal("lotf_final_ack")
                .then(Commands.argument("sequence", LongArgumentType.longArg(1, 10000)).executes(ctx -> {
                    var actor = ctx.getSource().getPlayerOrException(); var s = SESSIONS.get(actor.server);
                    long id = LongArgumentType.getLong(ctx, "sequence");
                    if (s == null || !actor.getUUID().equals(s.pending.get(id))) return 0;
                    s.pending.remove(id); return 1;
                })));
    }
    @SubscribeEvent public static void start(ServerStartedEvent event) throws Exception {
        if (!enabled()) return;
        var server = event.getServer(); var root = server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        boolean recovery = !System.getProperty("lotf.validation.groupRecoveryFrom", "").isEmpty();
        require(server.isDedicatedServer() && server.getPort() == 25589
                && root.getParent().getFileName().toString().startsWith("run-final-")
                && !Boolean.getBoolean("lotf.validation.finalCampaign"), "Exclusive isolated native group scope required");
        require(ServerConfig.MAX_ENERGY.get() == 10000 && ServerConfig.ENERGY_REGEN_PER_SECOND.get() == 0
                && ForceConfig.HOLD_DISTANCE.get() == 3 && ForceConfig.HOLD_DISTANCE_STEP.get() == .5
                && ForceConfig.GROUP_DAMAGE_CAP.get() == 12, "Declared reserve, distance defaults and impact cap required");
        require(!Files.exists(root.resolve("validation/final-group-recovery.nbt")), "Preserve prior recovery evidence");
        var s = new Session(server, root, recovery);
        if (recovery) {
            s.old = AtomicNbtFile.read(root.resolve("validation/final-group-cut.nbt"), 4 * 1024 * 1024);
            require(s.old.getBoolean("checkpointReady") && s.old.getBoolean("journeyObserved")
                    && s.old.getList("sockets", Tag.TAG_COMPOUND).size() == 2, "Original held checkpoint required");
            s.target = s.old.getUUID("target");
        } else require(!Files.exists(root.resolve("validation/final-group-cut.nbt")), "Fresh group fixture required");
        s.proof.putInt("schemaVersion", 1); s.proof.putString("source", System.getProperty("lotf.validation.source", ""));
        s.proof.putLong("pid", ProcessHandle.current().pid());
        s.proof.putLong("jvmStartedEpochMillis", ManagementFactory.getRuntimeMXBean().getStartTime());
        s.proof.putString("world", root.toString()); s.proof.putBoolean("recovery", recovery);
        s.proof.putString("scope", "two_native_sockets_declared_level100_energy10000_group_journey_and_held32_cut");
        SESSIONS.put(server, s);
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event) { SESSIONS.remove(event.getServer()); }
    @SubscribeEvent public static void damage(LivingDamageEvent.Post event) {
        if (!(event.getEntity().level() instanceof net.minecraft.server.level.ServerLevel level)) return;
        var s = SESSIONS.get(level.getServer());
        if (s == null || s.target == null || !event.getEntity().getUUID().equals(s.target)) return;
        var row = new CompoundTag(); row.putFloat("damage", event.getNewDamage()); row.putLong("gameTime", s.now());
        if (event.getSource().getEntity() != null) row.putUUID("actor", event.getSource().getEntity().getUUID());
        row.putString("type", event.getSource().getMsgId()); s.damage.add(row);
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {
        var s = SESSIONS.get(event.getServer()); if (s == null || s.finished) return;
        try {
            require(s.now() - s.started < 8000, "Finite grouped journey deadline exceeded");
            if (s.actors.isEmpty()) {
                if (!PlayerInventoryHooks.ready(s.server.getPlayerList().getPlayerByName("FinalOne"))
                        || !PlayerInventoryHooks.ready(s.server.getPlayerList().getPlayerByName("FinalTwo"))) return;
                if (s.recovery && !(s.server.overworld().getEntity(s.target) instanceof IronGolem)) return;
                bind(s);
                if (s.recovery) beginRecovery(s); else initialize(s);
                return;
            }
            require(s.server.getPlayerCount() == 2 && s.actors.stream().allMatch(PlayerInventoryHooks::ready), "Both original native sockets must stay ready");
            require(s.now() - s.entered < 1200, "Group stage deadline exceeded: " + s.stage);
            if (!s.pending.isEmpty()) return;
            switch (s.stage) {
                case FACE -> { s.action(0, "command", "lotf force group"); s.stage(Stage.GRAB); }
                case GRAB -> {
                    requireGroup(s, 3); require(energy(s) < s.initialEnergy, "Real selection must spend energy");
                    frame(s, "held"); s.initialDistance = pivotDistance(s); s.both("group_snapshot", "held 3"); s.stage(Stage.HELD_VIEW);
                }
                case HELD_VIEW -> { s.action(0, "command", "lotf force rotate"); s.stage(Stage.ROTATE); }
                case ROTATE -> {
                    requireGroup(s, 3); require(logState(s).getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Z, "Actual log state must rotate X to Z");
                    frame(s, "rotated"); s.both("group_snapshot", "rotated 3"); s.stage(Stage.ROTATED_VIEW);
                }
                case ROTATED_VIEW -> { s.action(0, "command", "lotf force farther"); s.stage(Stage.FARTHER); }
                case FARTHER -> {
                    requireGroup(s, 3); s.farDistance = pivotDistance(s);
                    require(s.farDistance > s.initialDistance + .35, "Farther intention must move the native held group");
                    frame(s, "farther"); s.both("group_snapshot", "farther 3"); s.stage(Stage.FAR_VIEW);
                }
                case FAR_VIEW -> { s.action(0, "command", "lotf force nearer"); s.stage(Stage.NEARER); }
                case NEARER -> {
                    requireGroup(s, 3); s.nearDistance = pivotDistance(s);
                    require(s.nearDistance < s.farDistance - .35 && Math.abs(s.nearDistance - s.initialDistance) < .15,
                            "Nearer intention must reverse the native distance adjustment");
                    frame(s, "nearer"); s.both("group_snapshot", "nearer 3"); s.stage(Stage.NEAR_VIEW);
                }
                case NEAR_VIEW -> { s.both("face", "200.5 67.5 197.5"); s.stage(Stage.FACE_DROP); }
                case FACE_DROP -> {
                    if (s.now() - s.entered < 100) return;
                    s.action(0, "command", "lotf force drop"); s.stage(Stage.DROP);
                }
                case DROP -> {
                    requireEmpty(s); var world = s.server.overworld();
                    require(THREE.stream().allMatch(p -> world.getBlockState(p).isAir()), "Original three sources must be empty after deposit");
                    require(world.getBlockState(DEPOSIT).is(Blocks.OAK_LOG)
                            && world.getBlockState(DEPOSIT).getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Z
                            && DESTINATION.subList(1, 3).stream().allMatch(p -> world.getBlockState(p).is(Blocks.DIRT)), "Disjoint oriented L deposit must retain exactly its states");
                    frame(s, "deposited"); s.both("group_snapshot", "deposited 0"); s.stage(Stage.DEPOSIT_VIEW);
                }
                case DEPOSIT_VIEW -> { s.action(0, "face", "200.5 67.5 197.5"); s.stage(Stage.REGRAB_FACE); }
                case REGRAB_FACE -> { s.action(0, "command", "lotf force group"); s.stage(Stage.REGRAB); }
                case REGRAB -> {
                    requireGroup(s, 3); s.both("face", "200.5 66.2 207.5"); s.stage(Stage.AIM_THROW);
                }
                case AIM_THROW -> {
                    if (s.now() - s.entered < 100) return;
                    requireGroup(s, 3); s.proof.putDouble("energyBeforeThrow", energy(s));
                    frame(s, "before_throw"); s.action(0, "group_flight", "0"); s.action(1, "group_flight", "1"); s.stage(Stage.THROW);
                }
                case THROW -> {
                    require(energy(s) < s.proof.getDouble("energyBeforeThrow"), "Real projection must spend energy"); s.stage(Stage.LAND);
                }
                case LAND -> {
                    if (s.now() - s.entered < 80) return;
                    requireEmpty(s); require(s.damage.size() == 1, "Exactly one real impact event required");
                    var hit = s.damage.getCompound(0); var target = target(s);
                    require(hit.hasUUID("actor") && hit.getUUID("actor").equals(s.actors.getFirst().getUUID())
                            && hit.getFloat("damage") > 0 && hit.getFloat("damage") <= ForceConfig.GROUP_DAMAGE_CAP.get() + .001
                            && target.getHealth() < 100 && Math.abs(100 - target.getHealth() - hit.getFloat("damage")) < .01,
                            "Physical impact must be capped, attributed and reflected in native health");
                    var settled = settled(s); requireSettled(settled); s.proof.put("settled", settled); s.proof.putFloat("targetHealth", target.getHealth());
                    frame(s, "thrown"); s.both("group_snapshot", "thrown 0"); s.stage(Stage.THROW_VIEW);
                }
                case THROW_VIEW -> { s.both("face", "208.5 67.5 200.5"); s.stage(Stage.FACE32); }
                case FACE32 -> { s.action(0, "command", "lotf force group"); s.stage(Stage.GRAB32); }
                case GRAB32 -> {
                    if (s.now() - s.entered < 220) return;
                    requireGroup(s, 32); frame(s, "held32"); s.both("group_snapshot", "held32 32"); s.stage(Stage.HELD32_VIEW);
                }
                case HELD32_VIEW -> { s.both("group_arm_cut", ""); s.stage(Stage.ARM_CUT); }
                case ARM_CUT -> cut(s);
                case RECOVERY_VIEW -> finishRecovery(s);
                case FINISH -> { }
            }
        } catch (Exception failure) { fail(s, failure); }
    }

    private static void bind(Session s) {
        for (int role = 0; role < 2; role++) {
            var actor = s.server.getPlayerList().getPlayerByName(role == 0 ? "FinalOne" : "FinalTwo");
            var connection = actor.connection.getConnection();
            require(!connection.isMemoryConnection() && connection.getRemoteAddress() instanceof InetSocketAddress address
                    && address.getAddress().isLoopbackAddress() && !s.server.getPlayerList().isOp(actor.getGameProfile())
                    && actor.gameMode.getGameModeForPlayer() == GameType.SURVIVAL, "Real non-OP loopback survival socket required");
            var row = new CompoundTag(); row.putUUID("owner", actor.getUUID()); row.putString("name", actor.getGameProfile().getName());
            row.putString("remote", connection.getRemoteAddress().toString()); row.putBoolean("memory", false); row.putBoolean("operator", false);
            s.sockets.add(row); s.actors.add(actor);
        }
        require(!s.sockets.getCompound(0).getString("remote").equals(s.sockets.getCompound(1).getString("remote")), "Distinct native sockets required");
    }
    private static void initialize(Session s) throws Exception {
        var world = s.server.overworld();
        world.setDayTime(6000); world.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, s.server);
        world.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, s.server);
        for (int x = 188; x < 220; x++) for (int z = 188; z < 220; z++) {
            var floor = new BlockPos(x, 64, z); world.getChunkAt(floor); world.setBlockAndUpdate(floor, Blocks.BEDROCK.defaultBlockState());
            for (int y = 1; y <= 16; y++) world.setBlockAndUpdate(floor.above(y), Blocks.AIR.defaultBlockState());
        }
        world.setBlockAndUpdate(LOG, Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
        for (var p : THREE.subList(1, 3)) world.setBlockAndUpdate(p, Blocks.DIRT.defaultBlockState());
        for (var p : s.sources32) world.setBlockAndUpdate(p, Blocks.DIRT.defaultBlockState());
        var target = EntityType.IRON_GOLEM.create(world); require(target != null, "Native impact target required");
        target.setPos(200.5, 65, 207.5); target.setNoAi(true); target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100); target.setHealth(100);
        require(world.addFreshEntity(target), "Native impact target publication required"); s.target = target.getUUID();
        for (int role = 0; role < 2; role++) {
            var actor = s.actors.get(role); require(actor.getInventory().isEmpty(), "Fresh initial inventory required");
            actor.teleportTo(world, 200.5 + 7 * role, 65, 200.5, Set.of(), 0, 0); actor.setDeltaMovement(Vec3.ZERO); actor.resetFallDistance();
            var progress = actor.getData(ProgressAttachments.PLAYER_PROGRESS); var tag = progress.serializeNBT(actor.registryAccess());
            tag.putInt("level", 100); tag.putInt("skillPoints", 99); tag.putDouble("maxForceEnergy", 10000); tag.putDouble("forceEnergy", 10000);
            progress.deserializeNBT(actor.registryAccess(), tag); ProgressEvents.sync(actor);
            s.initialPlayers.add(new VerifiedPlayerSaveBarrier().persist(actor));
        }
        s.initialEnergy = energy(s); s.proof.put("fixtureWorld", settled(s));
        s.both("face", "200.5 68.5 204.5"); s.stage(Stage.FACE);
    }
    private static List<Display.BlockDisplay> displays(Session s) {
        return s.server.overworld().getEntitiesOfClass(Display.BlockDisplay.class, AREA, e -> !e.isRemoved());
    }
    private static CompoundTag metrics(Session s) {
        var values = RuntimeDiagnostics.snapshot(s.server); require(values.unavailable().isEmpty(), "All diagnostics available");
        var result = new CompoundTag(); values.values().forEach(result::putLong); return result;
    }
    private static void requireGroup(Session s, int count) throws Exception {
        var m = metrics(s); var journal = journal(s).list();
        require(displays(s).size() == count && m.getLong("force.moving_blocks") == count && m.getLong("force.group_sessions") == 1
                && journal.size() == 1 && journal.getFirst().phase().equals("HELD")
                && journal.getFirst().payload().getList("members", Tag.TAG_COMPOUND).size() == count, "One native group, journal and exact member count required");
    }
    private static void requireEmpty(Session s) throws Exception {
        var m = metrics(s); require(displays(s).isEmpty() && m.getLong("force.moving_blocks") == 0
                && m.getLong("force.group_sessions") == 0 && journal(s).list().isEmpty(), "No native group projection, lease or journal may remain");
    }
    private static DurableOperationStore journal(Session s) throws Exception {
        return new DurableOperationStore(s.root.resolve("data/legacyoftheforce/block_groups"), ForceConfig.JOURNAL_BUDGET.get());
    }
    private static double energy(Session s) { return s.actors.getFirst().getData(ProgressAttachments.PLAYER_PROGRESS).snapshot().forceEnergy(); }
    private static IronGolem target(Session s) {
        var entity = s.server.overworld().getEntity(s.target); require(entity instanceof IronGolem && entity.isAlive(), "Original native impact target required"); return (IronGolem) entity;
    }
    private static net.minecraft.world.level.block.state.BlockState logState(Session s) {
        for (var display : displays(s)) {
            var raw = display.saveWithoutId(new CompoundTag()); var state = NbtUtils.readBlockState(s.server.overworld().holderLookup(net.minecraft.core.registries.Registries.BLOCK), raw.getCompound("block_state"));
            if (state.is(Blocks.OAK_LOG)) return state;
        }
        throw new IllegalStateException("Exactly one native log display required");
    }
    private static double pivotDistance(Session s) {
        var logs = displays(s).stream().filter(display -> display.saveWithoutId(new CompoundTag()).getCompound("block_state").getString("Name").equals("minecraft:oak_log")).toList();
        require(logs.size() == 1, "Unique log pivot required"); return s.actors.getFirst().getEyePosition().distanceTo(logs.getFirst().position().add(.5, .5, .5));
    }
    private static ListTag settled(Session s) {
        var rows = new ListTag(); var world = s.server.overworld();
        for (int x = 188; x < 220; x++) for (int y = 65; y < 80; y++) for (int z = 188; z < 220; z++) {
            var p = new BlockPos(x, y, z); if (s.sources32.contains(p)) continue;
            var state = world.getBlockState(p); if (state.isAir()) continue;
            var row = new CompoundTag(); row.putIntArray("pos", new int[]{x, y, z}); row.put("state", NbtUtils.writeBlockState(state)); rows.add(row);
        }
        return rows;
    }
    private static void requireSettled(ListTag rows) {
        int logs = 0, dirt = 0;
        for (var tag : rows) { var state = ((CompoundTag) tag).getCompound("state");
            if (state.getString("Name").equals("minecraft:oak_log") && state.getCompound("Properties").getString("axis").equals("z")) logs++;
            else if (state.getString("Name").equals("minecraft:dirt")) dirt++;
        }
        require(rows.size() == 3 && logs == 1 && dirt == 2, "Exactly one rotated log and two dirt blocks must survive projection");
    }
    private static void frame(Session s, String label) throws Exception {
        var row = new CompoundTag(); row.putString("label", label); row.putLong("gameTime", s.now()); row.putDouble("energy", energy(s));
        var entities = new ListTag(); for (var display : displays(s)) entities.add(display.saveWithoutId(new CompoundTag()));
        row.put("displays", entities); row.put("metrics", metrics(s)); row.put("settled", settled(s)); s.frames.add(row);
    }
    private static ListTag savedPlayers(Session s) throws Exception {
        var rows = new ListTag(); for (var actor : s.actors) rows.add(new VerifiedPlayerSaveBarrier().persist(actor)); return rows;
    }
    private static CompoundTag stable(CompoundTag raw) {
        var result = new CompoundTag(); var attachments = raw.getCompound("neoforge:attachments");
        for (var key : List.of("legacyoftheforce:player_progress", "legacyoftheforce:learned_powers", "legacyoftheforce:power_mastery"))
            if (attachments.contains(key)) result.put(key, attachments.get(key).copy());
        for (var key : List.of("Inventory", "EnderItems")) if (raw.contains(key)) result.put(key, raw.get(key).copy());
        return result;
    }
    private static void commonProof(Session s) {
        s.proof.put("sockets", s.sockets); s.proof.put("initialPlayers", s.initialPlayers); s.proof.put("frames", s.frames); s.proof.put("damage", s.damage);
        s.proof.putUUID("target", s.target); s.proof.putDouble("initialDistance", s.initialDistance);
        s.proof.putDouble("farDistance", s.farDistance); s.proof.putDouble("nearDistance", s.nearDistance);
    }
    private static void cut(Session s) throws Exception {
        requireGroup(s, 32); require(s.sources32.stream().noneMatch(p -> s.server.overworld().getBlockState(p).is(Blocks.DIRT)), "All32 sources must be reserved before cut");
        requireSettled(settled(s)); require(s.proof.getList("settled", Tag.TAG_COMPOUND).equals(settled(s)), "Earlier projected states unchanged before cut");
        s.server.saveEverything(true, true, true); requireGroup(s, 32); commonProof(s);
        s.proof.put("cutPlayers", savedPlayers(s)); s.proof.put("cutMetrics", metrics(s));
        var entries = journal(s).list(); var wal = entries.getFirst(); var record = BlockGroupRecord.read(wal.id(), wal.payload(), s.server);
        s.proof.putUUID("operation", wal.id()); s.proof.putString("operationPhase", wal.phase()); s.proof.put("operationPayload", wal.payload());
        var sources = new ListTag(); for (var member : record.members()) {
            var row = new CompoundTag(); var p = member.source(); row.putIntArray("pos", new int[]{p.getX(), p.getY(), p.getZ()}); row.put("state", NbtUtils.writeBlockState(member.state())); sources.add(row);
        }
        s.proof.put("sources32", sources); s.proof.putBoolean("journeyObserved", true); s.proof.putBoolean("checkpointReady", true);
        s.proof.putBoolean("passed", false); s.proof.putString("stage", "HELD32_BEFORE_OWNED_PROCESS_CUT");
        AtomicNbtFile.write(s.root.resolve("validation/final-group-cut.nbt"), s.proof, 4 * 1024 * 1024);
        Files.writeString(s.root.resolve("validation/final-group-cut-pid.txt"), Long.toString(ProcessHandle.current().pid()), StandardOpenOption.CREATE_NEW);
        s.finished = true;
        LegacyOfTheForce.LOGGER.info("FINAL_GROUP_CUT_READY pid={}", ProcessHandle.current().pid());
        Thread.sleep(15000);
        throw new IllegalStateException("Owned process cut did not arrive during the bounded checkpoint pause");
    }
    private static void beginRecovery(Session s) throws Exception {
        require(s.old.getLong("pid") != ProcessHandle.current().pid(), "A different native JVM is required");
        var oldSockets = s.old.getList("sockets", Tag.TAG_COMPOUND);
        var baseline = s.old.getList("cutPlayers", Tag.TAG_COMPOUND); require(baseline.size() == 2, "Two durable original player images required");
        for (int role = 0; role < 2; role++) {
            require(s.actors.get(role).getUUID().equals(oldSockets.getCompound(role).getUUID("owner")), "Original player identities required");
            require(stable(baseline.getCompound(role)).equals(stable(new VerifiedPlayerSaveBarrier().persist(s.actors.get(role)))), "Native inventory/RPG/mastery changed on recovery");
        }
        requireEmpty(s);
        require(s.sources32.stream().allMatch(p -> s.server.overworld().getBlockState(p).is(Blocks.DIRT)), "Exactly32 original sources restored on new boot");
        require(s.old.getList("settled", Tag.TAG_COMPOUND).equals(settled(s)), "Earlier rotated/projected world blocks must persist without regrant");
        require(Math.abs(target(s).getHealth() - s.old.getFloat("targetHealth")) < .001, "Original impact target health must persist");
        s.proof.putLong("originalPid", s.old.getLong("pid")); s.proof.putString("sourceRun", System.getProperty("lotf.validation.groupRecoveryFrom", ""));
        s.proof.put("reloadedPlayers", savedPlayers(s)); frame(s, "recovered"); s.both("face", "208.5 67.5 200.5");
        s.both("group_snapshot", "recovered 0"); s.stage(Stage.RECOVERY_VIEW);
    }
    private static void finishRecovery(Session s) throws Exception {
        requireEmpty(s); var players = savedPlayers(s); var baseline = s.old.getList("cutPlayers", Tag.TAG_COMPOUND);
        for (int role = 0; role < 2; role++) require(stable(players.getCompound(role)).equals(stable(baseline.getCompound(role))), "Recovered state must remain stable during both client observations");
        s.proof.put("finalPlayers", players); s.proof.put("settled", settled(s)); s.proof.put("sockets", s.sockets); s.proof.put("frames", s.frames);
        s.proof.put("finalMetrics", metrics(s)); s.proof.putUUID("target", s.target); s.proof.putFloat("targetHealth", target(s).getHealth()); s.proof.putBoolean("passed", true);
        s.server.saveEverything(true, true, true); AtomicNbtFile.write(s.root.resolve("validation/final-group-recovery.nbt"), s.proof, 4 * 1024 * 1024);
        s.finished = true; LegacyOfTheForce.LOGGER.info("FINAL_GROUP_SERVER_PASS");
        for (var actor : s.actors) actor.sendSystemMessage(Component.literal("LOTF_FINAL_PASS")); s.both("finish", ""); s.stage(Stage.FINISH);
    }
    private static void fail(Session s, Exception failure) {
        s.finished = true; s.proof.putBoolean("passed", false); s.proof.putString("error", failure.toString()); s.proof.putString("failedStage", String.valueOf(s.stage));
        try { AtomicNbtFile.write(s.root.resolve("validation/final-group-failed.nbt"), s.proof, 4 * 1024 * 1024); }
        catch (Exception extra) { failure.addSuppressed(extra); }
        LegacyOfTheForce.LOGGER.error("FINAL_GROUP_SERVER_FAILED", failure);
        for (var actor : s.actors) actor.sendSystemMessage(Component.literal("LOTF_FINAL_ABORT"));
    }
    private FinalGroupValidation() {}
}
