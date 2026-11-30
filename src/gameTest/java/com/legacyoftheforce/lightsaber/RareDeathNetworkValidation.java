package com.legacyoftheforce.lightsaber;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.content.AdventureRoute;
import com.legacyoftheforce.core.api.RareDeathCheckpoint;
import com.legacyoftheforce.core.operation.*;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.nio.file.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.*;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Native deaths and respawns; fixture controls rule/spawnpoint, never grants or restores items. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class RareDeathNetworkValidation {
    private static final Map<MinecraftServer,Session> SESSIONS=new IdentityHashMap<>();
    private static final class Session {
        final Path root;final long started;final ListTag before=new ListTag(),frames=new ListTag(),checkpoints=new ListTag();
        ServerPlayer actor,peer,dead;UUID owner;boolean keep,originalKeep;String stage="WAIT";long last;
        Session(MinecraftServer server,Path root){this.root=root;started=server.overworld().getGameTime();originalKeep=server.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY);}
    }
    private static void require(boolean value,String why){if(!value)throw new IllegalStateException(why);}
    private static void send(ServerPlayer actor,String message){actor.sendSystemMessage(Component.literal("LOTF_RARE_DEATH_"+message));}
    private static CompoundTag image(ServerPlayer actor){var full=actor.saveWithoutId(new CompoundTag());var result=NativeOwnedItems.read(full);result.putUUID("UUID",actor.getUUID());result.putFloat("Health",actor.getHealth());result.putString("Dimension",actor.serverLevel().dimension().location().toString());result.put("progress",full.getCompound("neoforge:attachments").getCompound("legacyoftheforce:player_progress"));result.put("receipt",actor.getData(SaberContent.DEATH_RECEIPT).tag());return result;}
    private static void frame(Session s,String phase)throws java.io.IOException{var tag=new CompoundTag();tag.putString("phase",phase);tag.putBoolean("keep",s.keep);tag.put("actor",image(s.actor));tag.put("peer",image(s.peer));tag.put("disk",NativeOwnedItems.read(new VerifiedPlayerSaveBarrier().read(s.actor)));s.frames.add(tag);}
    @SubscribeEvent public static void start(ServerStartedEvent event)throws Exception{
        if(!Boolean.getBoolean("lotf.validation.adventureRareDeath"))return;var server=event.getServer();var root=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();require(root.getParent().getFileName().toString().startsWith("run-adventure-")&&Files.exists(root.resolve("validation/adventure-saberenderrecover-server.nbt"))&&!Files.exists(root.resolve("validation/adventure-raredeath-server.nbt")),"Fresh copy of stopped verified Ender recovery required");SESSIONS.put(server,new Session(server,root));
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){SESSIONS.remove(event.getServer());}
    @SubscribeEvent public static void stopping(ServerStoppingEvent event)throws java.io.IOException{
        var s=SESSIONS.get(event.getServer());if(s==null||s.stage.equals("PASS"))return;var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putString("stage",s.stage);proof.put("before",s.before);proof.put("frames",s.frames);proof.put("checkpoints",s.checkpoints);AtomicNbtFile.write(s.root.resolve("validation/rare-death-unfinished.nbt"),proof,4194304);
    }
    @SubscribeEvent public static void checkpoint(RareDeathCheckpoint event){
        for(var entry:SESSIONS.entrySet()){
            var s=entry.getValue();if(!event.actor.equals(s.owner))continue;var actor=entry.getKey().getPlayerList().getPlayer(s.owner);require(actor!=null,"Native death actor must still be bound");
            try{
                var tag=new CompoundTag();tag.putUUID("operation",event.operation);tag.putString("stage",event.stage.name());tag.putBoolean("keep",s.keep);tag.put("actor",image(actor));tag.put("disk",NativeOwnedItems.read(new VerifiedPlayerSaveBarrier().read(actor)));
                if(event.stage!=RareDeathCheckpoint.Stage.MENU_RELEASED){
                    var record=AtomicNbtFile.read(s.root.resolve("data/legacyoftheforce/rare_deaths/"+event.operation+".nbt"),262144);tag.put("journal",record);
                    if(event.stage==RareDeathCheckpoint.Stage.ENTITY_DURABLE){
                        var sources=record.getCompound("payload").getList("entities",Tag.TAG_COMPOUND);var nativeEntities=new ListTag();
                        for(var raw:sources){var data=((CompoundTag)raw).getCompound("data");var pos=data.getList("Pos",Tag.TAG_DOUBLE);var chunk=new ChunkPos(net.minecraft.core.BlockPos.containing(pos.getDouble(0),pos.getDouble(1),pos.getDouble(2)));var disk=new VerifiedEntitySaveBarrier().read(actor.serverLevel(),chunk).orElseThrow().getList("Entities",Tag.TAG_COMPOUND);var matches=disk.stream().map(value->(CompoundTag)value).filter(value->value.hasUUID("UUID")&&value.getUUID("UUID").equals(data.getUUID("UUID"))).toList();require(matches.size()==1,"One durable native death entity per source");nativeEntities.add(matches.getFirst().copy());}tag.put("nativeEntities",nativeEntities);
                    }
                }s.checkpoints.add(tag);
            }catch(java.io.IOException failure){throw new java.io.UncheckedIOException(failure);}
        }
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){
        if(!Boolean.getBoolean("lotf.validation.adventureRareDeath"))return;
        event.getDispatcher().register(Commands.literal("lotf_rare_death_test").then(Commands.argument("phase",StringArgumentType.word()).executes(ctx->{
            var actor=ctx.getSource().getPlayerOrException();var s=SESSIONS.get(actor.server);
            try{
                require(s!=null&&actor.getUUID().equals(s.owner),"Known primary socket required");String phase=StringArgumentType.getString(ctx,"phase");
                if(phase.equals("cursor")){
                    require(s.stage.equals("SELECT")&&actor.containerMenu==actor.inventoryMenu&&actor.getInventory().countItem(SaberContent.SABER.get())==0&&actor.inventoryMenu.getCarried().is(SaberContent.SABER.get()),"Real selected personal cursor required");
                    s.actor=actor;new VerifiedPlayerSaveBarrier().persist(actor);frame(s,"cursor");s.dead=actor;s.stage="DEAD";send(actor,"DIE");require(actor.hurt(actor.damageSources().genericKill(),10000)&&actor.isDeadOrDying(),"Actual native lethal damage required");frame(s,"dead");
                }else if(phase.equals("respawned")){
                    require(s.stage.equals("DEAD")&&actor!=s.dead&&actor.isAlive(),"Actual replacement respawn player required");s.actor=actor;frame(s,"respawned");s.stage="COLLECT";s.last=actor.server.overworld().getGameTime();send(actor,s.keep?"CURSOR_RETURN":"COLLECT");
                }else if(phase.equals("returned")){require(s.keep&&s.stage.equals("COLLECT")&&actor.inventoryMenu.getCarried().isEmpty(),"Retained native cursor must be returned by a real click");frame(s,"returned");}
                else throw new IllegalStateException("Unexpected death phase "+phase);
            }catch(Exception failure){if(s!=null)s.stage="FAILED";LegacyOfTheForce.LOGGER.error("ADVENTURE_RAREDEATH_SERVER_FAILED",failure);send(actor,"FAILED");}return 1;
        })));
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        var server=event.getServer();var s=SESSIONS.get(server);if(s==null||Set.of("PASS","FAILED").contains(s.stage))return;
        try{
            require(server.overworld().getGameTime()-s.started<9000,"Native death deadline "+s.stage);
            if(s.stage.equals("WAIT")){
                s.actor=server.getPlayerList().getPlayerByName(AdventureRoute.NAMES.get(0));s.peer=server.getPlayerList().getPlayerByName(AdventureRoute.NAMES.get(1));if(s.actor==null||s.peer==null)return;require(server.getPlayerList().getPlayerCount()==2,"Two native sockets required");s.owner=s.actor.getUUID();
                for(var actor:List.of(s.actor,s.peer)){require(!actor.hasPermissions(2)&&!actor.connection.getConnection().isMemoryConnection()&&actor.getInventory().countItem(SaberContent.SABER.get())==1&&actor.getEnderChestInventory().countItem(SaberContent.SABER.get())==1,"Paid inventory/Ender and non-OP sockets required");s.before.add(new VerifiedPlayerSaveBarrier().persist(actor));}
                s.actor.setRespawnPosition(Level.OVERWORLD,AdventureRoute.camp(0),0,true,false);server.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(false,server);s.stage="SELECT";send(s.actor,"SELECT");send(s.peer,"WATCH");
            }else{
                require(s.peer.isAlive()&&!s.peer.hasDisconnected()&&server.getPlayerList().getPlayerCount()==2,"Peer must remain alive and connected through both deaths");
                if(s.stage.equals("COLLECT")&&(server.overworld().getGameTime()-s.last)%200==0)LegacyOfTheForce.LOGGER.info("NATIVE_DEATH_COLLECT keep={} remainingEntities={} position={}",s.keep,server.overworld().getEntitiesOfClass(ItemEntity.class,s.actor.getBoundingBox().inflate(20)).size(),s.actor.position());
                if(s.stage.equals("COLLECT")&&server.overworld().getGameTime()-s.last>40&&!RareDeaths.pending(s.actor)&&s.actor.inventoryMenu.getCarried().isEmpty()){
                    var initial=s.before.getCompound(0);var actual=NativeOwnedItems.capture(s.actor);
                    if(!SaberStorageImages.stock(initial,List.of()).equals(SaberStorageImages.stock(actual,List.of())))return;
                    require(RareEnderStorage.items(s.actor).equals(initial.getList("EnderItems",Tag.TAG_COMPOUND)),"Ender contents survive both native deaths");new VerifiedPlayerSaveBarrier().persist(s.actor);frame(s,"collected");send(s.actor,"STOP");
                    if(!s.keep){s.keep=true;server.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(true,server);s.stage="SELECT";send(s.actor,"SELECT");}
                    else{
                        require(server.overworld().getEntitiesOfClass(ItemEntity.class,s.actor.getBoundingBox().inflate(20)).isEmpty(),"No uncollected item batch may remain");
                        var after=new ListTag();after.add(new VerifiedPlayerSaveBarrier().persist(s.actor));after.add(new VerifiedPlayerSaveBarrier().persist(s.peer));server.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(s.originalKeep,server);server.saveEverything(true,true,true);
                        var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putLong("pid",ProcessHandle.current().pid());proof.put("before",s.before);proof.put("after",after);proof.put("frames",s.frames);proof.put("checkpoints",s.checkpoints);AtomicNbtFile.write(s.root.resolve("validation/adventure-raredeath-server.nbt"),proof,4194304);s.stage="PASS";send(s.actor,"PASS");send(s.peer,"PASS");LegacyOfTheForce.LOGGER.info("ADVENTURE_RAREDEATH_SERVER_PASS");
                    }
                }
            }
        }catch(Exception failure){s.stage="FAILED";LegacyOfTheForce.LOGGER.error("ADVENTURE_RAREDEATH_SERVER_FAILED",failure);if(s.actor!=null)send(s.actor,"FAILED");if(s.peer!=null)send(s.peer,"FAILED");}
    }
}
