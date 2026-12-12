package com.legacyoftheforce.client;

import com.google.gson.*;
import com.legacyoftheforce.bosses.BossKind;
import com.legacyoftheforce.quests.AdventureRole;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Batch of genuine framebuffers, not a gameplay bot or invented image gallery. */
@EventBusSubscriber(modid="legacyoftheforce",value=Dist.CLIENT)
public final class GlobalArtReviewClientDriver {
    private record Case(String category,String key,String view){String name(){return category+"_"+key+"_"+view;}String command(){return category.equals("site")?"lotf_global_visit "+key:"lotf_global_art "+category+" "+key+" "+view;}}
    private static final List<Case> CASES=new ArrayList<>();
    static{
        if(Boolean.getBoolean("lotf.validation.globalSitesOnly")){
            for(var planet:com.legacyoftheforce.planets.PlanetId.values())CASES.add(new Case("site",planet.key(),"quarter"));
        }else{
        for(var kind:BossKind.values())for(var view:List.of("front","rear","quarter"))CASES.add(new Case("boss",kind.path,view));
        for(var role:AdventureRole.values())for(var view:List.of("front","quarter"))CASES.add(new Case("person",role.key(),view));
        for(var size:List.of("starter","small","medium","large"))for(var view:List.of("front","side","quarter"))CASES.add(new Case("speeder",size,view));
        for(var ui:List.of("profile","journal","workshop","garage","models","garage_courier","garage_duo","garage_cargo"))for(var view:List.of("scale2","scale3"))CASES.add(new Case("ui",ui,view));
        if(Boolean.getBoolean("lotf.validation.globalRemainingOnly"))CASES.removeIf(c->!c.category.equals("speeder")&&!c.category.equals("ui"));
        if(Boolean.getBoolean("lotf.validation.globalCharactersOnly"))CASES.removeIf(c->!c.category.equals("boss")&&!c.category.equals("person"));
        if(Boolean.getBoolean("lotf.validation.globalChangedOnly"))CASES.removeIf(c->c.category.equals("person"));
        if(Boolean.getBoolean("lotf.validation.globalUiOnly"))CASES.removeIf(c->!c.category.equals("ui"));
        if(Boolean.getBoolean("lotf.validation.globalPolishOnly"))CASES.removeIf(c->!(c.category.equals("boss")&&c.view.equals("quarter")
                ||c.category.equals("speeder")||c.category.equals("ui")&&List.of("profile","garage").contains(c.key)));
        if(Boolean.getBoolean("lotf.validation.globalDevelopmentOnly"))CASES.removeIf(c->!(c.category.equals("speeder")&&c.key.equals("small")
                ||c.category.equals("ui")&&List.of("profile","garage","models","garage_courier").contains(c.key)));
        if(Boolean.getBoolean("lotf.validation.globalFleetOnly"))CASES.removeIf(c->!(c.category.equals("speeder")&&List.of("medium","large").contains(c.key)
                ||c.category.equals("ui")&&List.of("models","garage_duo","garage_cargo").contains(c.key)));
        if(Boolean.getBoolean("lotf.validation.globalIncludeSites"))
            for(var planet:com.legacyoftheforce.planets.PlanetId.values())CASES.add(new Case("site",planet.key(),"quarter"));
        }
        String selection=System.getProperty("lotf.validation.globalSubjects","");
        if(!selection.isEmpty()){
            var requested=new HashSet<>(List.of(selection.split(",")));
            var available=new HashSet<String>();
            for(var c:CASES)available.add(c.category+"_"+c.key);
            if(!available.containsAll(requested))throw new IllegalArgumentException("Unknown or excluded art review subject: "+selection);
            CASES.removeIf(c->!requested.contains(c.category+"_"+c.key));
        }
    }
    private static int index,joined,ticks,minFps,maxFps,failures,completionWait;private static long frames;
    private static boolean sent,marked,finished,expected,prototypeCheckSent,templateChosen;private static BlockPos at;
    private static CompletableFuture<Void> capture;
    private static final JsonArray results=new JsonArray();
    private static boolean enabled(){return Boolean.getBoolean("lotf.validation.globalArt");}
    @SubscribeEvent public static void message(ClientChatReceivedEvent.System event){
        if(!enabled()||!event.getMessage().getString().startsWith("LOTF_GLOBAL_ART "))return;
        event.setCanceled(true);var parts=event.getMessage().getString().split(" ");
        if(!sent||!parts[1].equals(CASES.get(index).name()))throw new IllegalStateException("Photo marker mismatch");
        at=new BlockPos(Integer.parseInt(parts[2]),Integer.parseInt(parts[3]),Integer.parseInt(parts[4]));
        ticks=0;frames=0;minFps=Integer.MAX_VALUE;maxFps=0;marked=true;
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){if(enabled()&&marked&&ticks>30)frames++;}
    private static void write(Minecraft mc,String file,JsonObject proof){
        try{var out=mc.gameDirectory.toPath().resolve("validation/global-art");Files.createDirectories(out);Files.writeString(out.resolve(file),new GsonBuilder().setPrettyPrinting().create().toJson(proof),StandardOpenOption.CREATE_NEW);}catch(java.io.IOException error){throw new IllegalStateException(error);}
    }
    private static JsonArray garageLabelOverflows(Minecraft mc){
        var failures=new JsonArray();
        for(var part:com.legacyoftheforce.speeder.SpeederContent.PART_NAMES)checkLabel(mc,failures,"part_short_"+part,70);
        for(var status:com.legacyoftheforce.speeder.SpeederGarageMenu.Status.values())checkLabel(mc,failures,"status_short_"+status.name().toLowerCase(Locale.ROOT),130);
        for(var error:com.legacyoftheforce.speeder.BlueprintValidator.Error.values())checkLabel(mc,failures,"status_short_error_"+error.name().toLowerCase(Locale.ROOT),130);
        checkLabel(mc,failures,"rotate_short",30);return failures;
    }
    private static void checkLabel(Minecraft mc,JsonArray failures,String suffix,int available){
        var key="speeder.legacyoftheforce."+suffix;var text=net.minecraft.network.chat.Component.translatable(key);
        int width=mc.font.width(text);
        if(text.getString().equals(key)||width>available){var failure=new JsonObject();failure.addProperty("key",key);failure.addProperty("pixels",width);failure.addProperty("available",available);failures.add(failure);}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!enabled()||finished)return;
        var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null||mc.getOverlay()!=null)return;
        if(++joined<160)return;
        if((Boolean.getBoolean("lotf.validation.globalPolishOnly")||Boolean.getBoolean("lotf.validation.globalFleetOnly"))&&!prototypeCheckSent){
            // Same ordered native connection as the photo commands. Root collector must
            // also verify LOTF_GLOBAL_PROTOTYPES_VALID 4 in the independent server log.
            mc.getConnection().sendCommand("lotf_global_check");prototypeCheckSent=true;return;
        }
        if(index==CASES.size()){
            // Let asynchronous chunk work from the final dimension visit settle while
            // the normal server loop still runs. This does not certify shutdown success.
            if(Boolean.getBoolean("lotf.validation.globalStopServer")&&completionWait++<400)return;
            var proof=new JsonObject();proof.addProperty("passed",failures==0);proof.addProperty("cases",results.size());proof.addProperty("failures",failures);proof.add("results",results);
            write(mc,"review.json",proof);finished=true;
            if(Boolean.getBoolean("lotf.validation.globalStopServer"))mc.getConnection().sendCommand("stop");
            mc.stop();return;
        }
        var next=CASES.get(index);
        if(!sent){
            mc.player.closeContainer();mc.options.hideGui=!next.category.equals("ui");mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.fov().set(45);
            mc.options.guiScale().set(next.view.equals("scale3")?3:2);mc.resizeDisplay();
            ClientConfig.PROFILE.set(ClientConfig.Profile.CINEMATIC);
            mc.getConnection().sendCommand(next.command());sent=true;return;
        }
        if(!marked){if(joined>1200){
            var failure=new JsonObject();failure.addProperty("passed",false);failure.addProperty("failedCase",next.name());failure.addProperty("reason","No server photo marker; inspect server fixture failure");failure.add("completed",results);
            write(mc,"interrupted.json",failure);finished=true;mc.stop();
        }return;}
        if(capture!=null){
            if(!capture.isDone())return;capture.join();capture=null;
            var proof=new JsonObject();proof.addProperty("case",next.name());proof.addProperty("scope","Staged native frozen-subject art review, not combat or paid crafting");
            proof.addProperty("pid",ProcessHandle.current().pid());proof.addProperty("artifactSha256",System.getProperty("lotf.validation.designJar"));proof.addProperty("source",System.getProperty("lotf.validation.designSource"));
            proof.addProperty("display",System.getProperty("lotf.dev.display"));proof.addProperty("dimension",mc.level.dimension().location().toString());
            proof.addProperty("screen",mc.screen==null?"world":mc.screen.getClass().getSimpleName());proof.addProperty("expectedSubjectOrScreen",expected);
            proof.addProperty("nativeFrames",frames);proof.addProperty("minimumDisplayedFps",minFps);proof.addProperty("maximumDisplayedFps",maxFps);
            proof.addProperty("guiScale",mc.options.guiScale().get());proof.addProperty("programsReady",PrecisionMaterialRenderTypes.programsReady());
            proof.addProperty("x",mc.player.getX());proof.addProperty("y",mc.player.getY());proof.addProperty("z",mc.player.getZ());
            proof.addProperty("onGround",mc.player.onGround());
            proof.addProperty("windowWidth",mc.getWindow().getWidth());proof.addProperty("windowHeight",mc.getWindow().getHeight());
            if(next.category.equals("ui")&&next.key.equals("garage"))proof.add("garageLabelOverflows",garageLabelOverflows(mc));
            if(!expected)failures++;results.add(proof);write(mc,next.name()+".json",proof);
            index++;marked=false;sent=false;templateChosen=false;joined=160;return;
        }
        ticks++;
        if(next.category.equals("ui")&&List.of("models","garage_courier","garage_duo","garage_cargo").contains(next.key)){
            if(mc.screen instanceof SpeederGarageScreen&&!templateChosen)pressButton(mc,"speeder.legacyoftheforce.models_open");
            if(!next.key.equals("models")&&mc.screen instanceof SpeederDesignScreen){
                if(pressButton(mc,"speeder.legacyoftheforce.model_"+next.key.substring(7)))templateChosen=true;
            }
        }
        if(next.category.equals("ui")&&(ticks==30||ticks==70)&&mc.screen==null){
            if(next.key.equals("profile"))mc.getConnection().sendCommand("lotf profile menu");
            else if(next.key.equals("journal"))mc.getConnection().sendCommand("lotf journal");
            else mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(at),Direction.UP,at,false));
        }
        if(ticks>30){minFps=Math.min(minFps,mc.getFps());maxFps=Math.max(maxFps,mc.getFps());}
        expected=false;
        if(next.category.equals("ui"))expected=mc.screen!=null&&mc.screen.getClass().getSimpleName().equals(switch(next.key){case "profile"->"SkillScreen";case "journal"->"QuestJournalScreen";case "workshop"->"SaberWorkshopScreen";case "models"->"SpeederDesignScreen";default->"SpeederGarageScreen";});
        else if(next.category.equals("site"))expected=mc.level.dimension().location().toString().equals("legacyoftheforce:"+next.key)
                &&mc.level.getBlockState(BlockPos.containing(mc.gameRenderer.getMainCamera().getPosition())).isAir();
        else{
            String type="legacyoftheforce:"+(next.category.equals("person")?"person_"+next.key:next.category.equals("speeder")?"speeder":next.key);
            for(var entity:mc.level.entitiesForRendering())if(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString().equals(type)&&entity.distanceToSqr(mc.player)<144)expected=true;
        }
        if(next.category.equals("ui"))expected&=Math.abs(mc.player.getY()-at.getY())<.1&&mc.level.getBlockState(mc.player.blockPosition().below()).isSolid();
        if(next.category.equals("ui")&&List.of("garage","garage_courier","garage_duo","garage_cargo").contains(next.key))expected&=garageLabelOverflows(mc).isEmpty();
        if(next.category.equals("ui")&&List.of("garage_courier","garage_duo","garage_cargo").contains(next.key)){
            if(mc.player.containerMenu instanceof com.legacyoftheforce.speeder.SpeederGarageMenu menu){
                int count=0;for(int y=0;y<menu.gridHeight();y++)for(int x=0;x<menu.gridWidth();x++)for(int z=0;z<menu.gridDepth();z++)if(menu.gridModuleAt(x,y,z)>=0)count++;
                expected&=templateChosen&&count==switch(next.key){case "garage_duo"->12;case "garage_cargo"->17;default->8;}&&menu.error()==com.legacyoftheforce.speeder.BlueprintValidator.Error.NONE;
            }else expected=false;
        }
        if(ticks<100||frames<120||!expected&&ticks<240)return;
        var file="global_"+next.name()+".png";var path=mc.gameDirectory.toPath().resolve("screenshots").resolve(file);
        if(Files.exists(path))throw new IllegalStateException("Preserve previous native photograph");
        capture=new CompletableFuture<>();Screenshot.grab(mc.gameDirectory,file,mc.getMainRenderTarget(),result->{if(Files.isRegularFile(path))capture.complete(null);else capture.completeExceptionally(new IllegalStateException("Native PNG missing"));});
    }
    private static boolean pressButton(Minecraft mc,String key){
        if(mc.screen==null)return false;
        String label=net.minecraft.network.chat.Component.translatable(key).getString();
        for(var child:mc.screen.children())if(child instanceof net.minecraft.client.gui.components.Button button&&button.active&&button.visible&&button.getMessage().getString().equals(label)){
            button.onPress();return true;
        }
        return false;
    }
}
