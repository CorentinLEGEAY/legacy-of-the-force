package com.legacyoftheforce.client;

import com.google.gson.*;
import com.legacyoftheforce.speeder.SpeederEntity;
import java.nio.file.*;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Captures the real tracked vehicle after console camera fixtures; never creates or edits a vehicle. */
@EventBusSubscriber(modid="legacyoftheforce",value=Dist.CLIENT)
public final class PrecisionVehiclePhotoClientDriver {
    private static String pending;
    private static int wait;
    private static CompletableFuture<Void> capture;
    private static boolean ready,finished;
    private static final JsonArray frames=new JsonArray();
    private static boolean enabled(){return Boolean.getBoolean("lotf.validation.vehicleDesign");}
    @SubscribeEvent public static void message(ClientChatReceivedEvent.System event){
        if(!enabled())return;
        String text=event.getMessage().getString();
        if(text.matches("LOTF_VEHICLE_PHOTO_(front|right|rear|left)")){
            if(pending!=null)throw new IllegalStateException("Previous native vehicle photo still pending");
            pending=text.substring("LOTF_VEHICLE_PHOTO_".length());wait=0;
        }
    }
    private static void write(Minecraft mc,String file,JsonObject value){
        try {var path=mc.gameDirectory.toPath().resolve("validation").resolve(file);
            Files.createDirectories(path.getParent());Files.writeString(path,new GsonBuilder().setPrettyPrinting().create().toJson(value),StandardOpenOption.CREATE_NEW);
        }catch(java.io.IOException error){throw new IllegalStateException("Cannot write vehicle photo proof",error);}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!enabled()||finished)return;
        var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null||mc.getOverlay()!=null)return;
        SpeederEntity vehicle=null;
        for(var entity:mc.level.entitiesForRendering())if(entity instanceof SpeederEntity candidate){vehicle=candidate;break;}
        if(vehicle==null)return;
        if(!ready){
            if(!PrecisionMaterialRenderTypes.programsReady())return;
            ready=true;var proof=new JsonObject();proof.addProperty("pid",ProcessHandle.current().pid());proof.addProperty("vehicle",vehicle.getUUID().toString());
            proof.addProperty("modules",vehicle.visualPlan().orElseThrow().modules().size());proof.addProperty("programsReady",true);
            write(mc,"vehicle-review-ready.json",proof);
        }
        if(capture!=null){
            if(!capture.isDone())return;capture.join();capture=null;
            var row=new JsonObject();row.addProperty("view",pending);row.addProperty("vehicle",vehicle.getUUID().toString());
            row.addProperty("distanceSquared",mc.player.distanceToSqr(vehicle));row.addProperty("fps",mc.getFps());
            row.addProperty("profile",ClientConfig.PROFILE.get().name());frames.add(row);pending=null;
            if(frames.size()==4){
                var proof=new JsonObject();proof.addProperty("passed",true);proof.addProperty("visualQualityApproved",false);
                proof.addProperty("scope","Four native world views; spectator/teleport console camera fixtures; no new paid assembly");
                proof.addProperty("pid",ProcessHandle.current().pid());proof.addProperty("source",System.getProperty("lotf.validation.designSource","missing"));
                proof.addProperty("artifactSha256",System.getProperty("lotf.validation.designJar","missing"));proof.add("frames",frames);
                write(mc,"vehicle-review.json",proof);finished=true;mc.stop();
            }
            return;
        }
        if(pending==null||++wait<40)return;
        mc.options.hideGui=true;ClientConfig.PROFILE.set(ClientConfig.Profile.CINEMATIC);
        if(wait<60)return;
        String file="precision_vehicle_"+pending+".png";
        var target=mc.gameDirectory.toPath().resolve("screenshots").resolve(file);
        if(Files.exists(target))throw new IllegalStateException("Preserve previous native vehicle photograph");
        capture=new CompletableFuture<>();
        Screenshot.grab(mc.gameDirectory,file,mc.getMainRenderTarget(),message->{
            if(Files.isRegularFile(target))capture.complete(null);
            else capture.completeExceptionally(new IllegalStateException("Native vehicle screenshot missing"));
        });
    }
    private PrecisionVehiclePhotoClientDriver(){}
}
