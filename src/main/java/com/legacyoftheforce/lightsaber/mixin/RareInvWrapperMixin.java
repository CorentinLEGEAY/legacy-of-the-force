package com.legacyoftheforce.lightsaber.mixin;
import com.legacyoftheforce.lightsaber.SaberItemTransfers;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(InvWrapper.class)
public abstract class RareInvWrapperMixin {
    @Shadow public abstract Container getInv();
    @Inject(method="insertItem",at=@At("HEAD"),cancellable=true)
    private void legacyoftheforce$refuseRareInsert(int slot,ItemStack stack,boolean simulate,CallbackInfoReturnable<ItemStack> callback){if(SaberItemTransfers.relevant(stack))callback.setReturnValue(stack);}
    @Inject(method="extractItem",at=@At("HEAD"),cancellable=true)
    private void legacyoftheforce$refuseRareExtraction(int slot,int amount,boolean simulate,CallbackInfoReturnable<ItemStack> callback){if(slot>=0&&slot<getInv().getContainerSize()&&SaberItemTransfers.relevant(getInv().getItem(slot)))callback.setReturnValue(ItemStack.EMPTY);}
}
