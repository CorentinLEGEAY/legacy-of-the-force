package com.legacyoftheforce.client;

import com.google.gson.*;
import com.legacyoftheforce.LegacyOfTheForce;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.LightTexture;
import com.legacyoftheforce.lightsaber.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Native rendering/integration fixtures. Not an OS input driver, never included in the mod JAR. */
@EventBusSubscriber(modid="legacyoftheforce",value=Dist.CLIENT)
public final class PrecisionItemReviewClientDriver {
    private enum Stage { WARM, OPEN_WORKSHOP, WORKSHOP, START_JOB, JOB, RELOAD, RELOADED,
        SELECT_DROP, DROP, SET_CAMERA, GROUND, PICKUP_BEGIN, PICKUP, IDLE, DONE }
    private record Job(String name,int page,int view,int turn,int zoom,int light,ClientConfig.Profile profile) {
        Job(String name,int page,int view,int turn,int zoom){this(name,page,view,turn,zoom,LightTexture.FULL_BRIGHT,null);}
    }
    private static Session session;
    private static final class Session {
        Stage stage=Stage.WARM,next;int age,ticks,jobIndex,ownedBefore,selected,fov;
        boolean finished,hideGui;
        float yaw,pitch;
        final List<Job> jobs=new ArrayList<>();
        final JsonArray frames=new JsonArray();final JsonObject proof=new JsonObject();
        PrecisionItemGalleryScreen screen;CompletableFuture<Void> capture,reload;
        Job current;String pendingName;ItemEntity dropped;
        ClientConfig.Profile profile;
        void go(Stage next){stage=next;ticks=0;}
    }
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("legacyoftheforce",path);}
    private static Item slag(){return BuiltInRegistries.ITEM.get(id("mustafar_slag"));}
    private static int owned(Minecraft mc){
        int total=0;
        for(var stack:mc.player.getInventory().items)if(stack.is(slag()))total+=stack.getCount();
        return total;
    }
    private static void select(Minecraft mc,int slot){
        mc.player.getInventory().selected=slot;mc.player.connection.send(new ServerboundSetCarriedItemPacket(slot));
    }
    private static void plan(Session s){
        var index=PrecisionItemGalleryScreen.review(0,0,0,0);
        for(int page=0;page<index.totalPages();page++)s.jobs.add(new Job("grid_"+page,page,0,0,0));
        for(String name:List.of("lightsaber","engine_high_power","pommel_cone","holocron_ward",
                "holocron_twin","stabilizer_gyro","body_cowling","ilum_frost_fragment"))
            s.jobs.add(new Job("detail_"+name,index.sampleIndex(name),1,0,1));
        for(String color:List.of("blue","red","white"))
            s.jobs.add(new Job("detail_kyber_"+color,index.sampleIndex("kyber · "+color),1,1,1));
        s.jobs.add(new Job("engine_rear",index.sampleIndex("engine_high_power"),1,4,1));
        for(int view=2;view<=4;view++)s.jobs.add(new Job("grip_context_"+view,index.sampleIndex("grip_basic"),view,0,1));
        int hilt=index.sampleIndex("lightsaber");
        s.jobs.add(new Job("material_vanilla",hilt,0,0,1,LightTexture.FULL_BRIGHT,ClientConfig.Profile.VANILLA));
        s.jobs.add(new Job("material_cinematic",hilt,0,0,1,LightTexture.FULL_BRIGHT,ClientConfig.Profile.CINEMATIC));
        s.jobs.add(new Job("material_light",hilt,1,0,1,LightTexture.FULL_BRIGHT,ClientConfig.Profile.CINEMATIC));
        s.jobs.add(new Job("material_dark",hilt,1,0,1,0,ClientConfig.Profile.CINEMATIC));
        s.proof.addProperty("plannedGalleryFrames",s.jobs.size());
    }
    private static void capture(Minecraft mc,Session s,String name,Stage next){
        String file="precision_"+name+".png";
        var path=mc.gameDirectory.toPath().resolve("screenshots").resolve(file);
        require(!Files.exists(path),"Preserve previous native screenshot: "+file);
        s.capture=new CompletableFuture<>();s.pendingName=file;s.next=next;
        Screenshot.grab(mc.gameDirectory,file,mc.getMainRenderTarget(),message->{
            if(Files.isRegularFile(path))s.capture.complete(null);
            else s.capture.completeExceptionally(new IllegalStateException("Native screenshot not written: "+file));
        });
    }
    private static void write(Minecraft mc,Session s,boolean passed,Throwable error){
        s.proof.addProperty("passed",passed);s.proof.addProperty("visualQualityApproved",false);
        s.proof.addProperty("scope","Native rendered pixels and declared preview/input fixtures; no natural progression, physical keyboard or subjective quality certification");
        s.proof.addProperty("pid",ProcessHandle.current().pid());s.proof.addProperty("clientTicks",s.age);
        s.proof.addProperty("driverSource",System.getProperty("lotf.validation.designSource","missing"));
        s.proof.addProperty("artifactSha256",System.getProperty("lotf.validation.designJar","missing"));
        s.proof.addProperty("display",System.getProperty("lotf.dev.display","missing"));s.proof.add("frames",s.frames);
        if(error!=null)s.proof.addProperty("failure",error.toString());
        try {
            var path=mc.gameDirectory.toPath().resolve("validation/precision-review.json");Files.createDirectories(path.getParent());
            require(!Files.exists(path),"Preserve previous native review proof");
            Files.writeString(path,new GsonBuilder().setPrettyPrinting().create().toJson(s.proof),StandardOpenOption.CREATE_NEW);
        } catch(java.io.IOException failure){throw new IllegalStateException("Cannot write native review proof",failure);}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("lotf.validation.itemDesignAuto"))return;
        var mc=Minecraft.getInstance();if(session==null){
            if(mc.player==null||mc.level==null||mc.getOverlay()!=null)return;
            session=new Session();session.selected=mc.player.getInventory().selected;
            session.fov=mc.options.fov().get();session.hideGui=mc.options.hideGui;
            session.yaw=mc.player.getYRot();session.pitch=mc.player.getXRot();
            session.profile=ClientConfig.PROFILE.get();
        }
        var s=session;if(s.finished)return;
        try {
            require(mc.player!=null&&mc.level!=null,"Native client disconnected during visual collection");
            require(++s.age<18000,"Native visual collection deadline exceeded");s.ticks++;
            if(s.capture!=null){
                if(!s.capture.isDone())return;s.capture.join();
                var row=new JsonObject();row.addProperty("file",s.pendingName);row.addProperty("tick",s.age);
                if(s.screen!=null)row.addProperty("actualRenderedFrames",s.screen.renderedFrames());
                s.frames.add(row);s.capture=null;s.go(s.next);return;
            }
            switch(s.stage){
                case WARM -> {
                    if(s.ticks<100)return;
                    require(System.getProperty("lotf.validation.designSource","").matches("[0-9a-f]{40}"),"Missing frozen driver source");
                    require(System.getProperty("lotf.validation.designJar","").matches("[A-Fa-f0-9]{64}"),"Missing artifact identity");
                    require(PrecisionMaterialRenderTypes.programsReady(),"Native material programs not loaded");
                    var probe=new ItemStack(BuiltInRegistries.ITEM.get(id("grip_basic")));
                    require(mc.getItemRenderer().getModel(probe,mc.level,mc.player,0).getRenderTypes(probe,false)
                            .contains(PrecisionMaterialRenderTypes.metal()),"Metal model uses an unexpected native render pass");
                    var gem=new ItemStack(SaberContent.KYBER.get());gem.set(SaberContent.KYBER_DATA.get(),KyberData.natural(KyberKind.values()[0],new UUID(0,1234),.9,.9));
                    require(mc.getItemRenderer().getModel(gem,mc.level,mc.player,0).getRenderTypes(gem,false)
                            .contains(PrecisionMaterialRenderTypes.crystal()),"Crystal model uses an unexpected native render pass");
                    s.proof.addProperty("nativeMaterialProgramsAndModelPassesVerified",true);
                    require(mc.player.getInventory().getItem(s.selected).is(BuiltInRegistries.ITEM.get(id("lightsaber"))),"Existing held saber fixture required");
                    plan(s);capture(mc,s,"actual_held_sabers",Stage.OPEN_WORKSHOP);
                }
                case OPEN_WORKSHOP -> {
                    if(s.ticks==1){require(mc.player.getInventory().getItem(1).isEmpty(),"Existing empty hotbar slot required");select(mc,1);return;}
                    if(s.ticks<5)return;
                    BlockPos found=null;
                    for(var pos:BlockPos.betweenClosed(mc.player.blockPosition().offset(-4,-2,-4),mc.player.blockPosition().offset(4,2,4)))
                        if(mc.level.hasChunkAt(pos)&&BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(pos).getBlock()).equals(id("saber_workshop"))){found=pos.immutable();break;}
                    require(found!=null,"Existing native workshop required");
                    mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(found),Direction.UP,found,false));s.go(Stage.WORKSHOP);
                }
                case WORKSHOP -> {
                    if(!(mc.screen instanceof SaberWorkshopScreen)){require(s.ticks<100,"Native workshop did not open");return;}
                    if(s.ticks<100)return;
                    s.proof.addProperty("actualWorkshopOpened",true);capture(mc,s,"actual_workshop",Stage.START_JOB);
                }
                case START_JOB -> {
                    if(mc.screen instanceof SaberWorkshopScreen){mc.player.closeContainer();select(mc,s.selected);return;}
                    if(s.jobIndex>=s.jobs.size()){
                        mc.setScreen(null);s.screen=null;s.reload=mc.reloadResourcePacks();s.go(Stage.RELOAD);return;
                    }
                    s.current=s.jobs.get(s.jobIndex++);var job=s.current;
                    ClientConfig.PROFILE.set(job.profile()==null?s.profile:job.profile());
                    s.screen=PrecisionItemGalleryScreen.reviewLighting(job.page(),job.view(),job.turn(),job.zoom(),job.light());
                    mc.setScreen(s.screen);s.go(Stage.JOB);
                }
                case JOB -> {
                    require(mc.screen==s.screen,"Native review screen changed unexpectedly");
                    if(s.screen.renderedFrames()<240)return;
                    capture(mc,s,s.current.name(),Stage.START_JOB);
                }
                case RELOAD -> {
                    if(!s.reload.isDone()||mc.getOverlay()!=null)return;s.reload.join();
                    require(PrecisionMaterialRenderTypes.programsReady(),"Material programs not available after native reload");
                    ClientConfig.PROFILE.set(s.profile);s.proof.addProperty("resourceReloadCompleted",true);
                    var index=PrecisionItemGalleryScreen.review(0,0,0,0);
                    s.screen=PrecisionItemGalleryScreen.review(index.sampleIndex("kyber · white"),1,1,1);
                    mc.setScreen(s.screen);s.go(Stage.RELOADED);
                }
                case RELOADED -> {
                    if(s.screen.renderedFrames()<240)return;
                    capture(mc,s,"after_reload_white",Stage.SELECT_DROP);
                }
                case SELECT_DROP -> {
                    mc.setScreen(null);s.screen=null;
                    require(mc.player.getInventory().getItem(5).is(slag()),"Existing slag fixture in slot5 required");
                    s.ownedBefore=owned(mc);s.proof.addProperty("slagOwnedBefore",s.ownedBefore);select(mc,5);s.go(Stage.DROP);
                }
                case DROP -> {
                    if(s.ticks<5)return;require(mc.player.drop(false),"Native common-item drop refused");s.go(Stage.SET_CAMERA);
                }
                case SET_CAMERA -> {
                    if(s.ticks<60)return;
                    require(owned(mc)==s.ownedBefore-1,"Native drop inventory cost mismatch");
                    for(var entity:mc.level.entitiesForRendering())if(entity instanceof ItemEntity item&&item.getItem().is(slag())&&item.distanceToSqr(mc.player)<36){s.dropped=item;break;}
                    require(s.dropped!=null&&s.dropped.getItem().getCount()==1,"Native replicated ground item required");
                    var delta=s.dropped.getBoundingBox().getCenter().subtract(mc.player.getEyePosition());
                    mc.player.setYRot((float)(Math.toDegrees(Math.atan2(delta.z,delta.x))-90));
                    mc.player.setXRot((float)-Math.toDegrees(Math.atan2(delta.y,Math.sqrt(delta.x*delta.x+delta.z*delta.z))));
                    mc.options.fov().set(30);mc.options.hideGui=true;s.go(Stage.GROUND);
                }
                case GROUND -> {
                    if(s.ticks<30)return;capture(mc,s,"actual_ground_slag",Stage.PICKUP_BEGIN);
                }
                case PICKUP_BEGIN -> {
                    mc.options.fov().set(s.fov);mc.options.hideGui=s.hideGui;mc.options.keyUp.setDown(true);s.go(Stage.PICKUP);
                }
                case PICKUP -> {
                    if(owned(mc)!=s.ownedBefore){require(s.ticks<60,"Native pickup not completed with bounded forward input");return;}
                    mc.options.keyUp.setDown(false);select(mc,s.selected);mc.player.setYRot(s.yaw);mc.player.setXRot(s.pitch);
                    s.proof.addProperty("slagOwnedAfter",owned(mc));s.proof.addProperty("nativeDropPickupCompleted",true);s.go(Stage.IDLE);
                }
                case IDLE -> {
                    // This exceeds the previous131s crash observation; it does
                    // not establish a general GLFW/driver fix.
                    if(s.age<4200)return;
                    capture(mc,s,"actual_after_pickup",Stage.DONE);
                }
                case DONE -> {
                    ClientConfig.PROFILE.set(s.profile);write(mc,s,true,null);s.finished=true;LegacyOfTheForce.LOGGER.info("PRECISION_NATIVE_REVIEW_PASS");mc.stop();
                }
            }
        } catch(Throwable error){
            s.finished=true;mc.options.keyUp.setDown(false);mc.options.fov().set(s.fov);mc.options.hideGui=s.hideGui;ClientConfig.PROFILE.set(s.profile);
            LegacyOfTheForce.LOGGER.error("PRECISION_NATIVE_REVIEW_FAILED",error);write(mc,s,false,error);mc.stop();
        }
    }
    private PrecisionItemReviewClientDriver(){}
}
