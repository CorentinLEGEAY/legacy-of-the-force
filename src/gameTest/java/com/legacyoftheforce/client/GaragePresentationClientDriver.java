package com.legacyoftheforce.client;

import com.legacyoftheforce.content.AdventureRoute;
import com.legacyoftheforce.core.operation.AtomicNbtFile;
import com.legacyoftheforce.speeder.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.phys.*;

/** Drives the real garage UI after a successful recovery; never grants a plan or modifies server state. */
final class GaragePresentationClientDriver {
    private static String stage="SELECT";private static long ready,ticks;private static int grid;
    private static SpeederGarageScreen screen;private static SpeederGarageMenu menu;
    private static ListTag inventory;private static double scale;private static float yaw,pitch,zoom;
    private static final ListTag frames=new ListTag();private static boolean before,after,failed;
    private static final ListTag layerChecks=new ListTag();
    static void feedback(String message){if(message.equals("LOTF_GARAGE_BEFORE"))before=true;if(message.equals("LOTF_GARAGE_AFTER"))after=true;if(message.equals("LOTF_GARAGE_FAILED"))failed=true;}
    private static void require(boolean value,String why){if(!value)throw new IllegalStateException(why);}
    private static void next(String value,int delay){stage=value;ready=ticks+delay;}
    private static String name(int role){return "Aurore "+(role+1)+" — Éclaireur";}
    private static void button(Minecraft mc,String key){
        String label=key.equals("grid")?"↗":Component.translatable(key).getString();
        var target=mc.screen.children().stream().filter(child->child instanceof Button b&&b.active&&b.visible&&b.getMessage().getString().equals(label)).map(child->(Button)child).findFirst().orElseThrow();target.onPress();
    }
    private static void open(Minecraft mc,int role){var pos=AdventureRoute.garage(role);NativeWalkingDriver.face(mc,Vec3.atCenterOf(pos));mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(pos),net.minecraft.core.Direction.NORTH,pos,false));}
    private static void cycleLayers(Minecraft mc){
        String initial=Component.translatable("speeder.legacyoftheforce.layer",1,menu.gridHeight()).getString();
        var target=screen.children().stream().filter(child->child instanceof Button b&&b.active&&b.visible&&b.getMessage().getString().equals(initial)).map(child->(Button)child).findFirst().orElseThrow();
        var labels=new ListTag();
        for(int layer=1;layer<=menu.gridHeight();layer++){
            String expected=Component.translatable("speeder.legacyoftheforce.layer",layer,menu.gridHeight()).getString();
            require(target.getMessage().getString().equals(expected),"Native layer label must expose actual grid height");labels.add(StringTag.valueOf(expected));target.onPress();
        }
        require(target.getMessage().getString().equals(initial),"Full layer cycle must return to first layer");layerChecks.add(labels);
    }
    private static void unchanged(Minecraft mc){
        require(mc.screen==screen&&mc.player.containerMenu==menu&&screen.layoutScale()==scale,"Garage preview must preserve screen, menu and scale");
        require(mc.player.getInventory().save(new ListTag()).equals(inventory),"Draft/camera operations must not change paid inventory");
        for(var child:screen.children())if(child instanceof AbstractWidget w&&w.visible)require(w.getX()>=0&&w.getY()>=0&&w.getX()+w.getWidth()<=screen.layoutWidth()&&w.getY()+w.getHeight()<=screen.layoutHeight(),"Garage controls outside logical viewport");
    }
    private static void frame(Minecraft mc,String phase){
        var tag=new CompoundTag();tag.putString("phase",phase);tag.putInt("grid",grid);tag.putIntArray("size",new int[]{menu.gridWidth(),menu.gridHeight(),menu.gridDepth()});
        tag.putFloat("yaw",screen.viewYaw);tag.putFloat("pitch",screen.viewPitch);tag.putFloat("zoom",screen.viewZoom);tag.putDouble("scale",screen.layoutScale());tag.putBoolean("preview",screen.previewOpen());
        tag.putString("draftName",menu.draftName());tag.putString("status",menu.status().name());tag.putInt("menuId",menu.containerId);tag.putBoolean("centerReady",menu.previewCenterReady());
        tag.putFloat("centerX",menu.previewCenterX());tag.putFloat("centerY",menu.previewCenterY());tag.putFloat("centerZ",menu.previewCenterZ());
        var cells=new ListTag();
        for(int y=0;y<menu.gridHeight();y++)for(int z=0;z<menu.gridDepth();z++)for(int x=0;x<menu.gridWidth();x++)if(menu.gridModuleAt(x,y,z)>=0){var c=new CompoundTag();c.putIntArray("at",new int[]{x,y,z});c.putInt("part",menu.gridModuleAt(x,y,z));c.putInt("rotation",menu.gridRotationAt(x,y,z));c.putBoolean("thrust",menu.gridHasThrust(x,y,z));cells.add(c);}
        tag.put("cells",cells);tag.put("Inventory",mc.player.getInventory().save(new ListTag()));frames.add(tag);
        Screenshot.grab(mc.gameDirectory,"garage-"+grid+"-"+phase+".png",mc.getMainRenderTarget(),message->{});
    }
    static boolean step(Minecraft mc,int role,long tick)throws Exception{
        require(!failed,"Native garage observation failed");ticks=tick;if(ticks<ready)return false;
        switch(stage){
            case "SELECT"->{
                require(mc.screen==null,"Recovery must close its workshop before garage");int slot=-1;
                for(int i=0;i<mc.player.inventoryMenu.slots.size();i++){var s=mc.player.inventoryMenu.getSlot(i);if(s.container==mc.player.getInventory()&&s.getItem().is(SpeederContent.BLUEPRINT_ITEM.get()))slot=i;}
                require(slot>=0,"Previously crafted plan required");mc.gameMode.handleInventoryMouseClick(0,slot,8,ClickType.SWAP,mc.player);mc.player.getInventory().selected=8;next("OPEN",18);
            }
            case "OPEN"->{open(mc,role);next("BASELINE",20);}
            case "BASELINE"->{
                if(!(mc.screen instanceof SpeederGarageScreen current)||!(mc.player.containerMenu instanceof SpeederGarageMenu currentMenu))return false;
                screen=current;menu=currentMenu;inventory=mc.player.getInventory().save(new ListTag());scale=screen.layoutScale();
                require(!menu.diagnostic()&&menu.gridWidth()==5&&menu.previewCenterReady(),"Original valid small plan must project server mass center");
                cycleLayers(mc);
                mc.getToasts().clear();mc.getConnection().sendCommand("lotf_garage_presentation_test before");next("OBSERVED",12);
            }
            case "OBSERVED"->{if(!before)return false;unchanged(mc);next("PREVIEW",8);}
            case "PREVIEW"->{unchanged(mc);yaw=screen.viewYaw;pitch=screen.viewPitch;zoom=screen.viewZoom;button(mc,"preview.legacyoftheforce.open");require(screen.previewOpen(),"Real garage preview button must open");next("ORBIT",12);}
            case "ORBIT"->{
                unchanged(mc);frame(mc,"open");double x=mc.getWindow().getGuiScaledWidth()/2d,y=mc.getWindow().getGuiScaledHeight()/2d;
                require(screen.mouseClicked(x,y,0),"Preview click must be consumed");screen.keyPressed(262,0,0);screen.mouseScrolled(x,y,0,1);screen.mouseDragged(x,y,0,15,8);screen.mouseReleased(x,y,0);
                require(screen.viewYaw!=yaw&&screen.viewPitch!=pitch&&screen.viewZoom>zoom,"Keyboard/drag/wheel must change garage camera");next("MOVED",12);
            }
            case "MOVED"->{unchanged(mc);frame(mc,"motion");screen.keyPressed(256,0,0);require(!screen.previewOpen(),"Escape handler must return to same garage");next("BACK",12);}
            case "BACK"->{
                unchanged(mc);frame(mc,"back");if(grid<2){button(mc,"grid");grid++;next("GRID",14);}else{button(mc,"grid");grid=0;next("NAME",14);}
            }
            case "GRID"->{require(menu.gridWidth()==(grid==1?9:12),"Server must project next real grid size");require(menu.previewCenterReady(),"Changing grid must preserve valid module projection");cycleLayers(mc);next("PREVIEW",6);}
            case "NAME"->{
                unchanged(mc);require(menu.gridWidth()==5,"Restore original grid before naming");
                var box=screen.children().stream().filter(child->child instanceof EditBox).map(child->(EditBox)child).findFirst().orElseThrow();
                require(box.visible&&box.active,"Real name field must be available");box.setValue("");screen.setFocused(box);box.setFocused(true);
                for(char letter:name(role).toCharArray())require(box.charTyped(letter,0),"Actual EditBox must accept name character");
                button(mc,"speeder.legacyoftheforce.name_apply");next("NAMED",16);
            }
            case "NAMED"->{
                unchanged(mc);require(menu.status()==SpeederGarageMenu.Status.NAME_CHANGED&&menu.draftName().equals(name(role)),"Server must accept UI name");frame(mc,"named");
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(new BlueprintNameRequest(menu.containerId,new java.util.UUID(0,0),999,"Stale session"));next("STALE",16);
            }
            case "STALE"->{unchanged(mc);require(menu.draftName().equals(name(role))&&menu.status()==SpeederGarageMenu.Status.NAME_CHANGED,"Wrong session packet must be ignored");frame(mc,"stale-refused");button(mc,"speeder.legacyoftheforce.save_short");next("SAVED",18);}
            case "SAVED"->{require(menu.status()==SpeederGarageMenu.Status.SAVED,"Native save button must persist same plan");frame(mc,"saved");mc.player.closeContainer();next("REOPEN",16);}
            case "REOPEN"->{open(mc,role);next("RELOADED",20);}
            case "RELOADED"->{
                if(!(mc.screen instanceof SpeederGarageScreen current)||!(mc.player.containerMenu instanceof SpeederGarageMenu currentMenu))return false;
                screen=current;menu=currentMenu;require(menu.draftName().equals(name(role))&&menu.gridWidth()==5&&menu.previewCenterReady(),"Reopened garage must read saved name and original modules");frame(mc,"reloaded");mc.getConnection().sendCommand("lotf_garage_presentation_test after");next("DONE",12);
            }
            case "DONE"->{
                if(!after)return false;var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putLong("pid",ProcessHandle.current().pid());proof.putUUID("owner",mc.player.getUUID());proof.put("frames",frames);proof.putInt("guiWidth",mc.getWindow().getGuiScaledWidth());proof.putInt("guiHeight",mc.getWindow().getGuiScaledHeight());proof.putString("name",name(role));proof.put("Inventory",mc.player.getInventory().save(new ListTag()));
                proof.put("layerChecks",layerChecks);AtomicNbtFile.write(mc.gameDirectory.toPath().resolve("validation/garage-client.nbt"),proof,4194304);mc.player.closeContainer();return true;
            }
            default->throw new IllegalStateException("Unknown garage stage "+stage);
        }return false;
    }
}
