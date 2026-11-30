package com.legacyoftheforce.client.mixin;
import com.legacyoftheforce.client.ResponsiveRenderContext;
import net.minecraft.client.gui.GuiGraphics;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(GuiGraphics.class)
public abstract class ResponsiveGraphicsMixin {
    @WrapMethod(method="enableScissor")
    private void legacyoftheforce$logicalClip(int left,int top,int right,int bottom,Operation<Void> original){var screen=ResponsiveRenderContext.active();double scale=screen==null?1:screen.layoutScale();original.call((int)Math.floor(left*scale),(int)Math.floor(top*scale),(int)Math.ceil(right*scale),(int)Math.ceil(bottom*scale));}
    @WrapMethod(method="containsPointInScissor")
    private boolean legacyoftheforce$logicalPoint(int x,int y,Operation<Boolean> original){var screen=ResponsiveRenderContext.active();double scale=screen==null?1:screen.layoutScale();return original.call((int)(x*scale),(int)(y*scale));}
    @Inject(method="guiWidth",at=@At("HEAD"),cancellable=true)
    private void legacyoftheforce$logicalWidth(CallbackInfoReturnable<Integer> callback){var screen=ResponsiveRenderContext.active();if(screen!=null)callback.setReturnValue(screen.layoutWidth());}
    @Inject(method="guiHeight",at=@At("HEAD"),cancellable=true)
    private void legacyoftheforce$logicalHeight(CallbackInfoReturnable<Integer> callback){var screen=ResponsiveRenderContext.active();if(screen!=null)callback.setReturnValue(screen.layoutHeight());}
}
