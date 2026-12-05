package com.legacyoftheforce.planets;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.api.PlayerInventoryHooks;
import com.legacyoftheforce.core.operation.*;
import com.legacyoftheforce.speeder.SpeederContent;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Twelve paid round trips through native menus; supplies and home camps are explicit fixtures. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class FinalPlanetVoyagesValidation {
    private static final Map<MinecraftServer,Session> SESSIONS=new IdentityHashMap<>();
    private static final class Session {
        final MinecraftServer server;final Path root;final long started;final List<ServerPlayer> actors=new ArrayList<>();
        final CompoundTag proof=new CompoundTag();final ListTag cases=new ListTag(),initial=new ListTag(),sockets=new ListTag();
        final Map<Long,UUID> pending=new HashMap<>();long sequence,entered;int trip,stage;boolean finished;CompoundTag current;
        Session(MinecraftServer server,Path root){this.server=server;this.root=root;started=server.overworld().getGameTime();}
        ServerPlayer actor(){return actors.get(trip%2);}
        PlanetId planet(){return PlanetId.values()[trip/2];}
        void action(String kind,String value){long id=++sequence;pending.put(id,actor().getUUID());actor().sendSystemMessage(Component.literal("LOTF_FINAL_ACTION "+id+" "+kind+" "+value));entered=server.overworld().getGameTime();}
    }
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    private static BlockPos camp(int role){return new BlockPos(200+32*role,65,200);}
    private static BlockPos terminal(int role){return camp(role).offset(2,0,0);}
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){
        if(!Boolean.getBoolean("lotf.validation.finalVoyages"))return;
        event.getDispatcher().register(Commands.literal("lotf_final_ack").then(Commands.argument("sequence",LongArgumentType.longArg(1,10000)).executes(ctx->{
            var actor=ctx.getSource().getPlayerOrException();var s=SESSIONS.get(actor.server);long id=LongArgumentType.getLong(ctx,"sequence");
            if(s==null||!actor.getUUID().equals(s.pending.get(id)))return 0;s.pending.remove(id);return 1;
        })));
    }
    @SubscribeEvent public static void start(ServerStartedEvent event){
        if(!Boolean.getBoolean("lotf.validation.finalVoyages"))return;var server=event.getServer();
        var root=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        require(!Boolean.getBoolean("lotf.validation.finalCampaign")&&!Boolean.getBoolean("lotf.validation.finalRecovery")&&server.isDedicatedServer()
                &&server.getPort()==25589&&root.getParent().getFileName().toString().startsWith("run-final-"),"Exclusive isolated travel campaign required");
        require(!Files.exists(root.resolve("validation/final-planet-voyages-server.nbt")),"Preserve previous voyage proof");
        require(TravelConfig.OUTBOUND_CELLS.get()==1&&TravelConfig.RETURN_RESERVE_CELLS.get()==1,"Declared default two-cell round-trip price required");
        server.overworld().getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
        SESSIONS.put(server,new Session(server,root));
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){SESSIONS.remove(event.getServer());}
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        var s=SESSIONS.get(event.getServer());if(s==null||s.finished)return;
        try {
            long now=s.server.overworld().getGameTime();require(now-s.started<12000,"Six-planet campaign deadline exceeded");
            if(s.actors.isEmpty()){
                for(String name:List.of("FinalOne","FinalTwo"))if(!PlayerInventoryHooks.ready(s.server.getPlayerList().getPlayerByName(name)))return;
                initialize(s);return;
            }
            for(var actor:s.actors)require(PlayerInventoryHooks.ready(actor),"Both original socket actors must stay alive and connected");
            if(!s.pending.isEmpty()){require(now-s.entered<1600,"Native travel action timed out");return;}
            if(s.trip==12){finish(s);return;}
            if(s.stage==0){
                var actor=s.actor();require(actor.level().dimension().equals(Level.OVERWORLD),"Round trip starts at home");
                s.current=new CompoundTag();s.current.putInt("role",s.trip%2);s.current.putString("planet",s.planet().id().toString());
                s.current.put("before",new VerifiedPlayerSaveBarrier().persist(actor));
                var pos=terminal(s.trip%2);s.action("travel_decode",s.planet().key()+" "+pos.getX()+" "+pos.getY()+" "+pos.getZ());s.stage=1;return;
            }
            if(s.stage==1){checkpoint(s,"decoded",TravelTransaction.Kind.DISCOVER,1);s.action("travel_out",s.planet().key());s.stage=2;return;}
            if(s.stage==2){checkpoint(s,"arrived",TravelTransaction.Kind.OUTBOUND,2);require(s.actor().level().dimension().equals(s.planet().dimension()),"Actual target dimension required");
                s.action("travel_return",s.planet().key());s.stage=3;return;}
            checkpoint(s,"returned",TravelTransaction.Kind.RETURN,0);
            require(s.actor().level().dimension().equals(Level.OVERWORLD)&&s.actor().distanceToSqr(camp(s.trip%2).getX()+.5,65,camp(s.trip%2).getZ()+.5)<16,"Actual return to original home required");
            int visits=s.trip/2+1;require(s.actor().getInventory().countItem(SpeederContent.ENERGY_CELL.get())==12-visits*2
                    &&s.actor().getInventory().countItem(PlanetContent.TERMINAL_ITEM.get())==6-visits,"Only paid fuel and placed portable terminal may be spent");
            s.cases.add(s.current);s.current=null;s.trip++;s.stage=0;write(s,false);
        }catch(Exception failure){
            s.finished=true;s.proof.putString("error",failure.toString());try{write(s,false);}catch(Exception secondary){failure.addSuppressed(secondary);}
            LegacyOfTheForce.LOGGER.error("FINAL_VOYAGES_SERVER_FAILED",failure);
        }
    }
    private static void initialize(Session s)throws Exception{
        require(s.server.getPlayerList().getPlayerCount()==2,"Exactly two native clients required");
        for(int role=0;role<2;role++){
            var actor=s.server.getPlayerList().getPlayerByName(role==0?"FinalOne":"FinalTwo");var connection=actor.connection.getConnection();
            require(!connection.isMemoryConnection()&&connection.getRemoteAddress() instanceof InetSocketAddress a&&a.getAddress().isLoopbackAddress()
                    &&!s.server.getPlayerList().isOp(actor.getGameProfile())&&actor.gameMode.getGameModeForPlayer()==GameType.SURVIVAL
                    &&actor.getInventory().isEmpty()&&actor.getData(PlanetContent.ATLAS.get()).view().orElseThrow().revision()==0,"Fresh non-OP survival fixture required");
            var row=new CompoundTag();row.putUUID("owner",actor.getUUID());row.putString("remote",connection.getRemoteAddress().toString());row.putBoolean("operator",false);row.putBoolean("memory",false);s.sockets.add(row);
            var pos=camp(role);var world=s.server.overworld();
            for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++){world.getChunkAt(pos.offset(x,0,z));world.setBlockAndUpdate(pos.offset(x,-1,z),Blocks.STONE.defaultBlockState());for(int y=0;y<4;y++)world.setBlockAndUpdate(pos.offset(x,y,z),Blocks.AIR.defaultBlockState());}
            world.setBlockAndUpdate(terminal(role),PlanetContent.TERMINAL.get().defaultBlockState());
            actor.teleportTo(world,pos.getX()+.5,pos.getY(),pos.getZ()+.5,Set.of(),0,0);
            actor.getInventory().setItem(0,new ItemStack(PlanetContent.TERMINAL_ITEM.get(),6));actor.getInventory().setItem(1,new ItemStack(SpeederContent.ENERGY_CELL.get(),12));
            for(var planet:PlanetId.values())actor.getInventory().setItem(2+planet.ordinal(),new ItemStack(PlanetContent.coordinates(planet)));
            actor.getInventory().setChanged();actor.inventoryMenu.broadcastChanges();s.actors.add(actor);s.initial.add(new VerifiedPlayerSaveBarrier().persist(actor));
        }
        require(!s.sockets.getCompound(0).getString("remote").equals(s.sockets.getCompound(1).getString("remote")),"Distinct loopback sockets required");
    }
    private static void checkpoint(Session s,String name,TravelTransaction.Kind kind,int cost)throws Exception{
        var actor=s.actor();var raw=AtomicNbtFile.read(s.root.resolve("data/legacyoftheforce/travel/"+actor.getUUID()+".nbt"),262144);var record=new TravelTransaction(raw).view();
        require(record.owner().equals(actor.getUUID())&&record.kind()==kind&&record.planet()==s.planet()&&record.cost()==cost&&record.phase()==TravelTransaction.Phase.DONE,"Completed native paid journal required");
        var player=new VerifiedPlayerSaveBarrier().persist(actor);require(record.after().get("Inventory").equals(player.get("Inventory"))
                &&new TravelTransaction(raw).activeImage().get("atlas").equals(actor.getData(PlanetContent.ATLAS.get()).tag()),"Native player must match durable active paid receipt");
        var row=new CompoundTag();row.put("player",player);row.put("journal",raw);s.current.put(name,row);
    }
    private static void write(Session s,boolean passed)throws Exception{
        s.proof.putInt("schemaVersion",1);s.proof.putLong("pid",ProcessHandle.current().pid());s.proof.putString("source",System.getProperty("lotf.validation.source",""));
        s.proof.putString("scope","six_planets_twelve_paid_round_trips_supplied_charts_fuel_portable_terminals");s.proof.put("initial",s.initial);s.proof.put("sockets",s.sockets);s.proof.put("cases",s.cases);s.proof.putBoolean("passed",passed);
        if(s.current!=null)s.proof.put("incompleteCase",s.current.copy());AtomicNbtFile.write(s.root.resolve("validation/final-planet-voyages-server.nbt"),s.proof,4*1024*1024);
    }
    private static void finish(Session s)throws Exception{
        var players=new ListTag();for(var actor:s.actors){var view=actor.getData(PlanetContent.ATLAS.get()).view().orElseThrow();require(view.revision()==18&&view.knownPlanets().size()==6&&!view.returnCredit()&&view.pending()==null,"All six destinations and eighteen durable transactions required");players.add(new VerifiedPlayerSaveBarrier().persist(actor));}
        s.proof.put("after",players);write(s,true);s.finished=true;LegacyOfTheForce.LOGGER.info("FINAL_VOYAGES_SERVER_PASS");
        for(var actor:s.actors){actor.sendSystemMessage(Component.literal("LOTF_FINAL_PASS"));actor.sendSystemMessage(Component.literal("LOTF_FINAL_ACTION "+(++s.sequence)+" finish"));}
    }
}
