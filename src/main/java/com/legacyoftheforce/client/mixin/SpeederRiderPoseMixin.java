package com.legacyoftheforce.client.mixin;

import com.legacyoftheforce.speeder.SpeederEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Rotate only the rendered sitting pose. Actual player/camera angles remain server-owned. */
@Mixin(LivingEntityRenderer.class)
public abstract class SpeederRiderPoseMixin {
    @ModifyExpressionValue(method="render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at=@At(value="INVOKE",target="Lnet/minecraft/util/Mth;rotLerp(FFF)F",ordinal=0))
    private float legacyoftheforce$seatedBody(float original,LivingEntity actor,float yaw,float partial,PoseStack poses,MultiBufferSource buffers,int light){
        return actor.getVehicle() instanceof SpeederEntity vehicle?(float)vehicle.passengerSeatFacing(actor,partial).orElse(original):original;
    }
    @ModifyExpressionValue(method="render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at=@At(value="INVOKE",target="Lnet/minecraft/util/Mth;rotLerp(FFF)F",ordinal=1))
    private float legacyoftheforce$seatedHead(float original,LivingEntity actor,float yaw,float partial,PoseStack poses,MultiBufferSource buffers,int light){
        if(!(actor.getVehicle() instanceof SpeederEntity vehicle))return original;
        var seat=vehicle.passengerSeatFacing(actor,partial);if(seat.isEmpty())return original;
        float facing=(float)seat.getAsDouble();return facing+Mth.clamp(Mth.wrapDegrees(original-facing),-85,85);
    }
}
