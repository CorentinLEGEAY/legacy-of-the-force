package com.legacyoftheforce.lightsaber.mixin;
import com.legacyoftheforce.lightsaber.SaberItemTransfers;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(SidedInvWrapper.class)
public abstract class RareSidedInvWrapperMixin {
    @Inject(method="insertItem",at=@At("HEAD"),cancellable=true)
    private void legacyoftheforce$refuseRareInsert(int slot,ItemStack stack,boolean simulate,CallbackInfoReturnable<ItemStack> callback){if(SaberItemTransfers.relevant(stack))callback.setReturnValue(stack);}
    @WrapOperation(method="extractItem",at=@At(value="INVOKE",target="Lnet/minecraft/world/WorldlyContainer;getItem(I)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack legacyoftheforce$skipRareExtraction(WorldlyContainer source,int slot,Operation<ItemStack> original){var stack=original.call(source,slot);return SaberItemTransfers.relevant(stack)?ItemStack.EMPTY:stack;}
}
