package com.legacyoftheforce.force;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.api.PlayerInventoryHooks;
import com.legacyoftheforce.core.operation.*;
import com.legacyoftheforce.rpg.ProgressAttachments;
import com.mojang.brigadier.arguments.LongArgumentType;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Read-only continuation of a stopped fixture campaign; never grants or resets gameplay state. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class FinalRuntimeRecoveryValidation {
    private static final List<String> FIELDS=List.of("player_progress","learned_powers","power_mastery","speeder_blueprint_library");
    private static final Map<MinecraftServer,Session> SESSIONS=new IdentityHashMap<>();
    private static final class Session {
        final MinecraftServer server;final Path root;final long started;final CompoundTag proof=new CompoundTag();
        final List<UUID> owners=new ArrayList<>();final List<CompoundTag> expected=new ArrayList<>();
        final Map<Long,UUID> pending=new HashMap<>();long sequence,entered;int stage;boolean finished;
        Session(MinecraftServer server,Path root){this.server=server;this.root=root;started=server.overworld().getGameTime();}
        ServerPlayer actor(int role){return server.getPlayerList().getPlayer(owners.get(role));}
        void action(int role,String kind,String value){long id=++sequence;pending.put(id,owners.get(role));actor(role).sendSystemMessage(Component.literal("LOTF_FINAL_ACTION "+id+" "+kind+" "+value));}
    }
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    private static CompoundTag stable(CompoundTag player){
        var image=NativeOwnedItems.read(player);image.putFloat("Health",player.getFloat("Health"));var attachments=player.getCompound("neoforge:attachments");
        for(var field:FIELDS){String key="legacyoftheforce:"+field;require(attachments.contains(key,Tag.TAG_COMPOUND),"Missing saved field "+key);image.put(key,attachments.get(key).copy());}
        return image;
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){
        if(!Boolean.getBoolean("lotf.validation.finalRecovery"))return;
        event.getDispatcher().register(Commands.literal("lotf_final_ack").then(Commands.argument("sequence",LongArgumentType.longArg(1,10000)).executes(ctx->{
            var actor=ctx.getSource().getPlayerOrException();var s=SESSIONS.get(actor.server);long id=LongArgumentType.getLong(ctx,"sequence");
            if(s==null||!actor.getUUID().equals(s.pending.get(id)))return 0;s.pending.remove(id);return 1;
        })));
    }
    @SubscribeEvent public static void start(ServerStartedEvent event)throws Exception {
        if(!Boolean.getBoolean("lotf.validation.finalRecovery"))return;
        var server=event.getServer();var root=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        require(!Boolean.getBoolean("lotf.validation.finalCampaign")&&server.isDedicatedServer()&&server.getPort()==25589
                &&root.getParent().getFileName().toString().startsWith("run-final-"),"Isolated recovery only; initial fixture coordinator must be disabled");
        require(!Files.exists(root.resolve("validation/final-runtime-recovery-server.nbt")),"Preserve previous recovery proof");
        var old=AtomicNbtFile.read(root.resolve("validation/final-runtime-server.nbt"),4*1024*1024);
        require(old.getBoolean("passed")&&old.getList("cases",Tag.TAG_COMPOUND).size()==3,"Successful original campaign required");
        var s=new Session(server,root);var baseline=new ListTag();var sockets=old.getList("sockets",Tag.TAG_COMPOUND);
        require(sockets.size()==2,"Two original owners required");
        for(int i=0;i<2;i++){
            var socket=sockets.getCompound(i);require(socket.getString("name").equals(i==0?"FinalOne":"FinalTwo"),"Original role order required");
            UUID owner=socket.getUUID("owner");require(!s.owners.contains(owner),"Distinct owners required");s.owners.add(owner);
            var raw=AtomicNbtFile.read(root.resolve("playerdata/"+owner+".dat"),4*1024*1024);s.expected.add(stable(raw));baseline.add(raw);
        }
        s.proof.putInt("schemaVersion",1);s.proof.putString("scope","read_only_reconnect_of_declared_fixture_acquired_state");
        s.proof.putString("sourceRun",System.getProperty("lotf.validation.recoveryFrom",""));s.proof.putString("source",System.getProperty("lotf.validation.source",""));
        s.proof.putLong("pid",ProcessHandle.current().pid());s.proof.putLong("jvmStartedEpochMillis",java.lang.management.ManagementFactory.getRuntimeMXBean().getStartTime());
        s.proof.putLong("originalPid",old.getLong("pid"));s.proof.put("baseline",baseline);SESSIONS.put(server,s);
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){SESSIONS.remove(event.getServer());}
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        var s=SESSIONS.get(event.getServer());if(s==null||s.finished)return;
        try {
            long now=s.server.overworld().getGameTime();require(now-s.started<12000,"Recovery campaign deadline exceeded");
            if(s.stage==0){for(int i=0;i<2;i++)if(!PlayerInventoryHooks.ready(s.actor(i)))return;
                require(s.server.getPlayerList().getPlayerCount()==2,"Exactly two original clients required");var sockets=new ListTag();
                for(int i=0;i<2;i++){
                    var actor=s.actor(i);var connection=actor.connection.getConnection();
                    require(!connection.isMemoryConnection()&&connection.getRemoteAddress() instanceof InetSocketAddress address&&address.getAddress().isLoopbackAddress(),"Real loopback socket required");
                    require(!s.server.getPlayerList().isOp(actor.getGameProfile())&&actor.gameMode.getGameModeForPlayer()==GameType.SURVIVAL,"Original non-OP survival actors required");
                    var row=new CompoundTag();row.putUUID("owner",actor.getUUID());row.putString("remote",connection.getRemoteAddress().toString());row.putBoolean("operator",false);row.putBoolean("memory",false);sockets.add(row);
                }
                require(!sockets.getCompound(0).getString("remote").equals(sockets.getCompound(1).getString("remote")),"Distinct native sockets required");
                s.proof.put("sockets",sockets);s.proof.put("reloaded",snapshot(s));
                for(int i=0;i<2;i++){
                    var progress=s.expected.get(i).getCompound("legacyoftheforce:player_progress");
                    int uses=s.actor(i).getData(ProgressAttachments.POWER_MASTERY).snapshot("legacyoftheforce:debris_shield").significantUses();
                    s.action(i,"review_state",progress.getInt("level")+" "+progress.getInt("skillPoints")+" "+uses);
                }
                s.stage=1;s.entered=now;return;
            }
            for(int i=0;i<2;i++)require(PlayerInventoryHooks.ready(s.actor(i)),"Original actor must remain alive and connected");
            require(now-s.entered<1200,"Recovery client action deadline exceeded");if(!s.pending.isEmpty())return;
            if(s.stage==1){for(int i=0;i<2;i++)s.action(i,"command","lotf speeder plans list");s.stage=2;s.entered=now;return;}
            if(s.stage==2){for(int i=0;i<2;i++)s.action(i,"capture","reloaded-library");s.stage=3;s.entered=now;return;}
            s.proof.put("after",snapshot(s));
            var diagnostics=com.legacyoftheforce.core.api.RuntimeDiagnostics.snapshot(s.server);
            var counts=new CompoundTag();diagnostics.values().forEach(counts::putLong);s.proof.put("diagnostics",counts);
            require(diagnostics.unavailable().isEmpty()&&Long.valueOf(0).equals(diagnostics.values().get("force.moving_blocks"))
                    &&Long.valueOf(0).equals(diagnostics.values().get("force.debris_leases")),"No restored temporary shield leases or projections");
            s.proof.putBoolean("passed",true);write(s);s.finished=true;
            LegacyOfTheForce.LOGGER.info("FINAL_RECOVERY_SERVER_PASS");
            for(int i=0;i<2;i++){s.actor(i).sendSystemMessage(Component.literal("LOTF_FINAL_PASS"));s.action(i,"finish","");}
        }catch(Exception failure){
            s.finished=true;s.proof.putBoolean("passed",false);s.proof.putString("error",failure.toString());
            try{write(s);}catch(Exception secondary){failure.addSuppressed(secondary);}
            LegacyOfTheForce.LOGGER.error("FINAL_RECOVERY_SERVER_FAILED",failure);
        }
    }
    private static ListTag snapshot(Session s)throws Exception{
        var list=new ListTag();for(int i=0;i<2;i++){
            var actor=s.actor(i);var memory=actor.saveWithoutId(new CompoundTag());var disk=new VerifiedPlayerSaveBarrier().persist(actor);
            require(s.expected.get(i).equals(stable(memory))&&s.expected.get(i).equals(stable(disk)),"Inventory, archive, RPG or mastery changed on reload/review for "+actor.getGameProfile().getName());list.add(disk);
        }return list;
    }
    private static void write(Session s)throws Exception{AtomicNbtFile.write(s.root.resolve("validation/final-runtime-recovery-server.nbt"),s.proof,4*1024*1024);}
}
