package com.legacyoftheforce.planets;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class GalacticTerminalMenu extends AbstractContainerMenu {
    private final Inventory inventory;
    private final ContainerLevelAccess access;
    private long nextClick;
    private final DataSlot victories = DataSlot.standalone();
    private final DataSlot selected=DataSlot.standalone(),available=DataSlot.standalone();
    private final DataSlot known = DataSlot.standalone(), credit = DataSlot.standalone(), cost = DataSlot.standalone(), status = DataSlot.standalone(), origin = DataSlot.standalone();
    public GalacticTerminalMenu(int id, Inventory inventory) { this(id, inventory, ContainerLevelAccess.NULL); }
    public GalacticTerminalMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(PlanetContent.TERMINAL_MENU.get(), id); this.inventory = inventory; this.access = access;
        addDataSlot(selected);addDataSlot(available);selected.set(PlanetId.from(inventory.player.level().dimension().location()).orElse(PlanetId.ILUM).ordinal());addDataSlot(known); addDataSlot(credit); addDataSlot(cost); addDataSlot(status); addDataSlot(origin); addDataSlot(victories);
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, 9 + row * 9 + col, 79 + col * 18, 145 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 79 + col * 18, 203));
    }
    public boolean known(){return known(selectedPlanet());}
    public boolean known(PlanetId planet){return (known.get()&(1<<planet.ordinal()))!=0;}
    public boolean defeated(PlanetId planet, boolean dark){return known(planet)&&(victories.get()&(1<<(planet.ordinal()*2+(dark?1:0))))!=0;}
    public PlanetId selectedPlanet(){return PlanetId.values()[Math.clamp(selected.get(),0,PlanetId.values().length-1)];}
    public boolean available(){return (available.get()&(1<<selectedPlanet().ordinal()))!=0;}
    public boolean atPlanet(){return origin.get()>=1&&origin.get()<=PlanetId.values().length;}
    public boolean credit() { return credit.get() == 1; }
    public boolean atHome() { return origin.get() == 0; }
    public boolean atIlum() { return origin.get() == 1; }
    public int cost() { return cost.get(); }
    public TravelService.Result status() { return TravelService.Result.values()[Math.clamp(status.get(), 0, TravelService.Result.values().length - 1)]; }
    @Override public void broadcastChanges() {
        if (inventory.player instanceof ServerPlayer actor) {
            int defeated = 0;
            var evidence = com.legacyoftheforce.core.api.AdventureHooks.inspect(actor).rewardedBosses();
            for(var planet:PlanetId.values()) for(boolean dark:new boolean[]{false,true})
                if(evidence.contains(planet.bossId(dark))) defeated |= 1<<(planet.ordinal()*2+(dark?1:0));
            victories.set(defeated);
            var view = actor.getData(PlanetContent.ATLAS.get()).view();
            if (view.isEmpty()) { known.set(0); available.set(0); credit.set(0); cost.set(0); victories.set(0); status.set(TravelService.Result.UNAVAILABLE.ordinal()); }
            else { int mask=0,loaded=0;for(var planet:PlanetId.values()){if(view.get().known(planet))mask|=1<<planet.ordinal();if(actor.server.getLevel(planet.dimension())!=null)loaded|=1<<planet.ordinal();}known.set(mask);available.set(loaded); credit.set(view.get().returnCredit() ? 1 : 0); cost.set(TravelService.outboundCost(view.get())); }
            origin.set(actor.level().dimension().equals(net.minecraft.world.level.Level.OVERWORLD) ? 0 : PlanetId.from(actor.level().dimension().location()).map(planet->planet.ordinal()+1).orElse(7));
        }
        super.broadcastChanges();
    }
    @Override public boolean clickMenuButton(Player player, int button) {
        if (!(player instanceof ServerPlayer actor) || actor.isFakePlayer() || actor.containerMenu != this || inventory.player != actor || !stillValid(actor) || button < 0 || button > 2&&button!=100&&button!=101&&(button<110||button>=110+PlanetId.values().length)) return false;
        long now = actor.server.overworld().getGameTime(); if (now < nextClick) return false; nextClick = now + 10;
        if(button>=110){selected.set(button-110);status.set(TravelService.Result.READY.ordinal());broadcastChanges();return true;}
        if(button==100||button==101){status.set(TravelService.Result.READY.ordinal());selected.set(Math.floorMod(selected.get()+(button==100?1:-1),PlanetId.values().length));broadcastChanges();return true;}
        var result = access.evaluate((world, pos) -> TravelLifecycle.request(actor, pos, button,button==1?PlanetId.from(actor.level().dimension().location()).orElse(selectedPlanet()):selectedPlanet()), TravelService.Result.PERMISSION);
        status.set(result.ordinal()); if (actor.containerMenu == this) broadcastChanges(); return result == TravelService.Result.ARRIVED || result == TravelService.Result.DISCOVERED;
    }
    @Override public boolean stillValid(Player player) {
        return inventory.player == player && player.isAlive() && !player.isSpectator() && access.evaluate((world, pos) -> player.level() == world
                && world.getBlockState(pos).is(PlanetContent.TERMINAL.get()) && player.canInteractWithBlock(pos, 4) && world.mayInteract(player, pos)&&(!(player instanceof ServerPlayer actor)||new com.legacyoftheforce.core.security.VanillaProtectedWorldService().mayUseContainer(actor,actor.serverLevel(),pos)), player.level().isClientSide());
    }
    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (!stillValid(player) || index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        var slot = slots.get(index); if (!slot.hasItem()) return ItemStack.EMPTY; var stack = slot.getItem(); var copy = stack.copy();
        if (!moveItemStackTo(stack, index < 27 ? 27 : 0, index < 27 ? 36 : 27, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged(); slot.onTake(player, stack); return copy;
    }
}
