package com.legacyoftheforce.content;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.api.PlayerInventoryHooks;
import com.legacyoftheforce.core.operation.*;
import com.mojang.brigadier.arguments.LongArgumentType;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.*;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Observes two native clients without granting preview items or creating preview entities on the server. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class FinalAssetGalleryValidation {
    private static final Map<MinecraftServer,Session> SESSIONS=new IdentityHashMap<>();
    private static final class Session {
        final MinecraftServer server;final Path root;final long started;final List<ServerPlayer> actors=new ArrayList<>();
        final CompoundTag proof=new CompoundTag();final ListTag before=new ListTag();final Set<UUID> pending=new HashSet<>();
        long warmUntil;boolean finished,issued;
        Session(MinecraftServer server,Path root){this.server=server;this.root=root;started=server.overworld().getGameTime();}
    }
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    private static CompoundTag stable(CompoundTag raw){
        var image=NativeOwnedItems.read(raw);image.putFloat("Health",raw.getFloat("Health"));var attachments=raw.getCompound("neoforge:attachments");
        for(var field:List.of("player_progress","learned_powers","power_mastery","speeder_blueprint_library")){
            String key="legacyoftheforce:"+field;if(attachments.contains(key))image.put(key,attachments.get(key).copy());
        }return image;
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){
        if(!Boolean.getBoolean("lotf.validation.finalAssets"))return;
        event.getDispatcher().register(Commands.literal("lotf_final_ack").then(Commands.argument("sequence",LongArgumentType.longArg(1,2)).executes(ctx->{
            var actor=ctx.getSource().getPlayerOrException();var s=SESSIONS.get(actor.server);long id=LongArgumentType.getLong(ctx,"sequence");
            if(s==null||s.actors.size()!=2||s.actors.get((int)id-1)!=actor)return 0;return s.pending.remove(actor.getUUID())?1:0;
        })));
    }
    @SubscribeEvent public static void start(ServerStartedEvent event){
        if(!Boolean.getBoolean("lotf.validation.finalAssets"))return;var server=event.getServer();
        var root=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        require(!Boolean.getBoolean("lotf.validation.finalCampaign")&&!Boolean.getBoolean("lotf.validation.finalRecovery")&&!Boolean.getBoolean("lotf.validation.finalVoyages")
                &&server.isDedicatedServer()&&server.getPort()==25589&&root.getParent().getFileName().toString().startsWith("run-final-"),"Exclusive isolated native asset campaign required");
        require(!Files.exists(root.resolve("validation/final-assets-server.nbt")),"Preserve existing native asset proof");
        server.overworld().getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
        SESSIONS.put(server,new Session(server,root));
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){SESSIONS.remove(event.getServer());}
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        var s=SESSIONS.get(event.getServer());if(s==null||s.finished)return;
        try{
            long now=s.server.overworld().getGameTime();require(now-s.started<12000,"Native asset review deadline exceeded");
            if(s.actors.isEmpty()){
                for(var name:List.of("FinalOne","FinalTwo"))if(!PlayerInventoryHooks.ready(s.server.getPlayerList().getPlayerByName(name)))return;
                for(var name:List.of("FinalOne","FinalTwo"))s.actors.add(s.server.getPlayerList().getPlayerByName(name));s.warmUntil=now+80;return;
            }
            for(var actor:s.actors)require(PlayerInventoryHooks.ready(actor),"Original native clients must remain alive and connected");
            if(now<s.warmUntil)return;
            if(!s.issued){
                require(s.server.getPlayerList().getPlayerCount()==2,"Exactly two native clients required");var sockets=new ListTag();
                for(int role=0;role<2;role++){
                    var actor=s.actors.get(role);var connection=actor.connection.getConnection();
                    require(!connection.isMemoryConnection()&&connection.getRemoteAddress() instanceof InetSocketAddress a&&a.getAddress().isLoopbackAddress()
                            &&!s.server.getPlayerList().isOp(actor.getGameProfile())&&actor.gameMode.getGameModeForPlayer()==GameType.SURVIVAL&&actor.getInventory().isEmpty(),"Fresh non-OP survival actors required");
                    var row=new CompoundTag();row.putUUID("owner",actor.getUUID());row.putString("remote",connection.getRemoteAddress().toString());row.putBoolean("operator",false);row.putBoolean("memory",false);sockets.add(row);
                    s.before.add(new VerifiedPlayerSaveBarrier().persist(actor));s.pending.add(actor.getUUID());actor.sendSystemMessage(Component.literal("LOTF_FINAL_ACTION "+(role+1)+" asset_gallery"));
                }
                require(!sockets.getCompound(0).getString("remote").equals(sockets.getCompound(1).getString("remote")),"Distinct native sockets required");
                s.proof.put("sockets",sockets);s.proof.put("before",s.before);s.issued=true;return;
            }
            if(!s.pending.isEmpty())return;var after=new ListTag();
            for(int role=0;role<2;role++){
                var actor=s.actors.get(role);var raw=new VerifiedPlayerSaveBarrier().persist(actor);
                require(stable(s.before.getCompound(role)).equals(stable(raw))&&stable(raw).equals(stable(actor.saveWithoutId(new CompoundTag()))),"Preview must not change owned items, RPG, archive or health");after.add(raw);
            }
            s.proof.put("after",after);write(s,true);s.finished=true;LegacyOfTheForce.LOGGER.info("FINAL_ASSETS_SERVER_PASS");
            for(int role=0;role<2;role++){var actor=s.actors.get(role);actor.sendSystemMessage(Component.literal("LOTF_FINAL_PASS"));actor.sendSystemMessage(Component.literal("LOTF_FINAL_ACTION "+(role+3)+" finish"));}
        }catch(Exception failure){s.finished=true;s.proof.putString("error",failure.toString());try{write(s,false);}catch(Exception secondary){failure.addSuppressed(secondary);}LegacyOfTheForce.LOGGER.error("FINAL_ASSETS_SERVER_FAILED",failure);}
    }
    private static void write(Session s,boolean passed)throws Exception{
        s.proof.putInt("schemaVersion",1);s.proof.putLong("pid",ProcessHandle.current().pid());s.proof.putString("source",System.getProperty("lotf.validation.source",""));
        s.proof.putString("scope","native_client_preview_fixtures_no_gameplay_items_or_boss_fights");s.proof.putBoolean("passed",passed);
        AtomicNbtFile.write(s.root.resolve("validation/final-assets-server.nbt"),s.proof,2*1024*1024);
    }
}
