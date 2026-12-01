package com.legacyoftheforce.lightsaber;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.content.AdventureRoute;
import com.legacyoftheforce.core.api.RareEnderCheckpoint;
import com.legacyoftheforce.core.operation.*;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.nio.file.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Observes an actual click and pauses only for the owned launcher's verified process kill. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class SaberEnderCrashValidation {
    private static final boolean RECOVER=Boolean.getBoolean("lotf.validation.saberEnderCheckpointRecover");
    private static final boolean DEPOSIT=Boolean.getBoolean("lotf.validation.enderDeposit");
    private static final Map<MinecraftServer,Session> SESSIONS=new IdentityHashMap<>();
    private static final class Session {
        final Path root;final long start;final CompoundTag source,point;final ListTag before=new ListTag(),frames=new ListTag(),clicks=new ListTag(),baseline=new ListTag();final Set<UUID> seen=new HashSet<>();List<ServerPlayer> actors=List.of();String stage="WAIT";long readyAt;
        Session(MinecraftServer server,Path root)throws java.io.IOException{this.root=root;start=server.overworld().getGameTime();source=AtomicNbtFile.read(root.resolve("validation/adventure-saberender-server.nbt"),4194304);point=RECOVER?AtomicNbtFile.read(root.resolve("validation/"+checkpointName()),4194304):null;if(RECOVER)require(point.getBoolean("deposit")==DEPOSIT,"Recovered direction must match the actual interrupted click");}
    }
    private static String artifact(){return RECOVER?"saberendercheckpointrecover":"saberendercrash";}
    private static String checkpointName(){return DEPOSIT?"saber-ender-deposit-checkpoint.nbt":"saber-ender-checkpoint.nbt";}
    private static void require(boolean value,String why){if(!value)throw new IllegalStateException(why);}
    private static void send(ServerPlayer actor,String message){actor.sendSystemMessage(Component.literal("LOTF_ENDER_CRASH_"+message));}
    private static UUID target(Session s,int role){return s.source.getList("targets",Tag.TAG_COMPOUND).getCompound(role).getUUID("saber");}
    private static UUID identity(ItemStack stack){var data=stack.get(SaberContent.ASSEMBLY.get());return data==null?null:data.tag().getUUID("saberId");}
    private static boolean stored(Session s,int role){if(role==1)return true;if(!RECOVER)return !DEPOSIT;boolean paid=s.point.getString("stage").equals("AFTER_DURABLE");return DEPOSIT?paid:!paid;}
    private static CompoundTag items(ServerPlayer actor){return NativeOwnedItems.capture(actor);}
    private static void frame(Session s,String phase)throws java.io.IOException{var tag=new CompoundTag();tag.putString("phase",phase);var players=new ListTag();for(var actor:s.actors){var value=new CompoundTag();value.putUUID("owner",actor.getUUID());value.put("disk",NativeOwnedItems.read(new VerifiedPlayerSaveBarrier().read(actor)));value.put("live",items(actor));players.add(value);}tag.put("players",players);s.frames.add(tag);}
    @SubscribeEvent public static void start(ServerStartedEvent event)throws Exception{
        if(!Boolean.getBoolean("lotf.validation.adventureSaberEnderCrash"))return;var server=event.getServer();var root=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();require(root.getParent().getFileName().toString().startsWith("run-adventure-")&&Files.exists(root.resolve("validation/adventure-saberender-server.nbt"))&&Files.exists(root.resolve("validation/"+checkpointName()))==RECOVER,"Stopped native Ender source or actual crash world required");
        if(!RECOVER)RareEnderCheckpoint.Stage.valueOf(System.getProperty("lotf.validation.enderCheckpoint",""));SESSIONS.put(server,new Session(server,root));
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){SESSIONS.remove(event.getServer());}
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){
        if(!Boolean.getBoolean("lotf.validation.adventureSaberEnderCrash"))return;event.getDispatcher().register(Commands.literal("lotf_ender_crash_test").then(Commands.argument("phase",StringArgumentType.word()).executes(ctx->{
            var actor=ctx.getSource().getPlayerOrException();var s=SESSIONS.get(actor.server);
            try{
                require(s!=null&&s.actors.contains(actor),"Known native Ender observer required");String phase=StringArgumentType.getString(ctx,"phase");
                if(phase.equals("seen")){require(s.stage.equals("OBSERVE")&&actor.containerMenu instanceof ChestMenu&&RareEnderStorage.accessible(actor,actor.containerMenu)&&s.seen.add(actor.getUUID()),"One active Ender acknowledgement per socket");frame(s,"seen_"+actor.getGameProfile().getName());return 1;}
                if(DEPOSIT&&!RECOVER&&phase.equals("selected")){
                    require(s.stage.equals("SELECT")&&actor==s.actors.getFirst()&&actor.containerMenu instanceof ChestMenu menu&&menu.getContainer().isEmpty()&&target(s,0).equals(identity(menu.getCarried())),"Real selected cursor required before arming deposit");
                    frame(s,"selected");for(var player:s.actors){var disk=NativeOwnedItems.read(new VerifiedPlayerSaveBarrier().read(player));require(disk.equals(items(player)),"Selection must already be durably owned before the interrupted deposit");s.baseline.add(disk);}s.stage="CLICK";send(actor,"STORE");return 1;
                }
                require(RECOVER&&actor==s.actors.getFirst(),"Only recovery primary moves the original target");
                if(phase.equals("withdrawn")){require(s.stage.equals("PLAY")&&actor.containerMenu instanceof ChestMenu menu&&menu.getContainer().isEmpty()&&target(s,0).equals(identity(menu.getCarried())),"One withdrawn target required");frame(s,"withdrawn");send(actor,"STORE");s.stage="STORE";}
                else if(phase.equals("stored")){require(Set.of("PLAY","STORE").contains(s.stage)&&actor.containerMenu instanceof ChestMenu menu&&menu.getCarried().isEmpty()&&target(s,0).equals(identity(menu.getSlot(0).getItem())),"One stored target required");frame(s,"stored");send(actor,"CLOSE");s.stage="CLOSE";}
                else if(phase.equals("closed")){require(s.stage.equals("CLOSE")&&actor.containerMenu==actor.inventoryMenu&&actor.getInventory().countItem(SaberContent.SABER.get())==1,"Native close preserves other hilt");finish(actor.server,s);}
                else throw new IllegalStateException("Unexpected Ender recovery phase "+phase);
            }catch(Exception failure){if(s!=null)s.stage="FAILED";LegacyOfTheForce.LOGGER.error("ADVENTURE_{}_SERVER_FAILED",artifact().toUpperCase(Locale.ROOT),failure);send(actor,"FAILED");}return 1;
        })));
    }
    @SubscribeEvent public static void checkpoint(RareEnderCheckpoint event)throws Exception{
        for(var entry:SESSIONS.entrySet()){
            var s=entry.getValue();if(!Set.of("CLICK","PLAY","STORE").contains(s.stage)||!event.actor.equals(s.actors.getFirst().getUUID()))continue;
            var actor=s.actors.getFirst();var value=new CompoundTag();value.putString("stage",event.stage.name());value.putUUID("operation",event.operation);value.put("disk",NativeOwnedItems.read(new VerifiedPlayerSaveBarrier().read(actor)));value.put("live",items(actor));s.clicks.add(value);
            if(RECOVER||!event.stage.name().equals(System.getProperty("lotf.validation.enderCheckpoint","")))continue;
            require(s.seen.size()==2&&entry.getKey().getPlayerList().getPlayerCount()==2,"Both observed sockets required before kill");var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putBoolean("deposit",DEPOSIT);proof.putLong("pid",ProcessHandle.current().pid());proof.putString("world",s.root.toString());proof.putString("stage",event.stage.name());proof.putUUID("operation",event.operation);proof.putUUID("actor",actor.getUUID());proof.putUUID("target",target(s,0));proof.put("before",s.before);proof.put("baseline",s.baseline);proof.put("frames",s.frames);proof.put("clicks",s.clicks);
            var disk=new ListTag();var live=new ListTag();for(var player:s.actors){disk.add(NativeOwnedItems.read(new VerifiedPlayerSaveBarrier().read(player)));live.add(items(player));}proof.put("disk",disk);proof.put("live",live);AtomicNbtFile.write(s.root.resolve("validation/"+checkpointName()),proof,4194304);s.stage="CHECKPOINT";LegacyOfTheForce.LOGGER.info("ENDER_CRASH_READY stage={} deposit={} pid={}",event.stage,DEPOSIT,ProcessHandle.current().pid());Thread.sleep(15000);throw new IllegalStateException("Owned launcher did not kill during bounded Ender checkpoint pause");
        }
    }
    private static void finish(MinecraftServer server,Session s)throws java.io.IOException{
        frame(s,"closed");var after=new ListTag();for(var actor:s.actors)after.add(new VerifiedPlayerSaveBarrier().persist(actor));server.saveEverything(true,true,true);var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putBoolean("deposit",DEPOSIT);proof.putLong("pid",ProcessHandle.current().pid());proof.put("before",s.before);proof.put("after",after);proof.put("frames",s.frames);proof.put("clicks",s.clicks);proof.putString("originalStage",s.point.getString("stage"));AtomicNbtFile.write(s.root.resolve("validation/adventure-"+artifact()+"-server.nbt"),proof,4194304);s.stage="PASS";for(var actor:s.actors)send(actor,"PASS");LegacyOfTheForce.LOGGER.info("ADVENTURE_{}_SERVER_PASS",artifact().toUpperCase(Locale.ROOT));
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        var server=event.getServer();var s=SESSIONS.get(server);if(s==null||Set.of("PASS","FAILED","CHECKPOINT").contains(s.stage))return;
        try{
            require(server.overworld().getGameTime()-s.start<6000,"Native Ender interruption deadline");
            if(s.stage.equals("WAIT")){
                var one=server.getPlayerList().getPlayerByName(AdventureRoute.NAMES.get(0));var two=server.getPlayerList().getPlayerByName(AdventureRoute.NAMES.get(1));if(one==null||two==null)return;if(s.readyAt==0)s.readyAt=server.overworld().getGameTime()+40;if(server.overworld().getGameTime()<s.readyAt)return;require(server.getPlayerList().getPlayerCount()==2,"Two native sockets required");s.actors=List.of(one,two);
                for(int role=0;role<2;role++){var actor=s.actors.get(role);require(!actor.hasPermissions(2)&&!actor.connection.getConnection().isMemoryConnection()&&actor.getInventory().countItem(SaberContent.SABER.get())==(stored(s,role)?1:2)&&actor.canInteractWithBlock(SaberEnderNetworkValidation.storage(role),0),"Native source/recovered inventory and reach required");require(stored(s,role)?target(s,role).equals(identity(actor.getEnderChestInventory().getItem(0))):actor.getEnderChestInventory().isEmpty(),"Expected recovered Ender owner required");s.before.add(new VerifiedPlayerSaveBarrier().persist(actor));var pos=SaberEnderNetworkValidation.storage(role);send(actor,"OPEN "+pos.getX()+" "+pos.getY()+" "+pos.getZ()+" "+target(s,role)+" "+(stored(s,role)?1:0));}s.stage="OBSERVE";
            }else if(s.stage.equals("OBSERVE")&&s.seen.size()==2){s.stage=RECOVER?"PLAY":DEPOSIT?"SELECT":"CLICK";send(s.actors.getFirst(),stored(s,0)?"WITHDRAW":"SELECT");}
        }catch(Exception failure){s.stage="FAILED";LegacyOfTheForce.LOGGER.error("ADVENTURE_{}_SERVER_FAILED",artifact().toUpperCase(Locale.ROOT),failure);for(var actor:s.actors)send(actor,"FAILED");}
    }
}
