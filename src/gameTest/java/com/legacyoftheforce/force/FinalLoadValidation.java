package com.legacyoftheforce.force;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.api.RuntimeDiagnostics;
import com.legacyoftheforce.core.config.ServerConfig;
import com.legacyoftheforce.core.operation.*;
import com.legacyoftheforce.rpg.*;
import com.mojang.brigadier.arguments.LongArgumentType;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Finite load fixture; no gameplay mutation after setup except ordinary client intentions. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class FinalLoadValidation {
    private static final Map<MinecraftServer,Session> SESSIONS=new IdentityHashMap<>();
    private static final int TICKS=1200;
    private static final AABB AREA=new AABB(188,63,188,220,85,220);
    private enum Stage { FACE, GRAB, WARM, MEASURE, CANCEL, CAPTURE, FINISH }
    private static final class Session {
        final MinecraftServer server;final Path root;final long started;final List<ServerPlayer> actors=new ArrayList<>();
        final Set<BlockPos> sources=new LinkedHashSet<>();final Map<Long,UUID> pending=new LinkedHashMap<>();
        final ListTag initial=new ListTag(),sockets=new ListTag(),held=new ListTag(),samples=new ListTag();
        final long[] nativeNs=new long[TICKS],observedNs=new long[TICKS];
        Stage stage;long sequence,entered,preNs,measureAt,wallStart,wallEnd;int count;boolean initialized,finished,performancePassed;
        double energyBefore,energyAfterGrab,energyAfter;String error="";
        Session(MinecraftServer server,Path root){this.server=server;this.root=root;started=now();}
        long now(){return server.overworld().getGameTime();}
        void action(int role,String kind,String value){long id=++sequence;pending.put(id,actors.get(role).getUUID());actors.get(role).sendSystemMessage(Component.literal("LOTF_FINAL_ACTION "+id+" "+kind+" "+value));}
        void both(String kind,String value){for(int i=0;i<2;i++)action(i,kind,value);}
        void stage(Stage next){stage=next;entered=now();LegacyOfTheForce.LOGGER.info("FINAL_LOAD_STEP {}",next);}
    }
    private static boolean enabled(){return Boolean.getBoolean("lotf.validation.finalLoad");}
    private static void require(boolean value,String message){if(!value)throw new IllegalStateException(message);}
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){
        if(!enabled())return;
        event.getDispatcher().register(Commands.literal("lotf_final_ack").then(Commands.argument("sequence",LongArgumentType.longArg(1,10000)).executes(ctx->{
            var actor=ctx.getSource().getPlayerOrException();var s=SESSIONS.get(actor.server);long id=LongArgumentType.getLong(ctx,"sequence");
            if(s==null||!actor.getUUID().equals(s.pending.get(id)))return 0;s.pending.remove(id);return 1;
        })));
    }
    @SubscribeEvent public static void start(ServerStartedEvent event){
        if(!enabled())return;var server=event.getServer();var root=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        require(server.isDedicatedServer()&&server.getPort()==25589&&root.getParent().getFileName().toString().startsWith("run-final-"),"Isolated native load world required");
        require(!Boolean.getBoolean("lotf.validation.finalCampaign")&&!Files.exists(root.resolve("validation/final-load-server.nbt")),"Exclusive fresh load fixture required");
        require(ServerConfig.MAX_ENERGY.get()==10000&&ServerConfig.ENERGY_REGEN_PER_SECOND.get()==0&&ForceConfig.HOLD_COST.get()==.8,"Declared reserve10000/no regeneration/default hold cost required");
        server.overworld().getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
        server.overworld().getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(false,server);
        SESSIONS.put(server,new Session(server,root));
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){SESSIONS.remove(event.getServer());}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void pre(ServerTickEvent.Pre event){var s=SESSIONS.get(event.getServer());if(s!=null)s.preNs=System.nanoTime();}
    private static List<Display.BlockDisplay> displays(Session s){return s.server.overworld().getEntitiesOfClass(Display.BlockDisplay.class,AREA,e->!e.isRemoved());}
    private static double energy(Session s){return s.actors.getFirst().getData(ProgressAttachments.PLAYER_PROGRESS).snapshot().forceEnergy();}
    private static CompoundTag metrics(Session s){var sample=RuntimeDiagnostics.snapshot(s.server);require(sample.unavailable().isEmpty(),"All runtime sources available");var raw=new CompoundTag();sample.values().forEach(raw::putLong);return raw;}
    private static void group32(Session s){
        var m=metrics(s);require(m.getLong("force.moving_blocks")==32&&m.getLong("force.group_sessions")==1&&displays(s).size()==32,"Exactly32 real blocks and one native group lease required");
        require(s.sources.stream().noneMatch(p->s.server.overworld().getBlockState(p).is(Blocks.DIRT)),"All32 original sources must be reserved");
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void tick(ServerTickEvent.Post event){
        var s=SESSIONS.get(event.getServer());if(s==null||s.finished)return;
        try{
            require(s.now()-s.started<12000,"Native load deadline exceeded");
            if(!s.initialized){
                for(var name:List.of("FinalOne","FinalTwo"))if(s.server.getPlayerList().getPlayerByName(name)==null)return;
                initialize(s);return;
            }
            for(var actor:s.actors)require(actor.isAlive()&&!actor.hasDisconnected()&&s.server.getPlayerList().getPlayer(actor.getUUID())==actor,"Both original native sockets must stay alive");
            require(s.now()-s.entered<2000,"Load stage exceeded its bound: "+s.stage);
            switch(s.stage){
                case FACE->{if(!s.pending.isEmpty())return;s.action(0,"command","lotf force group");s.stage(Stage.GRAB);}
                case GRAB->{if(!s.pending.isEmpty())return;group32(s);s.energyAfterGrab=energy(s);require(s.energyAfterGrab<s.energyBefore,"Native group grab must spend energy");
                    for(var display:displays(s))s.held.add(display.saveWithoutId(new CompoundTag()));s.stage(Stage.WARM);}
                case WARM->{if(s.now()-s.entered<60)return;group32(s);s.action(0,"load_observe","0");s.action(1,"load_observe","1");s.measureAt=s.now()+40;s.stage(Stage.MEASURE);}
                case MEASURE->{
                    if(s.now()>=s.measureAt&&s.count<TICKS){
                        if(s.count==0)s.wallStart=System.nanoTime();
                        s.nativeNs[s.count]=s.server.getTickTimesNanos()[s.server.getTickCount()%100];
                        s.observedNs[s.count]=System.nanoTime()-s.preNs;
                        require(s.nativeNs[s.count]>0&&s.observedNs[s.count]>0,"Positive native tick samples required");
                        if(s.count%20==0){group32(s);var row=metrics(s);row.putLong("gameTime",s.now());row.putDouble("energy",energy(s));
                            var entities=displays(s);row.putDouble("centerX",entities.stream().mapToDouble(Entity::getX).average().orElseThrow());row.putDouble("centerY",entities.stream().mapToDouble(Entity::getY).average().orElseThrow());row.putDouble("centerZ",entities.stream().mapToDouble(Entity::getZ).average().orElseThrow());s.samples.add(row);}
                        s.count++;if(s.count==TICKS)s.wallEnd=System.nanoTime();
                    }
                    if(s.count<TICKS||!s.pending.isEmpty())return;
                    group32(s);s.energyAfter=energy(s);require(s.energyAfter<s.energyAfterGrab&&s.energyAfter>0,"Sustained native hold must spend energy without a refill");
                    double tps=(TICKS-1)*1e9/(s.wallEnd-s.wallStart);s.performancePassed=percentile(s.observedNs,.95)<=50_000_000&&tps>=18;
                    s.action(0,"command","lotf force cancel");s.stage(Stage.CANCEL);
                }
                case CANCEL->{if(!s.pending.isEmpty())return;var m=metrics(s);require(displays(s).isEmpty()&&m.getLong("force.moving_blocks")==0&&m.getLong("force.group_sessions")==0,"No orphan projection or lease after native cancel");
                    require(s.sources.stream().allMatch(p->s.server.overworld().getBlockState(p).is(Blocks.DIRT)),"All32 original dirt blocks must return");
                    new VerifiedChunkSaveBarrier().persist(s.server.overworld(),s.sources);s.both("capture","load-restored");s.stage(Stage.CAPTURE);}
                case CAPTURE->{if(!s.pending.isEmpty())return;write(s,s.performancePassed);s.finished=true;
                    require(s.performancePassed,"Measured p95/tick throughput target was not met; retain raw samples");
                    LegacyOfTheForce.LOGGER.info("FINAL_LOAD_SERVER_PASS");for(var actor:s.actors)actor.sendSystemMessage(Component.literal("LOTF_FINAL_PASS"));s.both("finish","");s.stage(Stage.FINISH);}
                default->throw new IllegalStateException("Unexpected load stage");
            }
        }catch(Exception failure){fail(s,failure);}
    }
    private static void initialize(Session s)throws Exception{
        require(s.server.getPlayerCount()==2,"Exactly two native clients required");var world=s.server.overworld();
        for(int x=190;x<=216;x++)for(int z=190;z<=216;z++){var p=new BlockPos(x,64,z);world.getChunkAt(p);world.setBlockAndUpdate(p,Blocks.BEDROCK.defaultBlockState());for(int y=1;y<=8;y++)world.setBlockAndUpdate(p.above(y),Blocks.AIR.defaultBlockState());}
        for(int x=199;x<203;x++)for(int y=67;y<69;y++)for(int z=204;z<208;z++){var p=new BlockPos(x,y,z);world.setBlockAndUpdate(p,Blocks.DIRT.defaultBlockState());s.sources.add(p);}
        for(int role=0;role<2;role++){
            var actor=s.server.getPlayerList().getPlayerByName(role==0?"FinalOne":"FinalTwo");var connection=actor.connection.getConnection();
            require(connection.getRemoteAddress() instanceof InetSocketAddress address&&address.getAddress().isLoopbackAddress()&&!connection.isMemoryConnection(),"Genuine native loopback socket required");
            require(!s.server.getPlayerList().isOp(actor.getGameProfile())&&actor.gameMode.getGameModeForPlayer()==GameType.SURVIVAL&&actor.getInventory().isEmpty(),"Fresh non-OP survival fixture required");
            var socket=new CompoundTag();socket.putUUID("owner",actor.getUUID());socket.putString("name",actor.getGameProfile().getName());socket.putString("remote",connection.getRemoteAddress().toString());socket.putBoolean("memory",false);socket.putBoolean("operator",false);s.sockets.add(socket);
            actor.teleportTo(world,200.5+7*role,65,200.5,Set.of(),0,0);actor.setDeltaMovement(Vec3.ZERO);actor.resetFallDistance();
            var progress=actor.getData(ProgressAttachments.PLAYER_PROGRESS);var tag=progress.serializeNBT(actor.registryAccess());tag.putInt("level",100);tag.putInt("skillPoints",99);tag.putDouble("maxForceEnergy",10000);tag.putDouble("forceEnergy",10000);progress.deserializeNBT(actor.registryAccess(),tag);
            ProgressEvents.sync(actor);s.actors.add(actor);s.initial.add(new VerifiedPlayerSaveBarrier().persist(actor));
        }
        require(!s.sockets.getCompound(0).getString("remote").equals(s.sockets.getCompound(1).getString("remote")),"Distinct native sockets required");
        s.energyBefore=energy(s);s.initialized=true;s.both("face","200.5 67.5 204.5");s.stage(Stage.FACE);
    }
    private static long percentile(long[] values,double p){var copy=values.clone();Arrays.sort(copy);return copy[(int)Math.ceil(copy.length*p)-1];}
    private static void write(Session s,boolean passed)throws Exception{
        var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putString("scope","two_native_sockets_level100_capacity10000_32dirt_60second_load");proof.putString("source",System.getProperty("lotf.validation.source",""));proof.putLong("pid",ProcessHandle.current().pid());proof.putBoolean("passed",passed);proof.putString("error",s.error);
        proof.putString("stage",String.valueOf(s.stage));proof.put("initial",s.initial);proof.put("sockets",s.sockets);proof.put("held",s.held);proof.put("samples",s.samples);proof.putInt("tickSamples",s.count);proof.putLongArray("nativeTickNanos",s.nativeNs);proof.putLongArray("observedTickNanos",s.observedNs);proof.putLong("wallStartNanos",s.wallStart);proof.putLong("wallEndNanos",s.wallEnd);proof.putLong("measurementStartGameTime",s.measureAt);
        proof.putDouble("energyBefore",s.energyBefore);proof.putDouble("energyAfterGrab",s.energyAfterGrab);proof.putDouble("energyAfter",s.energyAfter);
        var source=new ListTag();for(var p:s.sources){var raw=new CompoundTag();raw.putIntArray("pos",new int[]{p.getX(),p.getY(),p.getZ()});raw.putString("block","minecraft:dirt");source.add(raw);}proof.put("sources",source);
        if(s.initialized){var players=new ListTag();for(var actor:s.actors)players.add(new VerifiedPlayerSaveBarrier().persist(actor));proof.put("finalPlayers",players);proof.put("finalMetrics",metrics(s));}
        AtomicNbtFile.write(s.root.resolve("validation/final-load-server.nbt"),proof,4*1024*1024);
    }
    private static void fail(Session s,Exception failure){s.finished=true;s.error=failure.toString();try{write(s,false);}catch(Exception secondary){failure.addSuppressed(secondary);}LegacyOfTheForce.LOGGER.error("FINAL_LOAD_SERVER_FAILED",failure);for(var actor:s.actors)actor.sendSystemMessage(Component.literal("LOTF_FINAL_ABORT"));}
    private FinalLoadValidation(){}
}
