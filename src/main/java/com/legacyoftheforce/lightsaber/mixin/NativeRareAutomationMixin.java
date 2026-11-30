package com.legacyoftheforce.lightsaber.mixin;
import com.legacyoftheforce.lightsaber.SaberItemTransfers;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.VanillaInventoryCodeHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
/** Filter before native hooks remove a source, including destinations supplied by another mod. */
@Mixin(VanillaInventoryCodeHooks.class)
public abstract class NativeRareAutomationMixin {
    @WrapOperation(method="lambda$insertHook$2",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/entity/HopperBlockEntity;getItem(I)Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack legacyoftheforce$skipRareSource(HopperBlockEntity source,int slot,Operation<ItemStack> original){var stack=original.call(source,slot);return SaberItemTransfers.relevant(stack)?ItemStack.EMPTY:stack;}
    @WrapOperation(method="lambda$extractHook$0",at=@At(value="INVOKE",target="Lnet/neoforged/neoforge/items/IItemHandler;extractItem(IIZ)Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack legacyoftheforce$refuseSimulatedRare(IItemHandler source,int slot,int amount,boolean simulate,Operation<ItemStack> original){var stack=original.call(source,slot,amount,simulate);return simulate&&SaberItemTransfers.relevant(stack)?ItemStack.EMPTY:stack;}
}
