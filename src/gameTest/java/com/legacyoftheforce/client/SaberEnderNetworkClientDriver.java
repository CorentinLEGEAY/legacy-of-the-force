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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Real Ender menus and native inventory packets, no generated rare item or ownership edit. */
@EventBusSubscriber(modid="legacyoftheforce",value=Dist.CLIENT)
public final class SaberEnderNetworkClientDriver {
    private static final boolean RECOVER=Boolean.getBoolean("lotf.validation.saberEnderRecover");
    private static final long START=System.nanoTime();private static final ListTag FRAMES=new ListTag();
    private static String task="WAIT",report;private static long ticks,ready;private static UUID target;private static BlockPos position;private static int role=-1;private static boolean connected;
    private static String artifact(){return RECOVER?"saberenderrecover":"saberender";}
    private static void require(boolean value,String why){if(!value)throw new IllegalStateException(why);}
    private static UUID identity(ItemStack stack){var data=stack.get(SaberContent.ASSEMBLY.get());return data==null?null:data.tag().getUUID("saberId");}
    private static void stage(String next){task=next;ready=ticks+20;}
    @SubscribeEvent public static void message(ClientChatReceivedEvent.System event){
        if(!Boolean.getBoolean("lotf.validation.adventureSaberEnder"))return;var message=event.getMessage().getString();if(!message.startsWith("LOTF_SABER_ENDER_"))return;
        var command=message.substring("LOTF_SABER_ENDER_".length());
        if(command.startsWith("OPEN ")){var args=command.split(" ");position=new BlockPos(Integer.parseInt(args[1]),Integer.parseInt(args[2]),Integer.parseInt(args[3]));target=UUID.fromString(args[4]);stage("OPEN");}else stage(command);
    }
    private static void click(Minecraft mc,int slot){mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,slot,0,ClickType.PICKUP,mc.player);}
    private static void frame(Minecraft mc,String phase){
        var tag=new CompoundTag();tag.putString("phase",phase);tag.putLong("tick",ticks);tag.put("Inventory",mc.player.getInventory().save(new ListTag()));tag.put("menu",SaberMenuState.capture(mc.player));
        if(mc.player.containerMenu instanceof ChestMenu menu){var items=new ListTag();for(int i=0;i<27;i++)if(!menu.getSlot(i).getItem().isEmpty()){var item=(CompoundTag)menu.getSlot(i).getItem().save(mc.level.registryAccess());item.putByte("Slot",(byte)i);items.add(item);}tag.put("EnderItems",items);tag.putInt("rows",menu.getRowCount());}
        FRAMES.add(tag);Screenshot.grab(mc.gameDirectory,"saber-ender-"+phase+".png",mc.getMainRenderTarget(),message->{});
    }
    private static void acknowledge(Minecraft mc,String phase){frame(mc,phase);mc.getConnection().sendCommand("lotf_saber_ender_test "+phase);task="WAIT";}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("lotf.validation.adventureSaberEnder")||task.equals("DONE"))return;var mc=Minecraft.getInstance();ticks++;
        try{
            require((System.nanoTime()-START)/1_000_000_000L<360,"Native Ender deadline "+task);require(!task.equals("FAILED"),"Native Ender server failed");require(!connected||mc.getConnection()!=null,"Unexpected native disconnect");
            if(mc.player==null||mc.level==null||mc.getConnection()==null)return;connected=true;require(mc.gameDirectory.toPath().toAbsolutePath().normalize().getFileName().toString().startsWith("run-adventure-client-"),"Isolated native profile required");
            if(role<0)role=AdventureRoute.NAMES.indexOf(mc.player.getGameProfile().getName());require(role>=0&&mc.player.isAlive(),"Known living native actor required");if(ticks<ready)return;
            switch(task){
                case "WAIT"->{}
                case "OPEN"->{NativeWalkingDriver.face(mc,Vec3.atCenterOf(position));mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(position),Direction.NORTH,position,false));stage("SCREEN");}
                case "SCREEN"->{if(!(mc.player.containerMenu instanceof ChestMenu menu))return;require(menu.getRowCount()==3&&menu.getCarried().isEmpty(),"Native three-row Ender menu required");acknowledge(mc,"opened");}
                case "SELECT"->{int slot=-1;for(int i=0;i<mc.player.containerMenu.slots.size();i++){var value=mc.player.containerMenu.getSlot(i);if(value.container==mc.player.getInventory()&&target.equals(identity(value.getItem())))slot=i;}require(slot>=0,"Paid target must exist in native inventory");click(mc,slot);stage("SELECTED");}
                case "SELECTED"->{require(target.equals(identity(mc.player.containerMenu.getCarried())),"Server-projected cursor target required");acknowledge(mc,"selected");}
                case "DEPOSIT","STORE"->{require(target.equals(identity(mc.player.containerMenu.getCarried())),"Native cursor target required");report=task.equals("DEPOSIT")?"deposited":"stored";click(mc,0);stage("STORED");}
                case "STORED"->{require(mc.player.containerMenu.getCarried().isEmpty()&&target.equals(identity(mc.player.containerMenu.getSlot(0).getItem())),"One projected stored target, no cursor duplicate");acknowledge(mc,report);}
                case "WITHDRAW"->{require(mc.player.containerMenu.getCarried().isEmpty()&&target.equals(identity(mc.player.containerMenu.getSlot(0).getItem())),"Own projected stored target required");click(mc,0);stage("WITHDRAWN");}
                case "WITHDRAWN"->{require(mc.player.containerMenu.getSlot(0).getItem().isEmpty()&&target.equals(identity(mc.player.containerMenu.getCarried())),"One projected cursor target, no stored duplicate");acknowledge(mc,"withdrawn");}
                case "CLOSE"->{mc.player.closeContainer();stage("CLOSED");}
                case "CLOSED"->{require(mc.player.containerMenu==mc.player.inventoryMenu&&mc.player.getInventory().countItem(SaberContent.SABER.get())==1,"Native close preserves other paid hilt");acknowledge(mc,"closed");}
                case "PASS"->{
                    var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putLong("pid",ProcessHandle.current().pid());proof.putInt("role",role);proof.putUUID("owner",mc.player.getUUID());proof.putUUID("target",target);proof.putBoolean("recovery",RECOVER);proof.put("frames",FRAMES);proof.put("Inventory",mc.player.getInventory().save(new ListTag()));proof.put("menu",SaberMenuState.capture(mc.player));
                    AtomicNbtFile.write(mc.gameDirectory.toPath().resolve("validation/adventure-"+artifact()+"-client.nbt"),proof,4194304);task="DONE";LegacyOfTheForce.LOGGER.info("ADVENTURE_{}_CLIENT_PASS",artifact().toUpperCase(Locale.ROOT));mc.stop();
                }
                default->throw new IllegalStateException("Unknown native Ender task "+task);
            }
        }catch(Exception failure){task="DONE";LegacyOfTheForce.LOGGER.error("ADVENTURE_"+artifact().toUpperCase(Locale.ROOT)+"_CLIENT_FAILED",failure);mc.stop();}
    }
}
