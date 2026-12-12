package com.legacyoftheforce.client;

import com.google.gson.*;
import java.nio.file.*;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.*;
import net.minecraft.core.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Genuine Minecraft screenshots; the demonstration client stays open afterwards. */
@EventBusSubscriber(modid="legacyoftheforce",value=Dist.CLIENT)
public final class WebShowcaseCapture {
    private static String pending;private static BlockPos at;private static int ticks;private static CompletableFuture<Void> capture;
    @SubscribeEvent public static void message(ClientChatReceivedEvent.System event){
        if(!Boolean.getBoolean("lotf.validation.webShowcase"))return;
        String text=event.getMessage().getString();
        if(text.matches("LOTF_PLANET_ART_(ilum|tatooine|endor|mustafar|dagobah|jedha)_[01]")){
            event.setCanceled(true);
            if(pending!=null)throw new IllegalStateException("Photo still pending");
            pending="planet_"+text.substring(16,text.lastIndexOf('_'));at=BlockPos.ZERO;ticks=0;return;
        }
        if(!text.startsWith("LOTF_WEB_CAPTURE_"))return;
        event.setCanceled(true);
        if(pending!=null)throw new IllegalStateException("Photo still pending");var parts=text.substring(17).split(" ");
        pending=parts[0];at=new BlockPos(Integer.parseInt(parts[1]),Integer.parseInt(parts[2]),Integer.parseInt(parts[3]));ticks=0;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(pending==null)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null||mc.getOverlay()!=null)return;
        if(capture!=null){if(!capture.isDone())return;capture.join();capture=null;
            var proof=new JsonObject();proof.addProperty("scene",pending);proof.addProperty("scope","Staged native demonstration; not paid crafting or a new progression validation");
            proof.addProperty("pid",ProcessHandle.current().pid());proof.addProperty("dimension",mc.level.dimension().location().toString());proof.addProperty("fps",mc.getFps());
            proof.addProperty("screen",mc.screen==null?"world":mc.screen.getClass().getSimpleName());
            try{var root=mc.gameDirectory.toPath().resolve("validation/web-showcase");Files.createDirectories(root);Files.writeString(root.resolve(pending+".json"),new GsonBuilder().setPrettyPrinting().create().toJson(proof),StandardOpenOption.CREATE_NEW);}catch(java.io.IOException error){throw new IllegalStateException(error);}
            pending=null;return;
        }
        if(++ticks==1){mc.options.hideGui=!(pending.equals("boss")||pending.equals("sabers")||pending.equals("force"));mc.options.setCameraType(CameraType.FIRST_PERSON);ClientConfig.PROFILE.set(ClientConfig.Profile.CINEMATIC);
            if(pending.equals("sabers")||pending.equals("force")){mc.player.getInventory().selected=0;mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(0));}}
        if(ticks==20&&pending.equals("force"))mc.getConnection().sendCommand("lotf force group");
        if(ticks==30){
            if(pending.equals("workshop"))mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(at),Direction.UP,at,false));
            if(pending.equals("progression"))mc.getConnection().sendCommand("lotf profile menu");
        }
        if(ticks<100)return;
        String name="showcase_"+pending+".png";var path=mc.gameDirectory.toPath().resolve("screenshots").resolve(name);
        if(Files.exists(path))throw new IllegalStateException("Preserve previous photograph");
        capture=new CompletableFuture<>();Screenshot.grab(mc.gameDirectory,name,mc.getMainRenderTarget(),result->{if(Files.isRegularFile(path))capture.complete(null);else capture.completeExceptionally(new IllegalStateException("Native capture missing"));});
    }
    private WebShowcaseCapture(){}
}
