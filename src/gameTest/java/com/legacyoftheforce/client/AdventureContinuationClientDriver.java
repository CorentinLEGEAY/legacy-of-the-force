package com.legacyoftheforce.client;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.content.AdventureRoute;
import com.legacyoftheforce.core.operation.AtomicNbtFile;
import com.legacyoftheforce.lightsaber.*;
import com.legacyoftheforce.planets.*;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.*;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundSourceEvent;

/** Ordinary native inventory/crafting/use/terminal input over the completed paid adventure. */
@EventBusSubscriber(modid="legacyoftheforce",value=Dist.CLIENT)
public final class AdventureContinuationClientDriver {
    private record Cue(String id,float volume,float pitch){}
    private static final ConcurrentLinkedQueue<Cue> CUES=new ConcurrentLinkedQueue<>();
    private static final Set<String> ACKS=new HashSet<>();
    private static final ListTag frames=new ListTag(),crafts=new ListTag(),sounds=new ListTag();
    private static String stage="START";private static long ticks,ready;private static int role,selected,equippedSource;
    private static ListTag before;private static SaberData originalSaber;private static CameraType camera;private static HumanoidArm arm;
    private static NativeCraftingDriver crafting;private static final ArrayDeque<ResourceLocation> recipes=new ArrayDeque<>();private static BlockPos portable;
    private static boolean observation(){return Boolean.getBoolean("lotf.validation.adventureObservation");}
    private static String proofName(){return observation()?"adventure-observation-client":"adventure-continuation-client";}
    @SubscribeEvent public static void feedback(ClientChatReceivedEvent.System event){if(Boolean.getBoolean("lotf.validation.adventureContinuation")){String text=event.getMessage().getString();if(text.startsWith("LOTF_CONTINUATION_"))ACKS.add(text.substring("LOTF_CONTINUATION_".length()));}}
    @SubscribeEvent public static void sound(PlaySoundSourceEvent event){
        if(!Boolean.getBoolean("lotf.validation.adventureContinuation"))return;var sound=event.getSound();
        if(sound.getLocation().getNamespace().equals("legacyoftheforce")&&CUES.size()<64)CUES.add(new Cue(sound.getLocation().toString(),sound.getVolume(),sound.getPitch()));
    }
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException("Continuation "+stage+": "+message);}
    private static void next(String value,int delay){stage=value;ready=ticks+delay;Minecraft.getInstance().gui.getChat().clearMessages(false);LegacyOfTheForce.LOGGER.info("ADVENTURE_CONTINUATION_STAGE {} {}",role,value);}
    private static void checkpoint(Minecraft mc,String phase){mc.getConnection().sendCommand("lotf_continuation phase "+phase);}
    private static void use(Minecraft mc,BlockPos pos){NativeWalkingDriver.face(mc,Vec3.atCenterOf(pos));mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false));}
    private static void press(Minecraft mc,String key){
        String text=Component.translatable(key).getString();var button=mc.screen.children().stream().filter(child->child instanceof Button).map(child->(Button)child)
                .filter(b->b.visible&&b.active&&b.getMessage().getString().equals(text)).findFirst().orElseThrow();
        double x=button.getX()+button.getWidth()/2d,y=button.getY()+button.getHeight()/2d;
        require(mc.screen.mouseClicked(x,y,0),"Real terminal mouse hitbox must accept input");mc.screen.mouseReleased(x,y,0);
    }
    private static int nativeSlot(Minecraft mc,int index){for(int i=0;i<mc.player.inventoryMenu.slots.size();i++){var slot=mc.player.inventoryMenu.getSlot(i);if(slot.container==mc.player.getInventory()&&slot.getContainerSlot()==index)return i;}throw new IllegalStateException("Native inventory slot not found");}
    private static void equip(Minecraft mc,Item item){
        equippedSource=-1;for(int i=0;i<36;i++)if(mc.player.getInventory().getItem(i).is(item)){equippedSource=i;break;}
        require(equippedSource>=0,"Required originally owned/crafted item is absent");mc.setScreen(new InventoryScreen(mc.player));
        if(equippedSource!=8)mc.gameMode.handleInventoryMouseClick(0,nativeSlot(mc,equippedSource),8,ClickType.SWAP,mc.player);
        mc.player.closeContainer();mc.player.getInventory().selected=8;mc.getConnection().send(new ServerboundSetCarriedItemPacket(8));
    }
    private static void restore(Minecraft mc){
        mc.setScreen(new InventoryScreen(mc.player));if(equippedSource!=8)mc.gameMode.handleInventoryMouseClick(0,nativeSlot(mc,equippedSource),8,ClickType.SWAP,mc.player);
        mc.player.closeContainer();mc.player.getInventory().selected=selected;mc.getConnection().send(new ServerboundSetCarriedItemPacket(selected));
    }
    private static void frame(Minecraft mc,String name){
        mc.gui.getChat().clearMessages(false);String file="adventure-continue-"+name+".png";
        Screenshot.grab(mc.gameDirectory,file,mc.getMainRenderTarget(),message->LegacyOfTheForce.LOGGER.info("ADVENTURE_CONTINUATION_CAPTURE {}",file));
        var row=new CompoundTag();row.putString("name",name);row.putString("file",file);row.putString("dimension",mc.level.dimension().location().toString());
        row.putString("camera",mc.options.getCameraType().name());row.putString("arm",mc.player.getMainArm().name());row.putInt("width",mc.getWindow().getWidth());row.putInt("height",mc.getWindow().getHeight());row.put("Inventory",mc.player.getInventory().save(new ListTag()));
        if(!mc.player.getMainHandItem().isEmpty())row.put("held",mc.player.getMainHandItem().save(mc.level.registryAccess()));frames.add(row);
    }
    private static GalacticTerminalMenu terminal(Minecraft mc){require(mc.screen instanceof GalacticTerminalScreen&&mc.player.containerMenu instanceof GalacticTerminalMenu,"Native galactic terminal required");return (GalacticTerminalMenu)mc.player.containerMenu;}
    private static BlockHitResult placement(Minecraft mc){
        for(var mutable:BlockPos.betweenClosed(mc.player.blockPosition().offset(-2,-2,-2),mc.player.blockPosition().offset(2,1,2))){var support=mutable.immutable();if(mc.level.getBlockState(support).getCollisionShape(mc.level,support).isEmpty())continue;
            for(var face:Direction.values()){var pos=support.relative(face);var state=mc.level.getBlockState(pos);if((!state.isAir()&&!state.is(net.minecraft.world.level.block.Blocks.SNOW))||!mc.player.canInteractWithBlock(pos,0)||mc.level.players().stream().anyMatch(p->new AABB(pos).intersects(p.getBoundingBox())))continue;
                return new BlockHitResult(Vec3.atCenterOf(support).add(Vec3.atLowerCornerOf(face.getNormal()).scale(.5)),face,support,false);}}
        throw new IllegalStateException("No safe native portable placement in reach");
    }
    static void failure(Minecraft mc,Exception failure){
        try{var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putLong("pid",ProcessHandle.current().pid());proof.putBoolean("passed",false);proof.putString("stage",stage);proof.putString("error",failure.toString());proof.put("frames",frames);proof.put("crafts",crafts);proof.put("soundChannels",sounds);
            if(before!=null)proof.put("before",before);if(mc.player!=null){proof.putUUID("owner",mc.player.getUUID());proof.put("Inventory",mc.player.getInventory().save(new ListTag()));}
            AtomicNbtFile.write(mc.gameDirectory.toPath().resolve("validation/"+proofName()+"-failed.nbt"),proof,4*1024*1024);
        }catch(Exception evidenceFailure){LegacyOfTheForce.LOGGER.error("ADVENTURE_CONTINUATION_FAILURE_PROOF_UNAVAILABLE",evidenceFailure);}
    }
    public static boolean step(Minecraft mc)throws Exception{
        ticks++;Cue cue;while((cue=CUES.poll())!=null){var row=new CompoundTag();row.putString("id",cue.id());row.putFloat("volume",cue.volume());row.putFloat("pitch",cue.pitch());sounds.add(row);}
        require(!ACKS.contains("FAILED"),"Server rejected a continuation checkpoint");require(mc.player.isAlive(),"Original owner must remain alive");if(ticks<ready)return false;
        switch(stage){
            case "START"->{
                role=AdventureRoute.NAMES.indexOf(mc.player.getGameProfile().getName());require(role>=0,"Original paid owner required");
                before=mc.player.getInventory().save(new ListTag());selected=mc.player.getInventory().selected;camera=mc.options.getCameraType();arm=mc.options.mainHand().get();
                mc.options.setCameraType(CameraType.FIRST_PERSON);equip(mc,SaberContent.SABER.get());next("WORKSHOP",140);
            }
            case "WORKSHOP"->{originalSaber=mc.player.getMainHandItem().get(SaberContent.ASSEMBLY.get());require(originalSaber!=null&&originalSaber.supported(),"Actual identified paid saber required");NativeWalkingDriver.face(mc,Vec3.atCenterOf(AdventureRoute.workshop(role)));next("WORKSHOP_FRAME",24);}
            case "WORKSHOP_FRAME"->{frame(mc,"world-workshop");NativeWalkingDriver.face(mc,Vec3.atCenterOf(AdventureRoute.garage(role)));next("GARAGE_FRAME",24);}
            case "GARAGE_FRAME"->{frame(mc,"world-garage");NativeWalkingDriver.face(mc,Vec3.atCenterOf(AdventureRoute.terminal(role)));next("TERMINAL_FRAME",24);}
            case "TERMINAL_FRAME"->{frame(mc,"world-terminal");mc.options.mainHand().set(HumanoidArm.RIGHT);mc.options.broadcastOptions();
                if(!observation()||originalSaber.crystal().isPresent()&&!originalSaber.active())mc.gameMode.useItem(mc.player,InteractionHand.MAIN_HAND);next("RIGHT",30);}
            case "RIGHT"->{
                var actual=mc.player.getMainHandItem().get(SaberContent.ASSEMBLY.get());boolean expected=originalSaber.crystal().isPresent()?(observation()||!originalSaber.active()):originalSaber.active();require(actual!=null&&actual.active()==expected,"Native activation/refusal must match the actually owned crystal");
                frame(mc,"saber-right");mc.options.mainHand().set(HumanoidArm.LEFT);mc.options.broadcastOptions();next("LEFT",30);
            }
            case "LEFT"->{require(mc.player.getMainArm()==HumanoidArm.LEFT,"Actual left arm must synchronize");frame(mc,"saber-left");mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);next("THIRD",30);}
            case "THIRD"->{frame(mc,"saber-third");if(originalSaber.crystal().isPresent()&&(!observation()||!originalSaber.active()))mc.gameMode.useItem(mc.player,InteractionHand.MAIN_HAND);next("RESTORE_VIEW",30);}
            case "RESTORE_VIEW"->{
                require(originalSaber.equals(mc.player.getMainHandItem().get(SaberContent.ASSEMBLY.get())),"Ignite/extinguish must restore exact paid saber data");mc.options.mainHand().set(arm);mc.options.broadcastOptions();mc.options.setCameraType(CameraType.FIRST_PERSON);restore(mc);next("VIEWED",20);
            }
            case "VIEWED"->{require(before.equals(mc.player.getInventory().save(new ListTag())),"World views must preserve all original slots/components");checkpoint(mc,"VIEWED");next(observation()?"FINISH":"OPEN_CRAFT",10);}
            case "OPEN_CRAFT"->{
                if(!ACKS.contains("ACK_VIEWED"))return false;
                if(mc.player.getInventory().countItem(PlanetContent.coordinates(PlanetId.TATOOINE))==0){recipes.add(ResourceLocation.parse("minecraft:compass"));recipes.add(ResourceLocation.parse("legacyoftheforce:tatooine_coordinates"));}
                recipes.add(ResourceLocation.parse("legacyoftheforce:galactic_terminal"));use(mc,AdventureRoute.table(role));next("CRAFT",16);
            }
            case "CRAFT"->{
                if(!(mc.player.containerMenu instanceof CraftingMenu))return false;
                if(crafting==null&&!recipes.isEmpty())crafting=new NativeCraftingDriver(recipes.remove());
                if(crafting!=null){if(crafting.step(mc,ticks)){crafts.add(crafting.proof(mc));crafting=null;}return false;}
                mc.player.closeContainer();checkpoint(mc,"CRAFTED");next("OPEN_MAP",12);
            }
            case "OPEN_MAP"->{if(!ACKS.contains("ACK_CRAFTED"))return false;use(mc,AdventureRoute.terminal(role));next("SELECT",16);}
            case "SELECT"->{
                terminal(mc);String label=Component.translatable("travel.legacyoftheforce.planet_tatooine").getString();var b=mc.screen.children().stream().filter(c->c instanceof Button).map(c->(Button)c).filter(c->c.visible&&c.active&&c.getMessage().getString().contains(label)).findFirst().orElseThrow();
                require(mc.screen.mouseClicked(b.getX()+b.getWidth()/2d,b.getY()+b.getHeight()/2d,0),"Native destination selector hitbox required");mc.screen.mouseReleased(b.getX()+b.getWidth()/2d,b.getY()+b.getHeight()/2d,0);next("DECODE",16);
            }
            case "DECODE"->{var menu=terminal(mc);require(menu.selectedPlanet()==PlanetId.TATOOINE&&!menu.known(),"New Tatooine chart must be decoded without resetting Ilum");press(mc,"travel.legacyoftheforce.decode");next("DECODED",60);}
            case "DECODED"->{require(terminal(mc).known(),"Native chart debit must unlock Tatooine");checkpoint(mc,"DECODED");next("WAIT_TRAVEL",12);}
            case "WAIT_TRAVEL"->{if(!ACKS.contains("TRAVEL_"+role))return false;require(terminal(mc).cost()==2,"Default prepaid round-trip cost required");press(mc,"travel.legacyoftheforce.depart");next("OUT_CONFIRM",16);}
            case "OUT_CONFIRM"->{require(mc.level.dimension().equals(Level.OVERWORLD),"First click only confirms");press(mc,"travel.legacyoftheforce.confirm");next("ARRIVE",60);}
            case "ARRIVE"->{if(!mc.level.dimension().equals(PlanetId.TATOOINE.dimension()))return false;frame(mc,"tatooine-arrival");checkpoint(mc,"ARRIVED");next("EQUIP_PORTABLE",12);}
            case "EQUIP_PORTABLE"->{if(!ACKS.contains("ACK_ARRIVED"))return false;equip(mc,PlanetContent.TERMINAL_ITEM.get());next("PLACE",20);}
            case "PLACE"->{var hit=placement(mc);portable=hit.getBlockPos().relative(hit.getDirection());mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,hit);next("PLACED",20);}
            case "PLACED"->{require(mc.level.getBlockState(portable).is(PlanetContent.TERMINAL.get())&&mc.player.getInventory().countItem(PlanetContent.TERMINAL_ITEM.get())==1,"Exactly one natively crafted portable terminal must be placed");NativeWalkingDriver.face(mc,Vec3.atCenterOf(portable));frame(mc,"portable-placed");restore(mc);next("PLACED_RECORD",20);}
            case "PLACED_RECORD"->{mc.getConnection().sendCommand("lotf_continuation placed "+portable.getX()+" "+portable.getY()+" "+portable.getZ());next("OPEN_RETURN",12);}
            case "OPEN_RETURN"->{if(!ACKS.contains("ACK_PLACED"))return false;use(mc,portable);next("RETURN",16);}
            case "RETURN"->{require(terminal(mc).atPlanet()&&terminal(mc).credit(),"Actual prepaid return required");press(mc,"travel.legacyoftheforce.return");next("RETURN_CONFIRM",16);}
            case "RETURN_CONFIRM"->{press(mc,"travel.legacyoftheforce.confirm_return");next("HOME",60);}
            case "HOME"->{if(!mc.level.dimension().equals(Level.OVERWORLD))return false;frame(mc,"home-returned");checkpoint(mc,"RETURNED");next("FINISH",12);}
            case "FINISH"->{if(!ACKS.contains(observation()?"ACK_VIEWED":"ACK_RETURNED"))return false;mc.options.setCameraType(camera);mc.options.mainHand().set(arm);mc.options.broadcastOptions();checkpoint(mc,"FINISHED");next("WAIT_PASS",12);}
            case "WAIT_PASS"->{
                if(!ACKS.contains("PASS"))return false;
                if(!observation()&&originalSaber.crystal().isPresent()){var ids=new HashSet<String>();for(var raw:sounds)ids.add(((CompoundTag)raw).getString("id"));require(ids.contains("legacyoftheforce:saber_ignite")&&ids.contains("legacyoftheforce:saber_extinguish"),"Native audio channels must play both real saber cues; no hearing quality claim");}
                var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putLong("pid",ProcessHandle.current().pid());proof.putUUID("owner",mc.player.getUUID());proof.putBoolean("passed",true);proof.put("before",before);proof.put("Inventory",mc.player.getInventory().save(new ListTag()));proof.put("frames",frames);proof.put("crafts",crafts);proof.put("soundChannels",sounds);if(portable!=null)proof.putIntArray("terminal",new int[]{portable.getX(),portable.getY(),portable.getZ()});proof.putString("language",mc.getLanguageManager().getSelected());
                proof.putBoolean("observeOnly",observation());AtomicNbtFile.write(mc.gameDirectory.toPath().resolve("validation/"+proofName()+".nbt"),proof,4*1024*1024);LegacyOfTheForce.LOGGER.info(observation()?"ADVENTURE_OBSERVATION_CLIENT_PASS role={}":"ADVENTURE_CONTINUATION_CLIENT_PASS role={}",role);next("DONE",0);return true;
            }
            case "DONE"->{return true;}
            default->throw new IllegalStateException("Unknown native continuation stage "+stage);
        }return false;
    }
}
