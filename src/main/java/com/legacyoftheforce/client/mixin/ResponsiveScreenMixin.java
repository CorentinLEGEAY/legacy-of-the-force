package com.legacyoftheforce.client.mixin;
import com.legacyoftheforce.client.*;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(Screen.class)
public abstract class ResponsiveScreenMixin {
    @WrapMethod(method="renderWithTooltip")
    private void legacyoftheforce$logicalCanvas(GuiGraphics graphics,int mouseX,int mouseY,float partial,Operation<Void> original){
        if(!((Object)this instanceof ResponsiveContainerScreen<?> screen)){original.call(graphics,mouseX,mouseY,partial);return;}
        double scale=screen.layoutScale();var old=ResponsiveRenderContext.set(screen);graphics.pose().pushPose();graphics.pose().scale((float)scale,(float)scale,1);
        try{if(screen.previewOpen())screen.drawPreview(graphics,(int)(mouseX/scale),(int)(mouseY/scale),partial);else original.call(graphics,(int)(mouseX/scale),(int)(mouseY/scale),partial);graphics.flush();}
        finally{graphics.pose().popPose();ResponsiveRenderContext.set(old);}
    }
}
