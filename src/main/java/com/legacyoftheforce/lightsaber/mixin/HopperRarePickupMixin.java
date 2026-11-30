package com.legacyoftheforce.lightsaber.mixin;

import com.legacyoftheforce.lightsaber.SaberItemTransfers;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.Hopper;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Block and minecart hoppers share this native item-entity insertion boundary. */
@Mixin(HopperBlockEntity.class)
public abstract class HopperRarePickupMixin {
    @Inject(method="addItem(Lnet/minecraft/world/Container;Lnet/minecraft/world/entity/item/ItemEntity;)Z",at=@At("HEAD"),cancellable=true)
    private static void legacyoftheforce$denyPendingSource(Container destination,ItemEntity item,CallbackInfoReturnable<Boolean> callback){
        if(SaberItemTransfers.relevant(item.getItem())||SaberItemTransfers.worldLocked(item))callback.setReturnValue(false);
    }
    @Inject(method="tryTakeInItemFromSlot",at=@At("HEAD"),cancellable=true)
    private static void legacyoftheforce$keepRareSource(Hopper hopper,Container source,int slot,Direction side,CallbackInfoReturnable<Boolean> callback){if(SaberItemTransfers.relevant(source.getItem(slot)))callback.setReturnValue(false);}
    @WrapOperation(method="ejectItems",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/entity/HopperBlockEntity;getItem(I)Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack legacyoftheforce$skipRareEjection(HopperBlockEntity source,int slot,Operation<ItemStack> original){var stack=original.call(source,slot);return SaberItemTransfers.relevant(stack)?ItemStack.EMPTY:stack;}
}
