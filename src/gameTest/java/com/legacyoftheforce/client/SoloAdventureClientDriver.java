package com.legacyoftheforce.client;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.content.*;
import com.legacyoftheforce.core.operation.AtomicNbtFile;
import com.legacyoftheforce.lightsaber.*;
import com.legacyoftheforce.planets.*;
import com.legacyoftheforce.rpg.SkillMenu;
import com.legacyoftheforce.speeder.SpeederEntity;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Ordinary UI, keyboard and item inputs in a real integrated server; no position/inventory setters. */
@EventBusSubscriber(modid="legacyoftheforce",value=Dist.CLIENT)
public final class SoloAdventureClientDriver {
    private static final long STARTED=System.nanoTime();private static long ticks,ready;private static String stage="WAIT";
    private static final Set<String> ACKS=new HashSet<>();private static final ListTag frames=new ListTag(),crafts=new ListTag();
    private static NativeCraftingDriver crafting;private static int crafted,sourceSlot,selected;private static SaberData originalSaber;private static boolean finished;
    private static BlockPos returnTerminal;
    private static boolean blockDenied;
    private static boolean reload(){return System.getProperty("lotf.validation.soloAdventure.mode","").equals("Reload");}
    private static String mode(){return reload()?"reload":"first";}
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException("Solo "+stage+": "+message);}
    private static void next(String value,int delay){stage=value;ready=ticks+delay;LegacyOfTheForce.LOGGER.info("SOLO_ADVENTURE_STAGE {} {}",mode(),value);}
    private static void phase(Minecraft mc,String value){mc.getConnection().sendCommand("lotf_solo_adventure "+value);}
    private static void command(Minecraft mc,String value){mc.getConnection().sendCommand(value);}
    @SubscribeEvent public static void feedback(ClientChatReceivedEvent.System event){if(Boolean.getBoolean("lotf.validation.soloAdventure")){String t=event.getMessage().getString();if(t.startsWith("LOTF_SOLO_"))ACKS.add(t.substring("LOTF_SOLO_".length()));if(stage.equals("BLOCK_DENIED")&&t.equals(Component.translatable("force.legacyoftheforce.level_required").getString()))blockDenied=true;}}
    private static void press(Minecraft mc,String key){
        String text=Component.translatable(key).getString();var b=mc.screen.children().stream().filter(c->c instanceof Button).map(c->(Button)c).filter(c->c.visible&&c.active&&c.getMessage().getString().equals(text)).findFirst().orElseThrow();
        require(mc.screen.mouseClicked(b.getX()+b.getWidth()/2d,b.getY()+b.getHeight()/2d,0),"Native widget hitbox required");mc.screen.mouseReleased(b.getX()+b.getWidth()/2d,b.getY()+b.getHeight()/2d,0);
    }
    private static void use(Minecraft mc,BlockPos pos){NativeWalkingDriver.face(mc,Vec3.atCenterOf(pos));mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false));}
    private static int slot(Minecraft mc,int index){for(int i=0;i<mc.player.inventoryMenu.slots.size();i++){var slot=mc.player.inventoryMenu.getSlot(i);if(slot.container==mc.player.getInventory()&&slot.getContainerSlot()==index)return i;}throw new IllegalStateException("Native inventory slot missing");}
    private static void frame(Minecraft mc,String name){
        String file="solo-"+mode()+"-"+name+".png";Screenshot.grab(mc.gameDirectory,file,mc.getMainRenderTarget(),m->LegacyOfTheForce.LOGGER.info("SOLO_ADVENTURE_CAPTURE {}",file));
        var row=new CompoundTag();row.putString("name",name);row.putString("file",file);row.putString("dimension",mc.level.dimension().location().toString());row.put("Inventory",mc.player.getInventory().save(new ListTag()));row.putDouble("y",mc.player.getY());frames.add(row);
    }
    private static SpeederEntity vehicle(Minecraft mc){UUID id=UUID.fromString(System.getProperty("lotf.validation.soloAdventure.vehicle"));for(var e:mc.level.entitiesForRendering())if(e instanceof SpeederEntity v&&v.getUUID().equals(id))return v;throw new IllegalStateException("Original owned vehicle not rendered");}
    private static boolean walk(Minecraft mc,Vec3 point){
        if(!mc.player.onGround()){NativeWalkingDriver.stop(mc);return false;}
        if(mc.player.position().subtract(point).multiply(1,0,1).length()<.24){NativeWalkingDriver.stop(mc);return true;}
        require(mc.player.getY()>=point.y-.1&&mc.player.getY()<=point.y+4&&!mc.player.isPassenger()
                &&mc.level.getBlockState(BlockPos.containing(mc.player.getX(),point.y-1,mc.player.getZ())).is(net.minecraft.world.level.block.Blocks.STONE),"Native path must remain above the existing stone camp, including the vehicle collision surface after dismount");
        NativeWalkingDriver.face(mc,point.add(0,mc.player.getEyeHeight(),0));mc.options.keyUp.setDown(true);mc.options.keySprint.setDown(false);return false;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("lotf.validation.soloAdventure")||finished)return;var mc=Minecraft.getInstance();ticks++;
        try{
            require((System.nanoTime()-STARTED)/1_000_000_000L<540,"Integrated client deadline exceeded");
            require(mc.gameDirectory.toPath().toAbsolutePath().normalize().getFileName().toString().startsWith("run-adventure-solo-"),"Disposable paid solo profile required");
            if(mc.screen instanceof BackupConfirmScreen confirm){
                String title=confirm.getTitle().getString();
                if(title.equals(Component.translatable("selectWorld.backupQuestion.experimental").getString())||title.equals(Component.translatable("selectWorld.backupQuestion.customized").getString())){press(mc,"selectWorld.backupJoinConfirmButton");return;}
            }
            require(!ACKS.contains("FAILED"),"Integrated observer rejected an action");
            if(mc.player==null||mc.level==null||mc.gameMode==null||mc.getConnection()==null)return;
            require(mc.hasSingleplayerServer()&&mc.getConnection().getConnection().isMemoryConnection()&&mc.player.isAlive(),"Real living integrated owner required");
            if(ticks<ready)return;
            switch(stage){
                case "WAIT"->{if(!ACKS.contains("READY"))return;mc.options.setCameraType(CameraType.FIRST_PERSON);if(reload()){command(mc,"lotf skill menu");next("RELOAD_TREE",20);}else{command(mc,"lotf skill menu");next("SENSE",20);}}
                case "SENSE"->{if(!(mc.player.containerMenu instanceof SkillMenu menu)||!(mc.screen instanceof SkillScreen))return;int i=SkillMenu.IDS.indexOf("sense");if(menu.state(i)==0)return;if(menu.state(i)!=3)press(mc,"power.legacyoftheforce.sense");next("LEARN_LEAP",20);}
                case "LEARN_LEAP"->{var menu=(SkillMenu)mc.player.containerMenu;require(menu.state(SkillMenu.IDS.indexOf("sense"))==3&&menu.points()==10,"Real prerequisite without point grant required");press(mc,"power.legacyoftheforce.leap");next("LEARNED",20);}
                case "LEARNED"->{var menu=(SkillMenu)mc.player.containerMenu;require(menu.state(SkillMenu.IDS.indexOf("leap"))==3&&menu.points()==9,"Native UI must learn leap for one real point");frame(mc,"learned");mc.player.closeContainer();phase(mc,"LEARNED");next("SABER_EQUIP",12);}
                case "SABER_EQUIP"->{if(!ACKS.contains("ACK_LEARNED"))return;selected=mc.player.getInventory().selected;sourceSlot=-1;for(int i=0;i<36;i++)if(mc.player.getInventory().getItem(i).is(SaberContent.SABER.get())){sourceSlot=i;break;}require(sourceSlot>=0,"Original paid saber required");
                    mc.setScreen(new InventoryScreen(mc.player));if(sourceSlot!=8)mc.gameMode.handleInventoryMouseClick(0,slot(mc,sourceSlot),8,ClickType.SWAP,mc.player);mc.player.closeContainer();mc.player.getInventory().selected=8;mc.getConnection().send(new ServerboundSetCarriedItemPacket(8));next("SABER_USE",20);}
                case "SABER_USE"->{originalSaber=mc.player.getMainHandItem().get(SaberContent.ASSEMBLY.get());require(originalSaber!=null&&originalSaber.active(),"Real saved active saber required");mc.gameMode.useItem(mc.player,InteractionHand.MAIN_HAND);next("SABER_OFF",20);}
                case "SABER_OFF"->{require(!mc.player.getMainHandItem().get(SaberContent.ASSEMBLY.get()).active(),"Native item use must extinguish");phase(mc,"SABER_OFF");next("SABER_IGNITE",12);}
                case "SABER_IGNITE"->{if(!ACKS.contains("ACK_SABER_OFF"))return;mc.gameMode.useItem(mc.player,InteractionHand.MAIN_HAND);next("SABER_RESTORE",20);}
                case "SABER_RESTORE"->{require(originalSaber.equals(mc.player.getMainHandItem().get(SaberContent.ASSEMBLY.get())),"Ignition must preserve exact original crystal/components");frame(mc,"saber");mc.setScreen(new InventoryScreen(mc.player));if(sourceSlot!=8)mc.gameMode.handleInventoryMouseClick(0,slot(mc,sourceSlot),8,ClickType.SWAP,mc.player);mc.player.closeContainer();mc.player.getInventory().selected=selected;mc.getConnection().send(new ServerboundSetCarriedItemPacket(selected));next("SABER_ON",20);}
                case "SABER_ON"->{phase(mc,"SABER_ON");next("LEAP_FACE",12);}
                case "LEAP_FACE"->{if(!ACKS.contains("ACK_SABER_ON"))return;NativeWalkingDriver.face(mc,mc.player.getEyePosition().add(0,10,0));next("LEAP_CAST",20);}
                case "LEAP_CAST"->{command(mc,"lotf force power leap");next("LEAP",8);}
                case "LEAP"->{frame(mc,"leap");phase(mc,"LEAP");next("BLOCK_FACE",160);}
                case "BLOCK_FACE"->{if(!ACKS.contains("ACK_LEAP"))return;require(mc.player.onGround(),"Native leap must land safely before carrying");NativeWalkingDriver.face(mc,Vec3.atCenterOf(SoloAdventureValidation.source()).add(0,.501,0));next("BLOCK_GRAB",20);}
                case "BLOCK_GRAB"->{blockDenied=false;command(mc,"lotf force grab");next("BLOCK_DENIED",24);}
                case "BLOCK_DENIED"->{require(blockDenied,"Native level_required refusal must reach the client");frame(mc,"stone-level-refusal");phase(mc,"BLOCK_DENIED");next("WALK_GAP",12);}
                case "WALK_GAP"->{if(!ACKS.contains("ACK_BLOCK_DENIED"))return;if(walk(mc,new Vec3(201.5,100,201.5)))next("WALK_VEHICLE",4);}
                case "WALK_VEHICLE"->{if(walk(mc,new Vec3(203.5,100,202)))next("MOUNT",8);}
                case "MOUNT"->{NativeWalkingDriver.stop(mc);var v=vehicle(mc);NativeWalkingDriver.face(mc,v.getBoundingBox().getCenter());mc.gameMode.interact(mc.player,v,InteractionHand.MAIN_HAND);next("MOUNTED",24);}
                case "MOUNTED"->{require(mc.player.getVehicle() instanceof SpeederEntity&&vehicle(mc).isPilotPassenger(mc.player),"Native owner must mount real pilot seat");phase(mc,"MOUNTED");next("START_DRIVE",12);}
                case "START_DRIVE"->{if(!ACKS.contains("ACK_MOUNTED"))return;mc.options.keyUp.setDown(true);next("BRAKE",8);}
                case "BRAKE"->{mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(true);next("DRIVEN",6);}
                case "DRIVEN"->{NativeWalkingDriver.stop(mc);phase(mc,"DRIVEN");mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);NativeWalkingDriver.face(mc,mc.player.getEyePosition().add(0,-1,4));next("DRIVE_VIEW",24);}
                case "DRIVE_VIEW"->{frame(mc,"driven-speeder");mc.options.setCameraType(CameraType.FIRST_PERSON);next("DISMOUNT",30);}
                case "DISMOUNT"->{if(!ACKS.contains("ACK_DRIVEN"))return;mc.options.keyShift.setDown(true);next("PARKED",8);}
                case "PARKED"->{mc.options.keyShift.setDown(false);require(!mc.player.isPassenger(),"Native shift must dismount");phase(mc,"PARKED");next("WALK_BACK",12);}
                case "WALK_BACK"->{if(!ACKS.contains("ACK_PARKED"))return;if(walk(mc,new Vec3(201.5,100,201.5)))next("WALK_CENTER",4);}
                case "WALK_CENTER"->{if(walk(mc,new Vec3(200.5,100,200.5))){use(mc,AdventureRoute.table(0));next("FUEL",20);}}
                case "FUEL"->{if(!(mc.player.containerMenu instanceof CraftingMenu))return;if(crafted==2){mc.player.closeContainer();phase(mc,"CRAFTED");next("MAP",12);return;}
                    if(crafting==null)crafting=new NativeCraftingDriver(net.minecraft.resources.ResourceLocation.parse("legacyoftheforce:speeder_energy_cell"));if(crafting.step(mc,ticks)){crafts.add(crafting.proof(mc));crafting=null;crafted++;}}
                case "MAP"->{if(!ACKS.contains("ACK_CRAFTED"))return;use(mc,AdventureRoute.terminal(0));next("DEPART",20);}
                case "DEPART"->{if(!(mc.player.containerMenu instanceof GalacticTerminalMenu menu)||!(mc.screen instanceof GalacticTerminalScreen))return;require(menu.selectedPlanet()==PlanetId.ILUM&&menu.known()&&menu.cost()==2,"Saved Ilum discovery and actual price required");press(mc,"travel.legacyoftheforce.depart");next("OUT_CONFIRM",20);}
                case "OUT_CONFIRM"->{press(mc,"travel.legacyoftheforce.confirm");next("AWAY",60);}
                case "AWAY"->{if(!mc.level.dimension().equals(PlanetId.ILUM.dimension()))return;frame(mc,"ilum");phase(mc,"AWAY");next("FIND_RETURN",12);}
                case "FIND_RETURN"->{if(!ACKS.contains("ACK_AWAY"))return;selected=mc.player.getInventory().selected;sourceSlot=-1;for(int i=0;i<36;i++)if(mc.player.getInventory().getItem(i).is(PlanetContent.TERMINAL_ITEM.get())){sourceSlot=i;break;}
                    require(sourceSlot>=0,"Originally owned portable terminal required for a real return route");mc.setScreen(new InventoryScreen(mc.player));if(sourceSlot!=8)mc.gameMode.handleInventoryMouseClick(0,slot(mc,sourceSlot),8,ClickType.SWAP,mc.player);mc.player.closeContainer();mc.player.getInventory().selected=8;mc.getConnection().send(new ServerboundSetCarriedItemPacket(8));next("PLACE_RETURN",20);}
                case "PLACE_RETURN"->{var hit=AdventureContinuationClientDriver.placement(mc);returnTerminal=hit.getBlockPos().relative(hit.getDirection());mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,hit);next("PLACED",24);}
                case "PLACED"->{require(mc.level.getBlockState(returnTerminal).is(PlanetContent.TERMINAL.get()),"Native portable terminal placement required");frame(mc,"placed-return-terminal");mc.setScreen(new InventoryScreen(mc.player));if(sourceSlot!=8)mc.gameMode.handleInventoryMouseClick(0,slot(mc,sourceSlot),8,ClickType.SWAP,mc.player);mc.player.closeContainer();mc.player.getInventory().selected=selected;mc.getConnection().send(new ServerboundSetCarriedItemPacket(selected));next("PLACED_RECORD",20);}
                case "PLACED_RECORD"->{phase(mc,"PLACED");next("OPEN_RETURN",12);}
                case "OPEN_RETURN"->{if(!ACKS.contains("ACK_PLACED"))return;use(mc,returnTerminal);next("RETURN",20);}
                case "RETURN"->{if(!(mc.player.containerMenu instanceof GalacticTerminalMenu menu))return;require(menu.credit()&&menu.atPlanet(),"Prepaid native return required");press(mc,"travel.legacyoftheforce.return");next("RETURN_CONFIRM",20);}
                case "RETURN_CONFIRM"->{press(mc,"travel.legacyoftheforce.confirm_return");next("HOME",60);}
                case "HOME"->{if(!mc.level.dimension().equals(Level.OVERWORLD))return;frame(mc,"home");phase(mc,"HOME");next("FINISH",160);}
                case "RELOAD_TREE"->{if(!(mc.player.containerMenu instanceof SkillMenu menu))return;require(menu.points()==9&&menu.state(SkillMenu.IDS.indexOf("leap"))==3,"Native second-JVM projection must retain learned power and paid point");frame(mc,"reloaded-tree");mc.player.closeContainer();next("FINISH",20);}
                case "FINISH"->{if(!reload()&&!ACKS.contains("ACK_HOME"))return;phase(mc,"FINISHED");next("PASS",12);}
                case "PASS"->{if(!ACKS.contains("PASS"))return;var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putLong("pid",ProcessHandle.current().pid());proof.putString("mode",mode());proof.putUUID("owner",mc.player.getUUID());proof.putBoolean("passed",true);proof.putBoolean("stoneLevelRefusal",blockDenied);proof.put("frames",frames);proof.put("crafts",crafts);proof.put("Inventory",mc.player.getInventory().save(new ListTag()));
                    AtomicNbtFile.write(mc.gameDirectory.toPath().resolve("validation/solo-adventure-"+mode()+"-client.nbt"),proof,4*1024*1024);LegacyOfTheForce.LOGGER.info("SOLO_ADVENTURE_CLIENT_PASS mode={}",mode());finished=true;mc.stop();}
                default->throw new IllegalStateException("Unknown native solo stage "+stage);
            }
        }catch(Exception failure){
            NativeWalkingDriver.stop(mc);mc.options.keyShift.setDown(false);finished=true;LegacyOfTheForce.LOGGER.error("SOLO_ADVENTURE_CLIENT_FAILED",failure);
            try{var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putString("mode",mode());proof.putString("stage",stage);proof.putString("error",failure.toString());proof.putBoolean("passed",false);proof.put("frames",frames);proof.put("crafts",crafts);AtomicNbtFile.write(mc.gameDirectory.toPath().resolve("validation/solo-adventure-"+mode()+"-failed.nbt"),proof,4*1024*1024);}catch(Exception secondary){LegacyOfTheForce.LOGGER.error("SOLO_ADVENTURE_FAILURE_PROOF_UNAVAILABLE",secondary);}mc.stop();
        }
    }
}
