package com.legacyoftheforce.lightsaber;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.api.PlayerInventoryHooks;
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
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Observes the real player-file replacement inside an ordinary native workshop click. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class FinalWorkshopValidation {
    private static final Map<MinecraftServer,Session> SESSIONS=new IdentityHashMap<>();
    private static final BlockPos STATION=new BlockPos(200,65,203);
    private static final Set<String> OPERATIONS=Set.of("assemble","exchange","awaken");
    private static final class Session {
        final MinecraftServer server;final Path root;final String operation;final boolean recovery;
        final List<ServerPlayer> actors=new ArrayList<>();final Map<Long,UUID> pending=new LinkedHashMap<>();
        final CompoundTag proof=new CompoundTag();final ListTag sockets=new ListTag();
        final long started;long sequence,entered;int stage;boolean finished,armed;
        CompoundTag old;ListTag before;KyberData original,incoming;UUID saber;
        Session(MinecraftServer server,Path root,String operation,boolean recovery){this.server=server;this.root=root;this.operation=operation;this.recovery=recovery;started=now();}
        long now(){return server.overworld().getGameTime();}
        void action(int role,String kind,String value){long id=++sequence;pending.put(id,actors.get(role).getUUID());actors.get(role).sendSystemMessage(Component.literal("LOTF_FINAL_ACTION "+id+" "+kind+" "+value));}
        void both(String kind,String value){for(int i=0;i<2;i++)action(i,kind,value);}
        void stage(int next){stage=next;entered=now();LegacyOfTheForce.LOGGER.info("FINAL_WORKSHOP_STEP operation={} stage={}",operation,next);}
    }
    private static boolean enabled(){return Boolean.getBoolean("lotf.validation.finalWorkshop");}
    private static void require(boolean value,String reason){if(!value)throw new IllegalStateException(reason);}
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){
        if(!enabled())return;
        event.getDispatcher().register(Commands.literal("lotf_final_ack").then(Commands.argument("sequence",LongArgumentType.longArg(1,10000)).executes(ctx->{
            var actor=ctx.getSource().getPlayerOrException();var s=SESSIONS.get(actor.server);long id=LongArgumentType.getLong(ctx,"sequence");
            if(s==null||!actor.getUUID().equals(s.pending.get(id)))return 0;s.pending.remove(id);return 1;
        })));
    }
    @SubscribeEvent public static void start(ServerStartedEvent event)throws Exception{
        if(!enabled())return;var server=event.getServer();var root=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        require(server.isDedicatedServer()&&server.getPort()==25589&&root.getParent().getFileName().toString().startsWith("run-final-")
                &&!Boolean.getBoolean("lotf.validation.finalCampaign"),"Exclusive isolated workshop scope required");
        boolean recovery=!System.getProperty("lotf.validation.workshopRecoveryFrom","").isEmpty();
        CompoundTag old=recovery?AtomicNbtFile.read(root.resolve("validation/final-workshop-cut.nbt"),4*1024*1024):null;
        String operation=recovery?old.getString("operation"):System.getProperty("lotf.validation.workshopOperation","");
        require(OPERATIONS.contains(operation),"Known workshop operation required");
        require(!Files.exists(root.resolve("validation/final-workshop-recovery.nbt")),"Preserve previous recovery proof");
        if(old!=null)require(old.getBoolean("checkpointReady"),"Observed original player-file checkpoint required");
        else require(!Files.exists(root.resolve("validation/final-workshop-cut.nbt")),"Fresh fixture required");
        var s=new Session(server,root,operation,recovery);s.old=old;
        s.proof.putInt("schemaVersion",1);s.proof.putString("source",System.getProperty("lotf.validation.source",""));
        s.proof.putString("operation",operation);s.proof.putBoolean("recovery",recovery);s.proof.putLong("pid",ProcessHandle.current().pid());
        s.proof.putString("world",root.toString());s.proof.putLong("jvmStartedEpochMillis",java.lang.management.ManagementFactory.getRuntimeMXBean().getStartTime());
        s.proof.putString("scope","two_native_sockets_declared_inputs_cut_after_native_player_write_before_barrier_return");SESSIONS.put(server,s);
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){SESSIONS.remove(event.getServer());}
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        var s=SESSIONS.get(event.getServer());if(s==null||s.finished)return;
        try{
            require(s.now()-s.started<4000,"Finite workshop campaign deadline exceeded");
            if(s.actors.isEmpty()){
                if(!PlayerInventoryHooks.ready(s.server.getPlayerList().getPlayerByName("FinalOne"))||!PlayerInventoryHooks.ready(s.server.getPlayerList().getPlayerByName("FinalTwo")))return;
                bind(s);if(s.recovery)beginRecovery(s);else initialize(s);return;
            }
            require(s.actors.stream().allMatch(PlayerInventoryHooks::ready),"Original native clients must remain ready until the cut");
            require(s.now()-s.entered<1200,"Workshop action deadline exceeded");if(!s.pending.isEmpty())return;
            if(s.recovery){finishRecovery(s);return;}
            if(s.stage==1){s.both("inventory_arm_cut","");s.stage(2);return;}
            if(s.stage==2){s.armed=true;s.action(0,"workshop_action",Integer.toString(button(s.operation)));s.stage(3);}
        }catch(Exception failure){fail(s,failure);}
    }
    private static int button(String operation){return operation.equals("assemble")?0:operation.equals("exchange")?2:3;}
    private static void bind(Session s){
        require(s.server.getPlayerCount()==2,"Exactly two native clients required");
        for(int role=0;role<2;role++){
            var actor=s.server.getPlayerList().getPlayerByName(role==0?"FinalOne":"FinalTwo");var connection=actor.connection.getConnection();
            require(!connection.isMemoryConnection()&&connection.getRemoteAddress() instanceof InetSocketAddress address&&address.getAddress().isLoopbackAddress()
                    &&!s.server.getPlayerList().isOp(actor.getGameProfile())&&actor.gameMode.getGameModeForPlayer()==GameType.SURVIVAL,"Real non-OP loopback survival socket required");
            s.actors.add(actor);var row=new CompoundTag();row.putUUID("owner",actor.getUUID());row.putString("name",actor.getGameProfile().getName());row.putString("remote",connection.getRemoteAddress().toString());row.putBoolean("memory",false);row.putBoolean("operator",false);s.sockets.add(row);
        }
        require(!s.sockets.getCompound(0).getString("remote").equals(s.sockets.getCompound(1).getString("remote")),"Distinct native sockets required");
        s.proof.put("sockets",s.sockets);
    }
    private static void initialize(Session s)throws Exception{
        var world=s.server.overworld();world.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,s.server);
        for(int x=196;x<=211;x++)for(int z=196;z<=208;z++){
            var floor=new BlockPos(x,64,z);world.getChunkAt(floor);world.setBlockAndUpdate(floor,net.minecraft.world.level.block.Blocks.BEDROCK.defaultBlockState());
            for(int y=1;y<=6;y++)world.setBlockAndUpdate(floor.above(y),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        }
        world.setBlockAndUpdate(STATION,SaberContent.WORKSHOP.get().defaultBlockState());
        for(int role=0;role<2;role++){
            var actor=s.actors.get(role);require(actor.getInventory().isEmpty(),"Fresh input fixture required");
            require(actor.getEnderChestInventory().isEmpty(),"Fresh Ender fixture required");
            var stored=new ItemStack(SaberContent.KYBER.get());stored.set(SaberContent.KYBER_DATA.get(),KyberItem.freshBlue());
            actor.getEnderChestInventory().setItem(0,stored);actor.getEnderChestInventory().setItem(1,new ItemStack(Items.DIAMOND,3));
            actor.teleportTo(world,200.5+7*role,65,200.5,Set.of(),0,0);actor.setDeltaMovement(Vec3.ZERO);actor.resetFallDistance();
            var progress=actor.getData(ProgressAttachments.PLAYER_PROGRESS);var tag=progress.serializeNBT(actor.registryAccess());tag.putInt("level",35);tag.putInt("skillPoints",34);tag.putDouble("maxForceEnergy",100);tag.putDouble("forceEnergy",100);progress.deserializeNBT(actor.registryAccess(),tag);ProgressEvents.sync(actor);
        }
        var actor=s.actors.getFirst();
        if(s.operation.equals("assemble")){
            int slot=0;for(var entry:SaberContent.plan(0).entrySet())actor.getInventory().setItem(slot++,new ItemStack(SaberContent.partItem(entry.getValue().getPath()),2));
        }else{
            s.saber=UUID.randomUUID();s.original=KyberData.blue(UUID.randomUUID(),.75,.85);
            var stack=new ItemStack(SaberContent.SABER.get());stack.set(SaberContent.ASSEMBLY.get(),SaberData.create(s.saber,SaberContent.plan(0)).withCrystal(s.original));actor.getInventory().setItem(0,stack);
            if(s.operation.equals("exchange")){
                s.incoming=KyberData.blue(UUID.randomUUID(),.9,.95);var crystal=new ItemStack(SaberContent.KYBER.get());crystal.set(SaberContent.KYBER_DATA.get(),s.incoming);actor.getInventory().setItem(1,crystal);
                for(int slot=2;slot<36;slot++)actor.getInventory().setItem(slot,new ItemStack(Items.STONE,64));
            }else{
                actor.getInventory().setItem(1,new ItemStack(Items.AMETHYST_SHARD,SaberConfig.BOND_AMETHYST.get()+1));
                actor.getInventory().setItem(2,new ItemStack(Items.LAPIS_LAZULI,SaberConfig.BOND_LAPIS.get()+1));
            }
        }
        s.actors.get(1).getInventory().setItem(0,new ItemStack(Items.QUARTZ,32));
        for(var player:s.actors){player.getInventory().setChanged();new VerifiedPlayerSaveBarrier().persist(player);player.inventoryMenu.broadcastChanges();}
        s.server.saveEverything(true,true,true);s.before=new ListTag();for(var player:s.actors)s.before.add(new VerifiedPlayerSaveBarrier().read(player));
        s.proof.put("before",s.before);s.proof.putInt("button",button(s.operation));s.both("workshop_snapshot","before");s.stage(1);
    }
    private static boolean afterAction(Session s){
        var actor=s.actors.getFirst();var inventory=actor.getInventory();var sabers=new ArrayList<SaberData>();
        for(int slot=0;slot<36;slot++){var stack=inventory.getItem(slot);if(stack.is(SaberContent.SABER.get())){var data=stack.get(SaberContent.ASSEMBLY.get());if(stack.getCount()!=1||data==null||!data.supported())return false;sabers.add(data);}}
        if(sabers.size()!=1)return false;var data=sabers.getFirst();
        if(s.operation.equals("assemble"))return data.crystal().isEmpty()&&SaberContent.plan(0).values().stream().allMatch(id->{int count=0;for(int slot=0;slot<36;slot++){var stack=inventory.getItem(slot);if(stack.is(SaberContent.partItem(id.getPath())))count+=stack.getCount();}return count==1;});
        if(!data.tag().getUUID("saberId").equals(s.saber))return false;
        if(s.operation.equals("exchange"))return data.crystal().map(s.incoming::equals).orElse(false)&&s.original.equals(inventory.getItem(1).get(SaberContent.KYBER_DATA.get()));
        return data.crystal().map(value->value.state().orElseThrow().id().equals(s.original.state().orElseThrow().id())&&value.state().orElseThrow().bondLevel()==1).orElse(false)
                &&inventory.getItem(1).is(Items.AMETHYST_SHARD)&&inventory.getItem(1).getCount()==1&&inventory.getItem(2).is(Items.LAPIS_LAZULI)&&inventory.getItem(2).getCount()==1;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void saved(PlayerEvent.SaveToFile event){
        if(!(event.getEntity() instanceof ServerPlayer actor))return;var s=SESSIONS.get(actor.server);
        if(s==null||s.recovery||s.finished||!s.armed||s.actors.isEmpty()||actor!=s.actors.getFirst()||!afterAction(s))return;
        try{
            require(actor.containerMenu instanceof SaberWorkshopMenu,"Ordinary native workshop action required");
            var path=event.getPlayerDirectory().toPath().resolve(event.getPlayerUUID()+".dat");
            var saved=AtomicNbtFile.read(path,4*1024*1024);var memory=actor.getInventory().save(new ListTag());
            require(memory.equals(saved.get("Inventory")),"Complete native inventory must already be replaced before the cut");
            s.proof.put("savedAtCut",saved);s.proof.put("peerAtCut",new VerifiedPlayerSaveBarrier().read(s.actors.get(1)));
            s.proof.putBoolean("checkpointReady",true);s.proof.putBoolean("passed",false);s.proof.putString("stage","NATIVE_PLAYER_REPLACED_BEFORE_BARRIER_RETURN");
            AtomicNbtFile.write(s.root.resolve("validation/final-workshop-cut.nbt"),s.proof,4*1024*1024);
            Files.writeString(s.root.resolve("validation/final-workshop-cut-pid.txt"),Long.toString(ProcessHandle.current().pid()),StandardOpenOption.CREATE_NEW);
            s.finished=true;LegacyOfTheForce.LOGGER.info("FINAL_WORKSHOP_CUT_READY pid={}",ProcessHandle.current().pid());
            Thread.sleep(15000);throw new IllegalStateException("Expected owned cut missed the bounded player-save pause");
        }catch(Exception failure){fail(s,failure);}
    }
    private static CompoundTag stable(CompoundTag raw){
        var result=new CompoundTag();for(var key:List.of("Inventory","EnderItems"))if(raw.contains(key))result.put(key,raw.get(key).copy());
        var attachments=raw.getCompound("neoforge:attachments");for(var key:List.of("player_progress","learned_powers","power_mastery")){String id="legacyoftheforce:"+key;if(attachments.contains(id))result.put(id,attachments.get(id).copy());}return result;
    }
    private static void beginRecovery(Session s)throws Exception{
        require(s.old.getLong("pid")!=ProcessHandle.current().pid(),"Separate native recovery JVM required");
        var oldSockets=s.old.getList("sockets",Tag.TAG_COMPOUND);require(oldSockets.size()==2,"Two original owners required");
        for(int role=0;role<2;role++){
            require(s.actors.get(role).getUUID().equals(oldSockets.getCompound(role).getUUID("owner")),"Original native identities required");
            var expected=role==0?s.old.getCompound("savedAtCut"):s.old.getCompound("peerAtCut");
            require(stable(expected).equals(stable(new VerifiedPlayerSaveBarrier().persist(s.actors.get(role)))),"Player aggregate changed on recovery");
        }
        s.proof.putString("sourceRun",System.getProperty("lotf.validation.workshopRecoveryFrom",""));s.proof.putLong("originalPid",s.old.getLong("pid"));
        s.both("workshop_snapshot","recovered");s.stage(4);
    }
    private static void finishRecovery(Session s)throws Exception{
        var after=new ListTag();for(int role=0;role<2;role++){
            var raw=new VerifiedPlayerSaveBarrier().persist(s.actors.get(role));var expected=role==0?s.old.getCompound("savedAtCut"):s.old.getCompound("peerAtCut");
            require(stable(raw).equals(stable(expected)),"Recovered aggregate must remain stable during both observations");after.add(raw);
        }
        s.proof.put("after",after);s.proof.putBoolean("passed",true);s.server.saveEverything(true,true,true);
        AtomicNbtFile.write(s.root.resolve("validation/final-workshop-recovery.nbt"),s.proof,4*1024*1024);
        s.finished=true;LegacyOfTheForce.LOGGER.info("FINAL_WORKSHOP_SERVER_PASS");for(var actor:s.actors)actor.sendSystemMessage(Component.literal("LOTF_FINAL_PASS"));s.both("finish","");
    }
    private static void fail(Session s,Exception failure){
        s.finished=true;s.proof.putBoolean("passed",false);s.proof.putString("error",failure.toString());
        try{AtomicNbtFile.write(s.root.resolve("validation/final-workshop-failed.nbt"),s.proof,4*1024*1024);}catch(Exception extra){failure.addSuppressed(extra);}
        LegacyOfTheForce.LOGGER.error("FINAL_WORKSHOP_SERVER_FAILED",failure);for(var actor:s.actors)actor.sendSystemMessage(Component.literal("LOTF_FINAL_ABORT"));
    }
    private FinalWorkshopValidation(){}
}
