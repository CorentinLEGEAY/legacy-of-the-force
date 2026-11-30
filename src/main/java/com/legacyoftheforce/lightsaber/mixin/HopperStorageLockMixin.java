package com.legacyoftheforce.lightsaber.mixin;

import com.legacyoftheforce.lightsaber.SaberStorageTransactions;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Hopper overrides do not pass through the inherited inventory guards. */
@Mixin(HopperBlockEntity.class)
public abstract class HopperStorageLockMixin {
    @Inject(method="removeItem",at=@At("HEAD"),cancellable=true)
    private void legacyoftheforce$denyRemoval(int slot,int count,CallbackInfoReturnable<ItemStack> callback){if(SaberStorageTransactions.blocked((BlockEntity)(Object)this))callback.setReturnValue(ItemStack.EMPTY);}
    @Inject(method="setItem",at=@At("HEAD"),cancellable=true)
    private void legacyoftheforce$denyWrite(int slot,ItemStack stack,CallbackInfo callback){if(SaberStorageTransactions.blocked((BlockEntity)(Object)this))callback.cancel();}
}
