package com.legacyoftheforce.lightsaber;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.content.AdventureRoute;
import com.legacyoftheforce.core.api.RareEnderCheckpoint;
import com.legacyoftheforce.core.operation.*;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.nio.file.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Observes native mono-file Ender transactions. Only empty fixture blocks are supplied. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class SaberEnderNetworkValidation {
    private static final boolean RECOVER=Boolean.getBoolean("lotf.validation.saberEnderRecover");
    private static final Map<MinecraftServer,Session> SESSIONS=new IdentityHashMap<>();
    private static final class Session {
        final Path root;final long start;final ListTag before=new ListTag(),frames=new ListTag(),checkpoints=new ListTag();
        final Map<UUID,String> phases=new HashMap<>();final Map<UUID,UUID> targets=new HashMap<>();
        List<ServerPlayer> actors=List.of();String stage="WAIT";
        Session(MinecraftServer server,Path root){this.root=root;start=server.overworld().getGameTime();}
    }
    static String artifact(){return RECOVER?"saberenderrecover":"saberender";}
    static BlockPos storage(int role){return AdventureRoute.camp(role).east().south();}
    private static void require(boolean value,String why){if(!value)throw new IllegalStateException(why);}
    private static UUID identity(ItemStack stack){var data=stack.get(SaberContent.ASSEMBLY.get());return data==null?null:data.tag().getUUID("saberId");}
    private static void send(ServerPlayer actor,String message){actor.sendSystemMessage(Component.literal("LOTF_SABER_ENDER_"+message));}
    @SubscribeEvent public static void start(ServerStartedEvent event)throws Exception{
        if(!Boolean.getBoolean("lotf.validation.adventureSaberEnder"))return;var server=event.getServer();var root=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        require(root.getParent().getFileName().toString().startsWith("run-adventure-")&&Files.exists(root.resolve("validation/adventure-saberworkshop-server.nbt")),"Stopped paid workshop world required");
        require(Files.exists(root.resolve("validation/adventure-saberender-server.nbt"))==RECOVER,"Fresh Ender scenario or its stopped completed copy required");
        if(!RECOVER){for(int role=0;role<2;role++){var pos=storage(role);require(server.overworld().isEmptyBlock(pos)&&server.overworld().isEmptyBlock(pos.above()),"Empty Ender fixture position required");require(server.overworld().setBlock(pos,Blocks.ENDER_CHEST.defaultBlockState(),3),"Place empty Ender block");}new VerifiedChunkSaveBarrier().persist(server.overworld(),Set.of(storage(0),storage(1)));}
        SESSIONS.put(server,new Session(server,root));
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){SESSIONS.remove(event.getServer());}
    @SubscribeEvent public static void checkpoint(RareEnderCheckpoint event){
        for(var entry:SESSIONS.entrySet()){
            var s=entry.getValue();var actor=entry.getKey().getPlayerList().getPlayer(event.actor);if(actor==null||!s.actors.contains(actor))continue;
            require(s.stage.equals("RUN"),"Ender click outside native run");
            try{var tag=new CompoundTag();tag.putUUID("owner",event.actor);tag.putUUID("operation",event.operation);tag.putString("stage",event.stage.name());tag.put("disk",NativeOwnedItems.read(new VerifiedPlayerSaveBarrier().read(actor)));tag.put("live",NativeOwnedItems.capture(actor));s.checkpoints.add(tag);}catch(java.io.IOException failure){throw new java.io.UncheckedIOException(failure);}
        }
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){
        if(!Boolean.getBoolean("lotf.validation.adventureSaberEnder"))return;
        event.getDispatcher().register(Commands.literal("lotf_saber_ender_test").then(Commands.argument("phase",StringArgumentType.word()).executes(ctx->{
            var actor=ctx.getSource().getPlayerOrException();var s=SESSIONS.get(actor.server);
            try{require(s!=null&&s.stage.equals("RUN")&&s.actors.contains(actor),"Known Ender socket required");acknowledge(s,actor,StringArgumentType.getString(ctx,"phase"));}
            catch(Exception failure){if(s!=null)s.stage="FAILED";LegacyOfTheForce.LOGGER.error("ADVENTURE_{}_SERVER_FAILED",artifact().toUpperCase(Locale.ROOT),failure);send(actor,"FAILED");}return 1;
        })));
    }
    private static void frame(Session s,ServerPlayer actor,String phase)throws java.io.IOException{
        var saved=new VerifiedPlayerSaveBarrier().read(actor);var live=actor.saveWithoutId(new CompoundTag());
        require(NativeOwnedItems.read(saved).equals(NativeOwnedItems.read(live)),"Production click/close must already own the exact native file aggregate");
        var tag=new CompoundTag();tag.putUUID("owner",actor.getUUID());tag.putString("phase",phase);tag.put("disk",NativeOwnedItems.read(saved));tag.put("live",NativeOwnedItems.read(live));s.frames.add(tag);
    }
    private static void acknowledge(Session s,ServerPlayer actor,String phase)throws java.io.IOException{
        require(phase.equals(s.phases.get(actor.getUUID())),"Expected native Ender phase "+s.phases.get(actor.getUUID())+", got "+phase);
        UUID target=s.targets.get(actor.getUUID());
        if(phase.equals("closed")){require(actor.containerMenu==actor.inventoryMenu&&actor.getInventory().countItem(SaberContent.SABER.get())==1,"Closed native menu retains the other paid saber");frame(s,actor,phase);s.phases.put(actor.getUUID(),"done");return;}
        require(actor.containerMenu instanceof ChestMenu&&RareEnderStorage.accessible(actor,actor.containerMenu),"Exact native active Ender menu required");
        var menu=(ChestMenu)actor.containerMenu;
        if(phase.equals("opened")){
            require(menu.getCarried().isEmpty()&&(RECOVER?target.equals(identity(menu.getSlot(0).getItem())):menu.getContainer().isEmpty()),"Own persisted target or empty Ender required");frame(s,actor,phase);
            s.phases.put(actor.getUUID(),RECOVER?"withdrawn":"selected");send(actor,RECOVER?"WITHDRAW":"SELECT");return;
        }
        if(phase.equals("selected")||phase.equals("withdrawn")){
            require(menu.getContainer().isEmpty()&&target.equals(identity(menu.getCarried()))&&actor.getInventory().countItem(SaberContent.SABER.get())==1,"One original on native cursor, no Ender duplicate");frame(s,actor,phase);
            s.phases.put(actor.getUUID(),phase.equals("selected")?"deposited":"stored");send(actor,phase.equals("selected")?"DEPOSIT":"STORE");return;
        }
        require(Set.of("deposited","stored").contains(phase)&&menu.getCarried().isEmpty()&&target.equals(identity(menu.getSlot(0).getItem()))&&actor.getInventory().countItem(SaberContent.SABER.get())==1,"One native stored target only");frame(s,actor,phase);
        s.phases.put(actor.getUUID(),phase.equals("deposited")?"withdrawn":"closed");send(actor,phase.equals("deposited")?"WITHDRAW":"CLOSE");
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        var server=event.getServer();var s=SESSIONS.get(server);if(s==null||Set.of("PASS","FAILED").contains(s.stage))return;
        try{
            require(server.overworld().getGameTime()-s.start<6000,"Native Ender deadline");
            if(s.stage.equals("WAIT")){
                var one=server.getPlayerList().getPlayerByName(AdventureRoute.NAMES.get(0));var two=server.getPlayerList().getPlayerByName(AdventureRoute.NAMES.get(1));if(one==null||two==null)return;
                require(server.getPlayerList().getPlayerCount()==2,"Two sockets required");s.actors=List.of(one,two);
                var previous=RECOVER?AtomicNbtFile.read(s.root.resolve("validation/adventure-saberender-server.nbt"),4194304):new CompoundTag();
                for(int role=0;role<2;role++){
                    var actor=s.actors.get(role);require(!actor.hasPermissions(2)&&!actor.connection.getConnection().isMemoryConnection()&&actor.getInventory().countItem(SaberContent.SABER.get())==(RECOVER?1:2)&&actor.canInteractWithBlock(storage(role),0),"Unchanged paid non-OP inventory and native reach required");
                    UUID target=RECOVER?previous.getList("targets",Tag.TAG_COMPOUND).getCompound(role).getUUID("saber"):actor.getInventory().items.stream().map(SaberEnderNetworkValidation::identity).filter(Objects::nonNull).findFirst().orElseThrow();
                    s.targets.put(actor.getUUID(),target);s.before.add(new VerifiedPlayerSaveBarrier().persist(actor));s.phases.put(actor.getUUID(),"opened");var pos=storage(role);send(actor,"OPEN "+pos.getX()+" "+pos.getY()+" "+pos.getZ()+" "+target);
                }s.stage="RUN";
            }else if(s.phases.values().stream().allMatch("done"::equals)){
                var after=new ListTag();var targets=new ListTag();for(var actor:s.actors){after.add(new VerifiedPlayerSaveBarrier().persist(actor));var tag=new CompoundTag();tag.putUUID("owner",actor.getUUID());tag.putUUID("saber",s.targets.get(actor.getUUID()));targets.add(tag);}
                server.saveEverything(true,true,true);var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putLong("pid",ProcessHandle.current().pid());proof.putBoolean("recovery",RECOVER);proof.put("before",s.before);proof.put("after",after);proof.put("targets",targets);proof.put("frames",s.frames);proof.put("checkpoints",s.checkpoints);
                AtomicNbtFile.write(s.root.resolve("validation/adventure-"+artifact()+"-server.nbt"),proof,4194304);s.stage="PASS";for(var actor:s.actors)send(actor,"PASS");LegacyOfTheForce.LOGGER.info("ADVENTURE_{}_SERVER_PASS",artifact().toUpperCase(Locale.ROOT));
            }
        }catch(Exception failure){s.stage="FAILED";LegacyOfTheForce.LOGGER.error("ADVENTURE_{}_SERVER_FAILED",artifact().toUpperCase(Locale.ROOT),failure);for(var actor:s.actors)send(actor,"FAILED");}
    }
}
