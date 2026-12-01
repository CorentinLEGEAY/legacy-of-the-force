package com.legacyoftheforce.client;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.content.*;
import com.legacyoftheforce.core.operation.AtomicNbtFile;
import com.legacyoftheforce.lightsaber.*;
import com.legacyoftheforce.planets.*;
import com.legacyoftheforce.rpg.SkillMenu;
import com.legacyoftheforce.speeder.SpeederGarageMenu;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;

/** Test-only native UI itinerary over the actual paid recovery inventory; screenshots are real framebuffers. */
@EventBusSubscriber(modid="legacyoftheforce",value=Dist.CLIENT)
public final class V1UiGalleryClientDriver {
    private static String stage="START";private static long tick,ready;private static int role,sourceSlot,selected,glass;
    private static ListTag before,readOnly;private static UUID saberId;private static boolean stands,finished,failed;
    private static final ListTag frames=new ListTag();private static int clicks;private static net.minecraft.client.KeyMapping inspectKey;
    @SubscribeEvent public static void feedback(ClientChatReceivedEvent.System event){
        if(!Boolean.getBoolean("lotf.validation.uiCampaign"))return;
        switch(event.getMessage().getString()){case "LOTF_UI_STANDS_READY"->stands=true;case "LOTF_UI_FINISHED"->finished=true;case "LOTF_UI_FAILED"->failed=true;default->{}}
    }
    private static void require(boolean value,String why){if(!value)throw new IllegalStateException("UI "+stage+": "+why);}
    private static void next(String value,int delay){stage=value;ready=tick+delay;}
    private static String label(String key){return Component.translatable(key).getString();}
    private static Button button(Minecraft mc,String key){
        var text=label(key);return mc.screen.children().stream().filter(child->child instanceof Button b&&b.visible&&b.getMessage().getString().equals(text)).map(child->(Button)child).findFirst().orElseThrow(()->new IllegalStateException("Missing native button "+text));
    }
    private static void press(Minecraft mc,String key){var b=button(mc,key);require(b.active,"Button must really be enabled: "+key);b.onPress();}
    private static void exerciseReader(Minecraft mc){
        var pane=mc.screen.children().stream().filter(child->child instanceof ReadOnlyTextPane).map(child->(ReadOnlyTextPane)child).findFirst().orElseThrow(()->new IllegalStateException("Missing actual read-only text pane"));
        var inventory=mc.player.getInventory().save(new ListTag());mc.screen.setFocused(pane);
        require(mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_END,0,0),"Focused reader must consume End");
        int last=pane.offset();require(mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_HOME,0,0)&&pane.offset()==0,"Home must restore the first line");
        require(pane.mouseScrolled(pane.getX()+2,pane.getY()+2,0,-1),"Mouse wheel must reach the native pane");
        if(last>0)require(pane.offset()>0,"Long text must really scroll");
        require(mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_DOWN,0,0),"Focused reader must consume Page Down");
        require(pane.offset()>=0&&pane.offset()<=last,"Reading cannot exceed the actual final line");
        mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_HOME,0,0);
        require(mc.player.getInventory().save(new ListTag()).equals(inventory),"Reading keys cannot move inventory items");
        LegacyOfTheForce.LOGGER.info("V1_UI_READER role={} screen={} lastLine={} inventoryUnchanged=true",role,mc.screen.getClass().getSimpleName(),last);
    }
    private static int playerSlot(AbstractContainerMenu menu,Minecraft mc,int slot){
        for(int i=0;i<menu.slots.size();i++){var value=menu.getSlot(i);if(value.container==mc.player.getInventory()&&value.getContainerSlot()==slot)return i;}
        throw new IllegalStateException("Player slot not in current native menu");
    }
    private static void click(Minecraft mc,int slot,int mouse,ClickType type){mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,slot,mouse,type,mc.player);clicks++;}
    private static void use(Minecraft mc,BlockPos pos){NativeWalkingDriver.face(mc,Vec3.atCenterOf(pos));mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false));}
    private static void frame(Minecraft mc,String name){
        var proof=new CompoundTag();proof.putString("name",name);proof.putLong("tick",tick);proof.putInt("width",mc.getWindow().getWidth());proof.putInt("height",mc.getWindow().getHeight());
        proof.putInt("guiWidth",mc.getWindow().getGuiScaledWidth());proof.putInt("guiHeight",mc.getWindow().getGuiScaledHeight());proof.putString("screen",mc.screen==null?"world":mc.screen.getClass().getName());proof.put("Inventory",mc.player.getInventory().save(new ListTag()));
        if(mc.player.containerMenu instanceof GalacticTerminalMenu menu){proof.putString("planet",menu.selectedPlanet().key());proof.putBoolean("known",menu.known());proof.putInt("cost",menu.cost());}
        if(mc.player.containerMenu instanceof SkillMenu menu){proof.putInt("level",menu.level());proof.putInt("points",menu.points());proof.putInt("alignment",menu.alignment());proof.putBoolean("profileOpening",menu.openProfile());}
        if(mc.player.containerMenu instanceof SaberWorkshopMenu menu)proof.putString("status",menu.status().name());
        if(mc.player.containerMenu instanceof SpeederGarageMenu menu){proof.putDouble("mass",menu.mass());proof.putInt("gridHeight",menu.gridHeight());}
        frames.add(proof);Screenshot.grab(mc.gameDirectory,"v1-ui-"+name+".png",mc.getMainRenderTarget(),message->{});
        LegacyOfTheForce.LOGGER.info("V1_UI_FRAME role={} name={}",role,name);
    }
    private static EquipmentDisplayEntity display(Minecraft mc,int at){var entity=mc.level.getBlockEntity(V1UiValidation.stand(at));return entity instanceof EquipmentDisplayEntity value?value:null;}
    public static boolean step(Minecraft mc)throws Exception{
        tick++;require(!failed,"Server rejected the UI evidence");if(tick<ready)return false;
        if(stage.equals("START")){next("INIT",600);return false;}
        if(stage.equals("INIT")){
            role=AdventureRoute.NAMES.indexOf(mc.player.getGameProfile().getName());require(role>=0,"Original actor required");
            before=mc.player.getInventory().save(new ListTag());selected=mc.player.getInventory().selected;sourceSlot=-1;glass=-1;
            for(int i=0;i<36;i++){var stack=mc.player.getInventory().getItem(i);if(stack.is(SaberContent.SABER.get())){require(sourceSlot<0,"One paid saber required");sourceSlot=i;saberId=stack.get(SaberContent.ASSEMBLY.get()).tag().getUUID("saberId");}if(stack.is(Items.GLASS))glass=i;}
            require(sourceSlot>=0&&sourceSlot!=8&&glass>=0&&mc.player.getInventory().getItem(glass).getCount()>=2,"Stopped paid route must supply its saber and glass");
            mc.options.setCameraType(CameraType.FIRST_PERSON);mc.setScreen(new InventoryScreen(mc.player));click(mc,playerSlot(mc.player.inventoryMenu,mc,sourceSlot),8,ClickType.SWAP);next("WORLD",12);
        }else if(stage.equals("WORLD")){
            require(mc.player.getInventory().getItem(8).is(SaberContent.SABER.get()),"Native swap must put the original saber in hand");mc.player.closeContainer();mc.player.getInventory().selected=8;
            readOnly=mc.player.getInventory().save(new ListTag());next("GUARD",16);
        }else if(stage.equals("GUARD")){frame(mc,"saber-world");mc.getConnection().sendCommand("lotf saber guard");next("GUARD_FRAME",2);
        }else if(stage.equals("GUARD_FRAME")){frame(mc,"saber-guard-early");next("GUARD_LATE",3);
        }else if(stage.equals("GUARD_LATE")){frame(mc,"saber-guard-late");mc.getConnection().sendCommand("lotf profile menu");next("PROFILE",16);
        }else if(stage.equals("PROFILE")){
            if(!(mc.screen instanceof SkillScreen)||!(mc.player.containerMenu instanceof SkillMenu menu)||!menu.openProfile())return false;
            button(mc,"profile.legacyoftheforce.journal");exerciseReader(mc);frame(mc,"profile");press(mc,"profile.legacyoftheforce.journal");next("JOURNAL",16);
        }else if(stage.equals("JOURNAL")){if(!(mc.screen instanceof QuestJournalScreen))return false;exerciseReader(mc);frame(mc,"journal");mc.player.closeContainer();mc.getConnection().sendCommand("lotf skill menu");next("TREE",16);
        }else if(stage.equals("TREE")){if(!(mc.screen instanceof SkillScreen))return false;frame(mc,"tree");press(mc,"power.legacyoftheforce.show_practice");next("PRACTICE",12);
        }else if(stage.equals("PRACTICE")){frame(mc,"practice");mc.player.closeContainer();use(mc,AdventureRoute.workshop(role));next("WORKSHOP",16);
        }else if(stage.equals("WORKSHOP")){
            if(!(mc.screen instanceof SaberWorkshopScreen)||!(mc.player.containerMenu instanceof SaberWorkshopMenu))return false;
            require(!button(mc,"workshop.legacyoftheforce.assemble").active,"Missing materials must disable the actual assembly widget");frame(mc,"workshop-disabled");
            // Deliberately separate malformed intention coverage from the disabled widget.
            mc.gameMode.handleInventoryButtonClick(mc.player.containerMenu.containerId,0);next("REFUSAL",16);
        }else if(stage.equals("REFUSAL")){
            require(((SaberWorkshopMenu)mc.player.containerMenu).status()==SaberWorkshopMenu.Status.MISSING,"Server must independently reject a missing-parts intention");frame(mc,"workshop-refusal");press(mc,"preview.legacyoftheforce.open");next("SABER_PREVIEW",12);
        }else if(stage.equals("SABER_PREVIEW")){
            var screen=(ResponsiveContainerScreen<?>)mc.screen;require(screen.previewOpen(),"Actual orbital preview required");screen.keyPressed(262,0,0);next("SABER_FRAME",12);
        }else if(stage.equals("SABER_FRAME")){
            frame(mc,"saber-orbit");((ResponsiveContainerScreen<?>)mc.screen).keyPressed(256,0,0);require(mc.player.getInventory().save(new ListTag()).equals(readOnly),"Read-only menus and rejected craft cannot change any inventory component");mc.player.closeContainer();use(mc,V1UiValidation.stand(role));next("STAND",16);
        }else if(stage.equals("STAND")){
            if(!(mc.player.containerMenu instanceof ChestMenu)||mc.screen==null)return false;
            require(display(mc,role)!=null,"Real world stand required");click(mc,playerSlot(mc.player.containerMenu,mc,8),0,ClickType.PICKUP);next("DEPOSIT",6);
        }else if(stage.equals("DEPOSIT")){click(mc,0,0,ClickType.PICKUP);next("GLASS_PICK",6);
        }else if(stage.equals("GLASS_PICK")){click(mc,playerSlot(mc.player.containerMenu,mc,glass),0,ClickType.PICKUP);next("GLASS_STORE",6);
        }else if(stage.equals("GLASS_STORE")){click(mc,26,1,ClickType.PICKUP);next("GLASS_RETURN",6);
        }else if(stage.equals("GLASS_RETURN")){click(mc,playerSlot(mc.player.containerMenu,mc,glass),0,ClickType.PICKUP);next("DISPLAYED",12);
        }else if(stage.equals("DISPLAYED")){
            require(mc.player.containerMenu.getCarried().isEmpty(),"Both deposits must clear the cursor");frame(mc,"stand-menu");mc.player.closeContainer();mc.getConnection().sendCommand("lotf_ui_gallery displayed");next("PEER",12);
        }else if(stage.equals("PEER")){
            if(!stands)return false;var own=display(mc,role);var peer=display(mc,1-role);if(own==null||peer==null||own.presentation().isEmpty()||peer.presentation().isEmpty())return false;
            require(own.presentation().get(SaberContent.ASSEMBLY.get()).tag().getUUID("saberId").equals(saberId),"Own public preview must be the deposited identity");
            require(own.isEmpty()&&peer.isEmpty(),"World preview packets cannot populate client storage slots, including the actual private glass stack");
            NativeWalkingDriver.face(mc,Vec3.atCenterOf(V1UiValidation.stand(role)).add(0,.3,0));next("STAND_FRAME",16);
        }else if(stage.equals("STAND_FRAME")){
            frame(mc,"stand-world");mc.getWindow().setTitle("Legacy of the Force - UI focus "+AdventureRoute.NAMES.get(role));LegacyOfTheForce.LOGGER.info("V1_UI_FOCUS_REQUEST role={}",role);next("FOCUS",0);
        }else if(stage.equals("FOCUS")){
            if(!mc.isWindowActive())return false;
            inspectKey=Arrays.stream(mc.options.keyMappings).filter(key->key.getName().equals("key.legacyoftheforce.force_inspect")).findFirst().orElseThrow();inspectKey.setDown(true);next("FORCE",24);
        }else if(stage.equals("FORCE")){
            if(!mc.isWindowActive()){inspectKey.setDown(false);next("FOCUS",0);return false;}frame(mc,"force-inspection");inspectKey.setDown(false);use(mc,V1UiValidation.stand(role));next("WITHDRAW",16);
        }else if(stage.equals("WITHDRAW")){if(!(mc.player.containerMenu instanceof ChestMenu))return false;click(mc,0,0,ClickType.PICKUP);next("SABER_RETURN",6);
        }else if(stage.equals("SABER_RETURN")){click(mc,playerSlot(mc.player.containerMenu,mc,8),0,ClickType.PICKUP);next("PRIVATE_WITHDRAW",6);
        }else if(stage.equals("PRIVATE_WITHDRAW")){click(mc,26,0,ClickType.PICKUP);next("PRIVATE_RETURN",6);
        }else if(stage.equals("PRIVATE_RETURN")){click(mc,playerSlot(mc.player.containerMenu,mc,glass),0,ClickType.PICKUP);next("RESTORE",12);
        }else if(stage.equals("RESTORE")){
            require(mc.player.containerMenu.getCarried().isEmpty(),"Withdrawal must clear the cursor");mc.player.closeContainer();mc.setScreen(new InventoryScreen(mc.player));click(mc,playerSlot(mc.player.inventoryMenu,mc,sourceSlot),8,ClickType.SWAP);next("GARAGE_OPEN",12);
        }else if(stage.equals("GARAGE_OPEN")){
            mc.player.closeContainer();mc.player.getInventory().selected=selected;require(mc.player.getInventory().save(new ListTag()).equals(before),"Native swaps and storage round trip must restore every original slot/component");use(mc,AdventureRoute.garage(role));next("GARAGE",16);
        }else if(stage.equals("GARAGE")){
            if(!(mc.screen instanceof SpeederGarageScreen)||!(mc.player.containerMenu instanceof SpeederGarageMenu))return false;frame(mc,"garage");press(mc,"preview.legacyoftheforce.open");next("GARAGE_FRAME",12);
        }else if(stage.equals("GARAGE_FRAME")){require(((ResponsiveContainerScreen<?>)mc.screen).previewOpen(),"Real vehicle preview must open");frame(mc,"garage-orbit");((ResponsiveContainerScreen<?>)mc.screen).keyPressed(256,0,0);mc.player.closeContainer();use(mc,AdventureRoute.terminal(role));next("MAP",16);
        }else if(stage.equals("MAP")){
            if(!(mc.screen instanceof GalacticTerminalScreen)||!(mc.player.containerMenu instanceof GalacticTerminalMenu menu))return false;
            require(menu.known()&&menu.selectedPlanet()==PlanetId.ILUM,"Recovered atlas must retain the actual Ilum discovery");frame(mc,"map-known");press(mc,"travel.legacyoftheforce.depart");require(button(mc,"travel.legacyoftheforce.confirm").active,"First travel click must only arm a confirmation");
            var name=label("travel.legacyoftheforce.planet_jedha");var target=mc.screen.children().stream().filter(child->child instanceof Button b&&b.active&&b.visible&&b.getMessage().getString().contains(name)).map(child->(Button)child).findFirst().orElseThrow();target.onPress();next("UNKNOWN",16);
        }else if(stage.equals("UNKNOWN")){
            var menu=(GalacticTerminalMenu)mc.player.containerMenu;require(menu.selectedPlanet()==PlanetId.JEDHA&&!menu.known()&&!button(mc,"travel.legacyoftheforce.depart").active,"Selection must cancel confirmation and keep unknown destinations locked");frame(mc,"map-unknown");mc.player.closeContainer();mc.getConnection().sendCommand("lotf_ui_gallery finished");next("FINISH",12);
        }else if(stage.equals("FINISH")){
            if(!finished)return false;require(mc.player.getInventory().save(new ListTag()).equals(before),"No interface or inspection may leave a stock delta");
            var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putLong("pid",ProcessHandle.current().pid());proof.putInt("role",role);proof.putUUID("owner",mc.player.getUUID());proof.put("before",before);proof.put("Inventory",mc.player.getInventory().save(new ListTag()));proof.put("frames",frames);proof.putInt("nativeClicks",clicks);proof.putString("language",mc.getLanguageManager().getSelected());
            AtomicNbtFile.write(mc.gameDirectory.toPath().resolve("validation/v1-ui-client.nbt"),proof,4194304);LegacyOfTheForce.LOGGER.info("V1_UI_CLIENT_PASS role={}",role);next("DONE",0);return true;
        }
        return stage.equals("DONE");
    }
}
