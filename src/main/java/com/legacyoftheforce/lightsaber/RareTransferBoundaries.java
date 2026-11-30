package com.legacyoftheforce.lightsaber;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.*;

/** Unknown custody or transformation is not an implicit authorization to move a unique item. */
public final class RareTransferBoundaries {
    static boolean rejectClick(ServerPlayer actor,AbstractContainerMenu menu,int slot,int button,ClickType type){
        boolean cursor=SaberItemTransfers.relevant(menu.getCarried());
        boolean selected=slot>=0&&slot<menu.slots.size()&&SaberItemTransfers.relevant(menu.getSlot(slot).getItem());
        if(type==ClickType.CLONE&&selected){reject(actor,menu);return true;}
        if(SaberMenuState.playerOnlyMenu(actor,menu)||RareEnderStorage.owned(actor,menu)||!SaberStorageImages.endpoints(menu).isEmpty())return false;
        boolean swap=type==ClickType.SWAP&&(button>=0&&button<9||button==40)&&SaberItemTransfers.relevant(actor.getInventory().getItem(button));
        if(cursor||selected||swap){reject(actor,menu);return true;}return false;
    }
    private static void reject(ServerPlayer actor,AbstractContainerMenu menu){actor.displayClientMessage(Component.translatable("saber.legacyoftheforce.manual_transfer"),true);menu.broadcastFullState();actor.inventoryMenu.broadcastFullState();}
    @net.neoforged.bus.api.SubscribeEvent
    public void interact(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract event){if(protectDisplay(event,event.getTarget())){event.setCanceled(true);event.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);}}
    @net.neoforged.bus.api.SubscribeEvent
    public void interactSpecific(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific event){if(protectDisplay(event,event.getTarget())){event.setCanceled(true);event.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);}}
    private static boolean protectDisplay(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent event,net.minecraft.world.entity.Entity target){
        if(event.getEntity() instanceof ServerPlayer actor&&(target instanceof net.minecraft.world.entity.decoration.ItemFrame||target instanceof net.minecraft.world.entity.decoration.ArmorStand||target instanceof net.minecraft.world.entity.animal.allay.Allay)&&SaberItemTransfers.relevant(actor.getItemInHand(event.getHand()))){reject(actor,actor.containerMenu);return true;}return false;
    }
    public RareTransferBoundaries(){}
}
