package com.legacyoftheforce.content;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.api.*;
import com.legacyoftheforce.core.operation.*;
import com.legacyoftheforce.force.ForceConfig;
import com.legacyoftheforce.lightsaber.*;
import com.legacyoftheforce.planets.*;
import com.legacyoftheforce.rpg.*;
import com.legacyoftheforce.speeder.*;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.nio.file.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Observes real integrated-owner actions over the paid world. No inventory, progression or world setters. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class SoloAdventureValidation {
    private static final Map<MinecraftServer,Session> SESSIONS=new IdentityHashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("lotf.validation.soloAdventure");}
    private static boolean reload(){return System.getProperty("lotf.validation.soloAdventure.mode","").equals("Reload");}
    private static String mode(){return reload()?"reload":"first";}
    private static final List<String> FIRST=List.of("LEARNED","SABER_OFF","SABER_ON","LEAP","BLOCK_DENIED","MOUNTED","DRIVEN","PARKED","CRAFTED","AWAY","PLACED","HOME","FINISHED");
    private static final class Session {
        final MinecraftServer server;final Path root;final UUID owner,vehicleId;final CompoundTag baseline,proof=new CompoundTag();final ListTag snapshots=new ListTag();
        final long started;final List<String> phases=reload()?List.of("FINISHED"):FIRST;ServerPlayer actor;int phase;boolean initialized,finished;double maxY;CompoundTag mounted;
        Session(MinecraftServer server,Path root)throws Exception{
            this.server=server;this.root=root;started=server.overworld().getGameTime();owner=UUID.fromString(System.getProperty("lotf.validation.soloAdventure.owner"));vehicleId=UUID.fromString(System.getProperty("lotf.validation.soloAdventure.vehicle"));
            baseline=AtomicNbtFile.read(root.getParent().getParent().resolve("validation/solo-"+mode()+"-baseline-player.nbt"),4*1024*1024);require(baseline.getUUID("UUID").equals(owner),"Original owner UUID baseline required");maxY=baseline.getList("Pos",Tag.TAG_DOUBLE).getDouble(1);
        }
        SpeederEntity vehicle(){var entity=server.overworld().getEntity(vehicleId);require(entity instanceof SpeederEntity,"Original owned speeder must be loaded");return (SpeederEntity)entity;}
    }
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    private static CompoundTag progress(CompoundTag raw){return raw.getCompound("neoforge:attachments").getCompound("legacyoftheforce:player_progress");}
    private static CompoundTag atlas(CompoundTag raw){return raw.getCompound("neoforge:attachments").getCompound("legacyoftheforce:travel_state");}
    private static int count(CompoundTag raw,String id){return raw.getList("Inventory",Tag.TAG_COMPOUND).stream().map(t->(CompoundTag)t).filter(t->t.getString("id").equals(id)).mapToInt(t->t.getInt("count")).sum();}
    public static BlockPos source(){return AdventureRoute.camp(0).offset(1,-1,1);}
    private static long moving(Session s){var d=RuntimeDiagnostics.snapshot(s.server);require(d.unavailable().isEmpty(),"Native diagnostics available");return d.values().get("force.moving_blocks");}
    private static void feedback(Session s,String text){s.actor.sendSystemMessage(Component.literal("LOTF_SOLO_"+text));}
    @SubscribeEvent public static void start(ServerStartedEvent event)throws Exception{
        if(!enabled())return;var server=event.getServer();var root=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        require(server.getClass().getName().equals("net.minecraft.client.server.IntegratedServer")&&!server.isDedicatedServer()
                &&root.getFileName().toString().equals("AdventureSolo")&&root.getParent().getParent().getFileName().toString().startsWith("run-adventure-solo-"),"Native isolated integrated server required");
        require(!Files.exists(root.resolve("validation/solo-adventure-"+mode()+"-server.nbt")),"Preserve existing solo proof");SESSIONS.put(server,new Session(server,root));
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){SESSIONS.remove(event.getServer());}
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        var s=SESSIONS.get(event.getServer());if(s==null||s.finished)return;
        try{
            require(s.server.overworld().getGameTime()-s.started<12000,"Integrated adventure deadline exceeded");
            if(!s.initialized){
                s.actor=s.server.getPlayerList().getPlayer(s.owner);if(!PlayerInventoryHooks.ready(s.actor))return;
                // Player readiness precedes asynchronous entity publication in its already loaded chunk.
                if(s.server.overworld().getEntity(s.vehicleId)==null)return;
                require(s.server.getPlayerList().getPlayerCount()==1&&s.server.isSingleplayerOwner(s.actor.getGameProfile())&&s.actor.connection.getConnection().isMemoryConnection()
                        &&s.actor.gameMode.getGameModeForPlayer()==GameType.SURVIVAL,"One real integrated survival owner required");
                var raw=new VerifiedPlayerSaveBarrier().persist(s.actor);require(NativeOwnedItems.read(raw).equals(NativeOwnedItems.read(s.baseline))&&progress(raw).equals(progress(s.baseline))&&atlas(raw).equals(atlas(s.baseline)),"Native owner load must preserve paid state");
                require(s.server.overworld().getBlockState(source()).is(Blocks.STONE)&&s.server.overworld().isEmptyBlock(source().above()),"Existing safe stone source required");
                require(moving(s)==0,"No unfinished block lease on initial/reloaded world");s.vehicle();
                s.proof.put("loaded",raw);s.proof.putBoolean("singleplayerOwner",true);s.proof.putBoolean("memoryConnection",true);s.proof.putString("serverClass",s.server.getClass().getName());
                if(reload())require(new ProgressService().hasLearnedPower(s.owner,"legacyoftheforce:leap")&&progress(raw).getInt("skillPoints")==9,"Earned learned leap and spent point must reload");
                else require(progress(raw).getInt("skillPoints")==10&&!new ProgressService().hasLearnedPower(s.owner,"legacyoftheforce:leap"),"Actual unspent point and new learning opportunity required");
                s.initialized=true;feedback(s,"READY");return;
            }
            require(s.actor.isAlive()&&!s.actor.hasDisconnected()&&s.server.getPlayerList().getPlayer(s.owner)==s.actor,"Original integrated owner must remain alive and connected");s.maxY=Math.max(s.maxY,s.actor.getY());
        }catch(Exception failure){fail(s,failure);}
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){
        if(!enabled())return;
        event.getDispatcher().register(Commands.literal("lotf_solo_adventure").then(Commands.argument("phase",StringArgumentType.word()).executes(ctx->{
            var actor=ctx.getSource().getPlayerOrException();var s=SESSIONS.get(actor.server);
            try{require(s!=null&&s.initialized&&s.actor==actor&&!s.finished,"Bound original integrated owner required");record(s,StringArgumentType.getString(ctx,"phase"));return 1;}
            catch(Exception failure){if(s!=null)fail(s,failure);else LegacyOfTheForce.LOGGER.error("SOLO_ADVENTURE_SERVER_FAILED",failure);return 0;}
        })));
    }
    private static SaberData saber(Session s){return s.actor.getInventory().items.stream().filter(stack->stack.is(SaberContent.SABER.get())).map(stack->stack.get(SaberContent.ASSEMBLY.get())).filter(Objects::nonNull).findFirst().orElseThrow();}
    private static void record(Session s,String phase)throws Exception{
        require(s.phase<s.phases.size()&&s.phases.get(s.phase).equals(phase),"Finite ordered solo phases required: "+phase);
        require(PlayerInventoryHooks.ready(s.actor),"Phase boundary requires an empty cursor and settled inventory operations");
        var actor=s.actor;var raw=new VerifiedPlayerSaveBarrier().persist(actor);var p=progress(raw);var original=progress(s.baseline);
        require(p.getInt("level")==original.getInt("level")&&p.getLong("totalXpEarned")==original.getLong("totalXpEarned")&&p.getInt("alignmentTenths")==original.getInt("alignmentTenths"),"Solo itinerary must not grant levels/XP/alignment");
        require(new ProgressService().hasLearnedPower(s.owner,"legacyoftheforce:sense")&&new ProgressService().hasLearnedPower(s.owner,"legacyoftheforce:leap")&&p.getInt("skillPoints")==9,"Two actual learned powers and one paid point required");
        var row=new CompoundTag();row.putString("phase",phase);row.put("player",raw);row.putLong("gameTime",s.server.overworld().getGameTime());
        switch(phase){
            case "SABER_OFF"->require(!saber(s).active(),"Native saber use must extinguish owned active saber");
            case "SABER_ON"->require(saber(s).active()&&NativeOwnedItems.read(raw).equals(NativeOwnedItems.read(s.baseline)),"Native ignition must restore actual source items/slots");
            case "LEAP"->{require(s.maxY>s.baseline.getList("Pos",Tag.TAG_DOUBLE).getDouble(1)+.2&&p.getDouble("forceEnergy")<p.getDouble("maxForceEnergy")-PowerCatalog.get("legacyoftheforce:leap").orElseThrow().energy()/2,"Paid native leap impulse must occur");row.putDouble("maxY",s.maxY);}
            case "BLOCK_DENIED"->{require(p.getInt("level")<ForceConfig.STONE_LEVEL.get()&&moving(s)==0&&actor.serverLevel().getBlockState(source()).is(Blocks.STONE),"Level11 must not bypass the stone unlock threshold");
                require(p.getDouble("forceEnergy")==p.getDouble("maxForceEnergy")&&NativeOwnedItems.read(raw).equals(NativeOwnedItems.read(s.baseline)),"Rejected stone grab must not spend energy or alter inventory");row.putInt("requiredStoneLevel",ForceConfig.STONE_LEVEL.get());}
            case "MOUNTED"->{require(actor.getVehicle()==s.vehicle()&&s.vehicle().isPilotPassenger(actor),"Native owned pilot seat required");s.mounted=s.vehicle().saveWithoutId(new CompoundTag());row.put("vehicle",s.mounted.copy());}
            case "DRIVEN"->{var current=s.vehicle().saveWithoutId(new CompoundTag());var a=s.mounted.getList("Pos",Tag.TAG_DOUBLE);var b=current.getList("Pos",Tag.TAG_DOUBLE);
                double dx=a.getDouble(0)-b.getDouble(0),dz=a.getDouble(2)-b.getDouble(2);require(dx*dx+dz*dz>.0001&&current.getCompound("vehicleState").getDouble("energy")<s.mounted.getCompound("vehicleState").getDouble("energy"),"Native input must move owned speeder horizontally and spend charge");row.put("vehicle",current);}
            case "PARKED"->require(!actor.isPassenger(),"Native dismount required");
            case "CRAFTED"->require(actor.getInventory().countItem(SpeederContent.ENERGY_CELL.get())==count(s.baseline,"legacyoftheforce:speeder_energy_cell")+2,"Two natively crafted fuel cells in addition to retained original fuel required");
            case "PLACED"->{require(actor.level().dimension().equals(PlanetId.ILUM.dimension())&&actor.getInventory().countItem(PlanetContent.TERMINAL_ITEM.get())==count(s.baseline,"legacyoftheforce:galactic_terminal")-1,"Return terminal must spend one originally owned portable item");
                var placed=new ArrayList<BlockPos>();for(var pos:BlockPos.betweenClosed(actor.blockPosition().offset(-3,-2,-3),actor.blockPosition().offset(3,2,3)))if(actor.serverLevel().getBlockState(pos).is(PlanetContent.TERMINAL.get()))placed.add(pos.immutable());
                require(placed.size()==1,"One actual nearby return terminal required");var pos=placed.getFirst();row.putIntArray("terminal",new int[]{pos.getX(),pos.getY(),pos.getZ()});}
            case "AWAY","HOME"->{var receipt=AtomicNbtFile.read(s.root.resolve("data/legacyoftheforce/travel/"+s.owner+".nbt"),262144);boolean home=phase.equals("HOME");
                require(actor.level().dimension().equals(home?Level.OVERWORLD:PlanetId.ILUM.dimension())&&receipt.getString("phase").equals("DONE")&&receipt.getString("kind").equals(home?"RETURN":"OUTBOUND"),"Real completed solo travel required");row.put("journal",receipt);}
            case "FINISHED"->{require(moving(s)==0&&actor.serverLevel().getBlockState(source()).is(Blocks.STONE)&&!actor.isPassenger(),"Final native world must be safe and restored");
                require(p.getDouble("forceEnergy")==p.getDouble("maxForceEnergy"),"Wait for natural energy regeneration before persisted comparison");
                var a=actor.getData(PlanetContent.ATLAS.get()).view().orElseThrow();require(a.revision()==8&&a.known(PlanetId.ILUM)&&a.known(PlanetId.TATOOINE)&&!a.returnCredit()&&a.pending()==null,"Paid solo round trip and advanced atlas must persist");
                row.put("vehicle",s.vehicle().saveWithoutId(new CompoundTag()));}
            default->{}
        }
        s.snapshots.add(row);s.phase++;write(s,false);feedback(s,"ACK_"+phase);
        if(s.phase==s.phases.size()){write(s,true);s.finished=true;feedback(s,"PASS");LegacyOfTheForce.LOGGER.info("SOLO_ADVENTURE_SERVER_PASS mode={}",mode());}
    }
    private static void write(Session s,boolean passed)throws Exception{
        s.proof.putInt("schemaVersion",1);s.proof.putString("mode",mode());s.proof.putString("source",System.getProperty("lotf.validation.source",""));s.proof.putLong("pid",ProcessHandle.current().pid());s.proof.putUUID("owner",s.owner);
        s.proof.putLong("jvmStartedEpochMillis",java.lang.management.ManagementFactory.getRuntimeMXBean().getStartTime());
        s.proof.putString("scope","native_integrated_owner_paid_adventure_learning_force_vehicle_travel_reload");s.proof.put("baseline",s.baseline);s.proof.put("snapshots",s.snapshots);s.proof.putBoolean("passed",passed);
        AtomicNbtFile.write(s.root.resolve("validation/solo-adventure-"+mode()+"-server.nbt"),s.proof,4*1024*1024);
    }
    private static void fail(Session s,Exception failure){s.finished=true;s.proof.putString("error",failure.toString());try{write(s,false);}catch(Exception secondary){failure.addSuppressed(secondary);}if(s.actor!=null)feedback(s,"FAILED");LegacyOfTheForce.LOGGER.error("SOLO_ADVENTURE_SERVER_FAILED",failure);}
}
