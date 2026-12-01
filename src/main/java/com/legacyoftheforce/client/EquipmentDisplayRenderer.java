package com.legacyoftheforce.client;

import com.legacyoftheforce.lightsaber.EquipmentDisplayEntity;
import com.legacyoftheforce.lightsaber.EquipmentDisplayBlock;
import com.legacyoftheforce.lightsaber.SaberContent;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Renders the public preview only, never a stack inserted into a second inventory or an ItemEntity. */
public final class EquipmentDisplayRenderer implements BlockEntityRenderer<EquipmentDisplayEntity> {
    public static void register(EntityRenderersEvent.RegisterRenderers event){event.registerBlockEntityRenderer(SaberContent.DISPLAY_ENTITY.get(),context->new EquipmentDisplayRenderer());}
    @Override public int getViewDistance(){return 32;}
    @Override public void render(EquipmentDisplayEntity entity,float partialTick,PoseStack poses,MultiBufferSource buffers,int light,int overlay){
        var stack=entity.presentation();if(stack.isEmpty())return;
        poses.pushPose();poses.translate(.5,.91,.5);
        poses.mulPose(Axis.YP.rotationDegrees(-entity.getBlockState().getValue(EquipmentDisplayBlock.FACING).toYRot()));
        float scale=stack.is(SaberContent.SABER.get())?.8f:.65f;poses.scale(scale,scale,scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack,ItemDisplayContext.NONE,light,overlay,poses,buffers,entity.getLevel(),0);
        poses.popPose();
    }
}
