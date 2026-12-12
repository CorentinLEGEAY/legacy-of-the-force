package com.legacyoftheforce.client;

import com.google.gson.*;
import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.planets.PlanetId;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Fixed worldgen floor waypoints, native walking/jumping only; no client position writes. */
@EventBusSubscriber(modid="legacyoftheforce",value=Dist.CLIENT)
public final class GlobalOutpostWalkClientDriver {
    private static final long STARTED=System.nanoTime();
    private static final String ROUTE="LOTF_OUTPOST_ROUTE ",DONE="LOTF_OUTPOST_DONE ";
    private static final List<BlockPos> path=new ArrayList<>();private static final JsonArray results=new JsonArray();
    private static int planet,cursor,stage,joined;private static long ticks,started,lastProgress,frames,stopAt;
    private static boolean failed,summaryWritten,askedStop;private static Vec3 previous;private static String screenshot;
    private static boolean enabled(){return Boolean.getBoolean("lotf.validation.globalWalk");}
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    private static void stopInput(Minecraft mc){mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keyJump.setDown(false);}
    private static void write(Minecraft mc,String name,JsonObject value)throws Exception{
        var folder=mc.gameDirectory.toPath().resolve("validation/global-walk");Files.createDirectories(folder);Files.writeString(folder.resolve(name),new GsonBuilder().setPrettyPrinting().create().toJson(value),StandardOpenOption.CREATE_NEW);
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){if(enabled()&&stage==2)frames++;}
    @SubscribeEvent public static void feedback(ClientChatReceivedEvent.System event){
        if(!enabled()||failed)return;var mc=Minecraft.getInstance();var text=event.getMessage().getString();
        try{
            if(text.equals("LOTF_OUTPOST_ABORT"))throw new IllegalStateException("Native server walking validator failed; retain its trace");
            if(text.startsWith(ROUTE)){
                event.setCanceled(true);var fields=text.substring(ROUTE.length()).split(" ",2);
                require(stage==1&&fields.length==2&&fields[0].equals(PlanetId.values()[planet].key()),"Unexpected native floor route");
                path.clear();for(var triple:fields[1].split(";")){var xyz=triple.split(",");require(xyz.length==3,"Malformed native waypoint");path.add(new BlockPos(Integer.parseInt(xyz[0]),Integer.parseInt(xyz[1]),Integer.parseInt(xyz[2])));}
                require(path.size()>=2&&path.size()<=32,"Bounded native path required");cursor=0;stage=2;started=ticks;lastProgress=ticks;previous=mc.player.position();frames=0;
            }else if(text.startsWith(DONE)){
                event.setCanceled(true);require(stage==2&&text.substring(DONE.length()).equals(PlanetId.values()[planet].key()),"Unexpected native walk completion");
                stopInput(mc);stage=3;started=ticks;
            }
        }catch(Exception failure){fail(mc,failure);}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!enabled())return;var mc=Minecraft.getInstance();ticks++;
        if(failed){stopInput(mc);if(mc.getConnection()==null)mc.stop();return;}
        try{
            require(System.nanoTime()-STARTED<900_000_000_000L,"Native six-site walk exceeded fifteen minutes");
            require(mc.gameDirectory.toPath().toAbsolutePath().normalize().getFileName().toString().startsWith("run-global-client-rg"),"Isolated native walking profile required");
            if(mc.player==null||mc.level==null||mc.getConnection()==null){if(summaryWritten)mc.stop();return;}
            require(mc.getCurrentServer()!=null&&mc.getCurrentServer().ip.equals("127.0.0.1:25589"),"Exclusive native loopback walking server required");
            if(planet==PlanetId.values().length){
                stopInput(mc);
                if(!summaryWritten){var proof=new JsonObject();proof.addProperty("schemaVersion",1);proof.addProperty("passed",true);proof.addProperty("pid",ProcessHandle.current().pid());proof.addProperty("owner",mc.player.getUUID().toString());proof.addProperty("artifactSha256",System.getProperty("lotf.validation.designJar",""));proof.addProperty("source",System.getProperty("lotf.validation.designSource",""));proof.add("results",results);write(mc,"review.json",proof);summaryWritten=true;stopAt=mc.level.getGameTime()+400;}
                if(!Boolean.getBoolean("lotf.validation.globalStopServer")){mc.stop();return;}
                if(!askedStop&&mc.level.getGameTime()>=stopAt){askedStop=true;mc.getConnection().sendCommand("stop");}return;
            }
            require(mc.player.isAlive(),"Native walker died");
            if(mc.screen!=null||mc.getOverlay()!=null){stopInput(mc);return;}
            if(stage==0){if(++joined<40)return;mc.getConnection().sendCommand("lotf_global_walk "+PlanetId.values()[planet].key());stage=1;started=ticks;return;}
            require(ticks-started<2400,"Native walking stage timed out: "+stage);
            if(stage==1)return;
            require(mc.level.dimension().equals(PlanetId.values()[planet].dimension())&&!mc.player.isCreative()&&!mc.player.isSpectator()&&!mc.player.getAbilities().flying&&!mc.player.isPassenger(),"Actual survival walking projection required");
            if(stage==2){
                if(mc.player.position().distanceToSqr(previous)>.09){previous=mc.player.position();lastProgress=ticks;}
                require(ticks-lastProgress<200,"Native walker stuck at "+mc.player.position()+" next="+(cursor<path.size()?path.get(cursor):"server acknowledgment"));
                while(cursor<path.size()){
                    var target=Vec3.atBottomCenterOf(path.get(cursor));var delta=mc.player.position().subtract(target);
                    if(delta.x*delta.x+delta.z*delta.z<.25*.25&&Math.abs(delta.y)<.6)cursor++;else break;
                }
                if(cursor==path.size()){stopInput(mc);return;}
                var target=Vec3.atBottomCenterOf(path.get(cursor));NativeWalkingDriver.face(mc,target.add(0,mc.player.getEyeHeight(),0));
                mc.options.keyUp.setDown(true);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);
                mc.options.keyJump.setDown(mc.player.onGround()&&(target.y-mc.player.getY()>.25||mc.player.horizontalCollision));return;
            }
            if(stage==3){
                stopInput(mc);var inside=path.getFirst();var look=new Vec3(inside.getX()+.5,mc.player.getEyeY(),inside.getZ()+.5);NativeWalkingDriver.face(mc,look);
                if(ticks-started<25)return;
                require(frames>30&&mc.getMainRenderTarget().width==1280&&mc.getMainRenderTarget().height==720,"Native visible walking frames1280x720 required");
                screenshot="outpost-walk-"+PlanetId.values()[planet].key()+".png";
                net.minecraft.client.Screenshot.grab(mc.gameDirectory,screenshot,mc.getMainRenderTarget(),ignored->{});stage=4;started=ticks;return;
            }
            if(stage==4){
                if(!Files.exists(mc.gameDirectory.toPath().resolve("screenshots").resolve(screenshot)))return;
                var proof=new JsonObject();proof.addProperty("planet",PlanetId.values()[planet].key());proof.addProperty("pid",ProcessHandle.current().pid());proof.addProperty("dimension",mc.level.dimension().location().toString());proof.addProperty("nativeFrames",frames);proof.addProperty("checkpoints",path.size());proof.addProperty("screenshot",screenshot);proof.addProperty("passed",true);proof.addProperty("display",System.getProperty("lotf.dev.display",""));
                proof.addProperty("scope","Native survival walking/jumping through saved worldgen, initial placement fixture; not paid travel");write(mc,PlanetId.values()[planet].key()+".json",proof);results.add(proof);planet++;stage=0;joined=0;path.clear();
            }
        }catch(Exception failure){fail(mc,failure);}
    }
    private static void fail(Minecraft mc,Exception failure){
        if(failed)return;failed=true;stopInput(mc);LegacyOfTheForce.LOGGER.error("OUTPOST_WALK_CLIENT_FAILED",failure);
        try{var proof=new JsonObject();proof.addProperty("passed",false);proof.addProperty("error",failure.toString());proof.addProperty("planetIndex",planet);proof.addProperty("waypoint",cursor);proof.addProperty("stage",stage);write(mc,"failed.json",proof);}catch(Exception extra){failure.addSuppressed(extra);}
        if(mc.getConnection()!=null&&mc.getCurrentServer()!=null&&mc.getCurrentServer().ip.equals("127.0.0.1:25589"))mc.getConnection().sendCommand("stop");else mc.stop();
    }
    private GlobalOutpostWalkClientDriver(){}
}
