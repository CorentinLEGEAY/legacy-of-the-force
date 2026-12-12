package com.legacyoftheforce.client;

import com.legacyoftheforce.bosses.IlumBossEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

/** Neutral material prevents clothing atlases from tinting or patterning the blade. */
final class BossBladeLayer extends RenderLayer<IlumBossEntity, IlumBossRenderer.Model> {
    private static final ResourceLocation MATERIAL = ResourceLocation.fromNamespaceAndPath("legacyoftheforce", "textures/entity/boss_blade.png");

    BossBladeLayer(IlumBossRenderer parent) { super(parent); }

    @Override public void render(PoseStack poses, MultiBufferSource buffers, int light, IlumBossEntity boss,
                                 float swing, float amount, float partialTick, float age, float yaw, float pitch) {
        if (boss.isInvisible()) return;
        getParentModel().renderBlade(poses, buffers.getBuffer(RenderType.entityCutoutNoCull(MATERIAL)),
                buffers.getBuffer(RenderType.entityTranslucentEmissive(MATERIAL)),
                LivingEntityRenderer.getOverlayCoords(boss, 0));
        getParentModel().renderEyes(poses,buffers.getBuffer(RenderType.entityCutoutNoCull(MATERIAL)),LivingEntityRenderer.getOverlayCoords(boss,0));
    }
}
