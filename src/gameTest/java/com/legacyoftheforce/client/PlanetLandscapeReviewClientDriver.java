package com.legacyoftheforce.client;

import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Native framebuffer photographs. No generated screenshot pixels or OS input automation. */
@EventBusSubscriber(modid="legacyoftheforce",value=Dist.CLIENT)
public final class PlanetLandscapeReviewClientDriver {
    private static String pending;private static int ticks,minFps,maxFps;private static long frames;
    private static CompletableFuture<Void> capture;private static final Set<String> completed=new HashSet<>();
    private static boolean enabled(){return Boolean.getBoolean("lotf.validation.planetArt");}
    private static boolean queuedSolo;
    @SubscribeEvent public static void message(ClientChatReceivedEvent.System event){
        if(!enabled())return;String text=event.getMessage().getString();
        if(text.matches("LOTF_PLANET_ART_(ilum|tatooine|endor|mustafar|dagobah|jedha)_[01]")){
            if(pending!=null)throw new IllegalStateException("Previous landscape photograph still pending");
            pending=text.substring("LOTF_PLANET_ART_".length());ticks=0;frames=0;minFps=Integer.MAX_VALUE;maxFps=0;
        }
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){if(enabled()&&pending!=null&&ticks>80)frames++;}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!enabled())return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null||mc.getOverlay()!=null)return;
        if(pending==null){
            if(Boolean.getBoolean("lotf.validation.planetArtSolo")&&!queuedSolo&&completed.size()<6&&mc.getSingleplayerServer()!=null){
                queuedSolo=true;String key=com.legacyoftheforce.planets.PlanetId.values()[completed.size()].key();
                var server=mc.getSingleplayerServer();server.execute(()->server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),"lotf_planet_art "+key+" 1"));
            }
            return;
        }
        if(capture!=null){
            if(!capture.isDone())return;capture.join();capture=null;
            var proof=new JsonObject();proof.addProperty("scope","Native landscape/camera fixture; aesthetic review separate");
            proof.addProperty("pid",ProcessHandle.current().pid());proof.addProperty("source",System.getProperty("lotf.validation.designSource","missing"));
            proof.addProperty("artifactSha256",System.getProperty("lotf.validation.designJar","missing"));
            proof.addProperty("case",pending);proof.addProperty("dimension",mc.level.dimension().location().toString());
            proof.addProperty("display",System.getProperty("lotf.dev.display","missing"));proof.addProperty("nativeFrames",frames);
            proof.addProperty("minimumDisplayedFps",minFps);proof.addProperty("maximumDisplayedFps",maxFps);
            proof.addProperty("x",mc.player.getX());proof.addProperty("y",mc.player.getY());proof.addProperty("z",mc.player.getZ());
            proof.addProperty("biome",mc.level.getBiome(mc.player.blockPosition()).unwrapKey().orElseThrow().location().toString());
            try {var root=mc.gameDirectory.toPath().resolve("validation/planet-art");Files.createDirectories(root);
                Files.writeString(root.resolve(pending+".json"),new GsonBuilder().setPrettyPrinting().create().toJson(proof),StandardOpenOption.CREATE_NEW);
            }catch(java.io.IOException error){throw new IllegalStateException(error);}
            completed.add(pending);pending=null;queuedSolo=false;if(completed.size()==Integer.getInteger("lotf.validation.planetArtCases",12))mc.stop();return;
        }
        mc.options.hideGui=true;ClientConfig.PROFILE.set(ClientConfig.Profile.CINEMATIC);ClientConfig.PLANET_ATMOSPHERE.set(true);
        if(++ticks>80){minFps=Math.min(minFps,mc.getFps());maxFps=Math.max(maxFps,mc.getFps());}
        if(ticks<200||frames<240)return;
        String expected="legacyoftheforce:"+pending.substring(0,pending.lastIndexOf('_'));
        if(!mc.level.dimension().location().toString().equals(expected)){
            mc.stop();throw new IllegalStateException("Photograph refused: client remains outside expected planet "+expected);
        }
        if(!PrecisionMaterialRenderTypes.programsReady())throw new IllegalStateException("Native material programs not loaded");
        String file="planet_"+pending+".png";var path=mc.gameDirectory.toPath().resolve("screenshots").resolve(file);
        if(Files.exists(path))throw new IllegalStateException("Preserve previous landscape photograph");
        capture=new CompletableFuture<>();Screenshot.grab(mc.gameDirectory,file,mc.getMainRenderTarget(),result->{
            if(Files.isRegularFile(path))capture.complete(null);else capture.completeExceptionally(new IllegalStateException("Native photograph missing"));});
    }
    private PlanetLandscapeReviewClientDriver(){}
}
