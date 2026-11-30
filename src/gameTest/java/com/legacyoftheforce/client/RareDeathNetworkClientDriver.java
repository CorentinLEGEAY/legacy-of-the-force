package com.legacyoftheforce.client;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.content.AdventureRoute;
import com.legacyoftheforce.core.operation.AtomicNbtFile;
import com.legacyoftheforce.lightsaber.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Native cursor clicks, death-screen buttons and walking pickup; no synthetic health or position. */
@EventBusSubscriber(modid="legacyoftheforce",value=Dist.CLIENT)
public final class RareDeathNetworkClientDriver {
    private static final long START=System.nanoTime();private static final ListTag FRAMES=new ListTag(),peerDeaths=new ListTag();
    private static String task="WAIT";private static long ticks,ready,respawnAt,respawnCaptureAt;private static int role=-1,deaths,respawns;private static boolean connected,requested,peerWasDead;private static DeathScreen deathScreen;
    private static void require(boolean value,String why){if(!value)throw new IllegalStateException(why);}
    private static void stage(String next){task=next;ready=ticks+20;}
    @SubscribeEvent public static void message(ClientChatReceivedEvent.System event){if(!Boolean.getBoolean("lotf.validation.adventureRareDeath"))return;String text=event.getMessage().getString();if(text.startsWith("LOTF_RARE_DEATH_")){NativeWalkingDriver.stop(Minecraft.getInstance());stage(text.substring("LOTF_RARE_DEATH_".length()));}}
    private static void frame(Minecraft mc,String phase){var tag=new CompoundTag();tag.putString("phase",phase);tag.putString("screen",mc.screen==null?"none":mc.screen.getClass().getSimpleName());tag.putLong("tick",ticks);tag.put("Inventory",mc.player.getInventory().save(new ListTag()));tag.put("menu",SaberMenuState.capture(mc.player));FRAMES.add(tag);Screenshot.grab(mc.gameDirectory,"rare-death-"+deaths+"-"+phase+".png",mc.getMainRenderTarget(),message->{});}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("lotf.validation.adventureRareDeath")||task.equals("DONE"))return;var mc=Minecraft.getInstance();ticks++;
        try{
            require((System.nanoTime()-START)/1_000_000_000L<420,"Native death deadline "+task);require(!task.equals("FAILED"),"Native death server failed");require(!connected||mc.getConnection()!=null,"Native death connection lost");
            if(mc.player==null||mc.level==null||mc.getConnection()==null)return;connected=true;require(mc.gameDirectory.toPath().toAbsolutePath().normalize().getFileName().toString().startsWith("run-adventure-client-"),"Isolated native profile required");
            if(role<0)role=AdventureRoute.NAMES.indexOf(mc.player.getGameProfile().getName());require(role>=0,"Known death actor required");
            if(role==1){
                var primary=mc.level.players().stream().filter(player->player.getGameProfile().getName().equals(AdventureRoute.NAMES.get(0))).findFirst().orElse(null);
                boolean nowDead=primary!=null&&primary.getHealth()<=0;
                if(nowDead&&!peerWasDead){var seen=new CompoundTag();seen.putUUID("owner",primary.getUUID());seen.putInt("entityId",primary.getId());seen.putFloat("Health",primary.getHealth());seen.putLong("tick",ticks);peerDeaths.add(seen);}peerWasDead=nowDead;
            }
            if(mc.screen instanceof DeathScreen screen){
                require(role==0,"Peer must never die");if(screen!=deathScreen){deathScreen=screen;deaths++;requested=false;respawnAt=ticks+30;mc.getToasts().clear();}
                if(ticks<respawnAt||requested)return;var label=Component.translatable("deathScreen.respawn").getString();var button=screen.children().stream().filter(child->child instanceof Button b&&b.active&&b.getMessage().getString().equals(label)).map(child->(Button)child).findFirst();if(button.isEmpty())return;frame(mc,"death-screen");button.get().onPress();requested=true;respawns++;return;
            }
            if(requested&&mc.player.isAlive()&&mc.screen==null){if(respawnCaptureAt==0)respawnCaptureAt=ticks+12;if(ticks<respawnCaptureAt)return;respawnCaptureAt=0;requested=false;frame(mc,"respawned");mc.getConnection().sendCommand("lotf_rare_death_test respawned");task="WAIT";return;}
            if(ticks<ready)return;
            switch(task){
                case "WAIT","DIE","STOP","WATCH"->{}
                case "SELECT"->{require(role==0&&mc.player.isAlive(),"Living primary must select real personal cursor");mc.setScreen(new InventoryScreen(mc.player));int slot=-1;for(int i=0;i<mc.player.inventoryMenu.slots.size();i++){var value=mc.player.inventoryMenu.getSlot(i);if(value.container==mc.player.getInventory()&&value.getItem().is(SaberContent.SABER.get()))slot=i;}require(slot>=0&&mc.player.inventoryMenu.getCarried().isEmpty(),"One saved hilt and empty personal cursor required");mc.gameMode.handleInventoryMouseClick(0,slot,0,ClickType.PICKUP,mc.player);stage("CURSOR");}
                case "CURSOR"->{require(mc.player.inventoryMenu.getCarried().is(SaberContent.SABER.get()),"Server-projected rare personal cursor required");frame(mc,"cursor");mc.getConnection().sendCommand("lotf_rare_death_test cursor");task="WAIT";}
                case "COLLECT"->{
                    require(role==0&&mc.player.isAlive()&&mc.screen==null,"Native living walker required");
                    ItemEntity nearest=null;for(var item:mc.level.getEntitiesOfClass(ItemEntity.class,mc.player.getBoundingBox().inflate(12)))if(nearest==null||mc.player.distanceToSqr(item)<mc.player.distanceToSqr(nearest))nearest=item;
                    NativeWalkingDriver.stop(mc);if(nearest!=null){require(nearest.position().distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(AdventureRoute.camp(0)))<100,"Death item outside bounded platform route");NativeWalkingDriver.face(mc,nearest.position());var delta=nearest.position().subtract(mc.player.position());mc.options.keyUp.setDown(delta.x*delta.x+delta.z*delta.z>.25);mc.options.keyJump.setDown(mc.player.horizontalCollision&&mc.player.onGround());}
                }
                case "CURSOR_RETURN"->{
                    require(role==0,"Primary retained cursor required");mc.setScreen(new InventoryScreen(mc.player));require(mc.player.inventoryMenu.getCarried().is(SaberContent.SABER.get()),"Native respawn must release original retained cursor");int empty=-1;for(int i=0;i<mc.player.inventoryMenu.slots.size();i++){var slot=mc.player.inventoryMenu.getSlot(i);if(slot.container==mc.player.getInventory()&&slot.getItem().isEmpty())empty=i;}require(empty>=0,"A native inventory slot must accept retained cursor");mc.gameMode.handleInventoryMouseClick(0,empty,0,ClickType.PICKUP,mc.player);stage("RETURNED");
                }
                case "RETURNED"->{require(mc.player.inventoryMenu.getCarried().isEmpty(),"Retained cursor must be consumed once by real click");frame(mc,"returned");mc.player.closeContainer();mc.getConnection().sendCommand("lotf_rare_death_test returned");task="WAIT";}
                case "PASS"->{
                    NativeWalkingDriver.stop(mc);require(role==0?deaths==2&&respawns==2:deaths==0&&peerDeaths.size()==2,"Native primary/peer must observe both actual deaths; local="+deaths+" requests="+respawns+" remote="+peerDeaths.size());
                    var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putLong("pid",ProcessHandle.current().pid());proof.putInt("role",role);proof.putUUID("owner",mc.player.getUUID());proof.putInt("deaths",deaths);proof.putInt("respawnRequests",respawns);proof.put("peerDeaths",peerDeaths);proof.put("frames",FRAMES);proof.put("Inventory",mc.player.getInventory().save(new ListTag()));proof.put("menu",SaberMenuState.capture(mc.player));AtomicNbtFile.write(mc.gameDirectory.toPath().resolve("validation/adventure-raredeath-client.nbt"),proof,4194304);task="DONE";LegacyOfTheForce.LOGGER.info("ADVENTURE_RAREDEATH_CLIENT_PASS");mc.stop();
                }
                default->throw new IllegalStateException("Unknown native death stage "+task);
            }
        }catch(Exception failure){NativeWalkingDriver.stop(mc);try{var proof=new CompoundTag();proof.putString("task",task);proof.putString("error",failure.toString());proof.put("peerDeaths",peerDeaths);proof.put("frames",FRAMES);AtomicNbtFile.write(mc.gameDirectory.toPath().resolve("validation/rare-death-client-failed.nbt"),proof,4194304);}catch(Exception writing){failure.addSuppressed(writing);}task="DONE";LegacyOfTheForce.LOGGER.error("ADVENTURE_RAREDEATH_CLIENT_FAILED",failure);mc.stop();}
    }
}
