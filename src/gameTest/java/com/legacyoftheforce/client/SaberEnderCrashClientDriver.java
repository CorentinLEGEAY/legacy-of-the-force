package com.legacyoftheforce.client;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.content.AdventureRoute;
import com.legacyoftheforce.core.operation.AtomicNbtFile;
import com.legacyoftheforce.lightsaber.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.*;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Observes real sockets, one interrupted native click and the recovered native menu. */
@EventBusSubscriber(modid="legacyoftheforce",value=Dist.CLIENT)
public final class SaberEnderCrashClientDriver {
    private static final boolean RECOVER=Boolean.getBoolean("lotf.validation.saberEnderCheckpointRecover");
    private static final boolean DEPOSIT=Boolean.getBoolean("lotf.validation.enderDeposit");
    private static final long START=System.nanoTime();private static final ListTag frames=new ListTag();private static CompoundTag observed;
    private static String task="WAIT",report;private static long ticks,ready;private static int role=-1,stored;private static BlockPos position;private static UUID target;private static boolean sent;private static net.minecraft.network.Connection connection;
    private static String artifact(){return RECOVER?"saberendercheckpointrecover":"saberendercrash";}
    private static void require(boolean value,String why){if(!value)throw new IllegalStateException(why);}
    private static void stage(String next){task=next;ready=ticks+20;}
    @SubscribeEvent public static void message(ClientChatReceivedEvent.System event){if(!Boolean.getBoolean("lotf.validation.adventureSaberEnderCrash"))return;String text=event.getMessage().getString();if(!text.startsWith("LOTF_ENDER_CRASH_"))return;String command=text.substring("LOTF_ENDER_CRASH_".length());if(command.startsWith("OPEN ")){var parts=command.split(" ");position=new BlockPos(Integer.parseInt(parts[1]),Integer.parseInt(parts[2]),Integer.parseInt(parts[3]));target=UUID.fromString(parts[4]);stored=Integer.parseInt(parts[5]);stage("OPEN");}else stage(command);}
    private static boolean target(net.minecraft.world.item.ItemStack stack){var data=stack.get(SaberContent.ASSEMBLY.get());return data!=null&&target.equals(data.tag().getUUID("saberId"));}
    private static CompoundTag image(Minecraft mc,String phase){var tag=new CompoundTag();tag.putString("phase",phase);tag.putUUID("owner",mc.player.getUUID());tag.put("Inventory",mc.player.getInventory().save(new ListTag()));tag.put("menu",SaberMenuState.capture(mc.player));var ender=new ListTag();if(mc.player.containerMenu instanceof ChestMenu menu)for(int i=0;i<27;i++)if(!menu.getSlot(i).getItem().isEmpty()){var item=(CompoundTag)menu.getSlot(i).getItem().save(mc.level.registryAccess());item.putByte("Slot",(byte)i);ender.add(item);}tag.put("EnderItems",ender);return tag;}
    private static void acknowledge(Minecraft mc,String phase){frames.add(image(mc,phase));mc.getConnection().sendCommand("lotf_ender_crash_test "+phase);task="WAIT";}
    private static void finish(Minecraft mc,boolean disconnected)throws java.io.IOException{
        var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putBoolean("deposit",DEPOSIT);proof.putLong("pid",ProcessHandle.current().pid());proof.putInt("role",role);proof.putUUID("owner",observed.getUUID("owner"));proof.putUUID("target",target);proof.put("observed",observed);proof.put("frames",frames);proof.putBoolean("sent",sent);proof.putBoolean("disconnectObserved",disconnected);
        if(!disconnected){proof.put("Inventory",mc.player.getInventory().save(new ListTag()));proof.put("menu",SaberMenuState.capture(mc.player));}else proof.putString("reason",connection.getDisconnectionDetails().reason().getString());
        AtomicNbtFile.write(mc.gameDirectory.toPath().resolve("validation/adventure-"+artifact()+"-client.nbt"),proof,4194304);task="DONE";LegacyOfTheForce.LOGGER.info("ADVENTURE_{}_CLIENT_PASS",artifact().toUpperCase(Locale.ROOT));mc.stop();
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("lotf.validation.adventureSaberEnderCrash")||task.equals("DONE"))return;var mc=Minecraft.getInstance();ticks++;
        try{
            require((System.nanoTime()-START)/1_000_000_000L<360&&!task.equals("FAILED"),"Native Ender interruption/recovery deadline or server failure");
            if(!RECOVER&&observed!=null&&connection!=null&&!connection.isConnected()&&connection.getDisconnectionDetails()!=null){require(role==1||sent,"Only the primary must have sent the native withdrawal");finish(mc,true);return;}
            if(mc.player==null||mc.level==null||mc.getConnection()==null)return;connection=mc.getConnection().getConnection();require(mc.gameDirectory.toPath().toAbsolutePath().normalize().getFileName().toString().startsWith("run-adventure-client-"),"Isolated Ender client required");if(role<0)role=AdventureRoute.NAMES.indexOf(mc.player.getGameProfile().getName());require(role>=0,"Known native actor required");if(ticks<ready)return;
            switch(task){
                case "WAIT"->{}
                case "OPEN"->{if(!mc.level.hasChunkAt(position))return;NativeWalkingDriver.face(mc,Vec3.atCenterOf(position));mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(position),Direction.NORTH,position,false));stage("SCREEN");}
                case "SCREEN"->{if(!(mc.player.containerMenu instanceof ChestMenu menu))return;require(menu.getRowCount()==3&&menu.getCarried().isEmpty()&&(stored==1?target(menu.getSlot(0).getItem()):menu.getContainer().isEmpty()),"Own native Ender content must match recovered source");observed=image(mc,"observed");Screenshot.grab(mc.gameDirectory,"ender-crash-observed.png",mc.getMainRenderTarget(),message->{});mc.getConnection().sendCommand("lotf_ender_crash_test seen");task="WAIT";}
                case "WITHDRAW"->{require(role==0&&observed!=null&&target(mc.player.containerMenu.getSlot(0).getItem()),"Primary native withdrawal only");mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,0,0,ClickType.PICKUP,mc.player);sent=true;if(RECOVER)stage("WITHDRAWN");else task="WAIT";}
                case "WITHDRAWN"->{require(target(mc.player.containerMenu.getCarried()),"Recovered native cursor target required");acknowledge(mc,"withdrawn");}
                case "SELECT"->{require((RECOVER||DEPOSIT)&&role==0,"Owned primary target only");int slot=-1;for(int i=0;i<mc.player.containerMenu.slots.size();i++){var value=mc.player.containerMenu.getSlot(i);if(value.container==mc.player.getInventory()&&target(value.getItem()))slot=i;}require(slot>=0,"Original must already be in native inventory");mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,slot,0,ClickType.PICKUP,mc.player);if(RECOVER){sent=true;stage("STORE");}else stage("SELECTED");}
                case "SELECTED"->{require(DEPOSIT&&!RECOVER&&target(mc.player.containerMenu.getCarried()),"Native cursor projection before arming deposit required");acknowledge(mc,"selected");}
                case "STORE"->{require((RECOVER||DEPOSIT)&&target(mc.player.containerMenu.getCarried()),"Original owned cursor only");mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,0,0,ClickType.PICKUP,mc.player);sent=true;if(RECOVER)stage("STORED");else task="WAIT";}
                case "STORED"->{require(mc.player.containerMenu.getCarried().isEmpty()&&target(mc.player.containerMenu.getSlot(0).getItem()),"Recovered native target must be stored once");acknowledge(mc,"stored");}
                case "CLOSE"->{mc.player.closeContainer();stage("CLOSED");}
                case "CLOSED"->{require(mc.player.containerMenu==mc.player.inventoryMenu,"Native closed recovery menu required");acknowledge(mc,"closed");}
                case "PASS"->{require(RECOVER&&observed!=null,"Native recovery completed");finish(mc,false);}
                default->throw new IllegalStateException("Unknown native Ender task "+task);
            }
        }catch(Exception failure){task="DONE";LegacyOfTheForce.LOGGER.error("ADVENTURE_"+artifact().toUpperCase(Locale.ROOT)+"_CLIENT_FAILED",failure);mc.stop();}
    }
}
