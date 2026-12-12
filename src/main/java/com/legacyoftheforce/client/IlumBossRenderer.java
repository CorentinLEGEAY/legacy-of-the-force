package com.legacyoftheforce.client;

import com.legacyoftheforce.bosses.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Original articulated silhouettes and authored planetary materials. */
public final class IlumBossRenderer extends MobRenderer<IlumBossEntity, IlumBossRenderer.Model> {
    private final BossKind kind;
    private final ResourceLocation material;
    public IlumBossRenderer(EntityRendererProvider.Context context, BossKind kind) {
        super(context, new Model(kind), .45f);
        this.kind = kind;
        material = ResourceLocation.fromNamespaceAndPath("legacyoftheforce", "textures/entity/" + kind.path + ".png");
        addLayer(new BossBladeLayer(this));
    }
    @Override public void render(IlumBossEntity boss, float yaw, float partial, PoseStack poses, net.minecraft.client.renderer.MultiBufferSource buffers, int light) {
        super.render(boss, yaw, partial, poses, buffers, light); if (kind.volcanic()) VolcanicHeatRenderer.render(boss, partial, poses, buffers); if (kind.sacred()) RelicBeamRenderer.render(boss, partial, poses, buffers);
    }
    @Override public boolean shouldRender(IlumBossEntity boss, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
        if (super.shouldRender(boss, frustum, x, y, z)) return true;
        if (kind.sacred() && boss.distanceToSqr(x, y, z) <= 16384) {
            var beam = boss.beamProjection(); var end = new net.minecraft.world.phys.Vec3(beam.getDouble("x"), beam.getDouble("y"), beam.getDouble("z"));
            if (beam.getInt("schemaVersion") == 1 && Double.isFinite(end.lengthSqr()) && boss.position().distanceToSqr(end) <= 144
                    && frustum.isVisible(new net.minecraft.world.phys.AABB(boss.position().add(0, 1.2, 0), end).inflate(.15))) return true;
        }
        if (!kind.volcanic() || boss.distanceToSqr(x, y, z) > 16384) return false;
        var zones = boss.heatProjection().getList("zones", net.minecraft.nbt.Tag.TAG_COMPOUND);
        if (zones.size() > 2) return false;
        for (var raw : zones) {
            var zone = (net.minecraft.nbt.CompoundTag)raw; double r = zone.getDouble("radius");
            if (Double.isFinite(r) && r >= 1 && r <= 12 && frustum.isVisible(new net.minecraft.world.phys.AABB(zone.getDouble("x") - r, zone.getDouble("y"), zone.getDouble("z") - r,
                    zone.getDouble("x") + r, zone.getDouble("y") + .2, zone.getDouble("z") + r))) return true;
        }
        return false;
    }
    @Override public ResourceLocation getTextureLocation(IlumBossEntity boss) { return material; }
    public static final class Model extends HierarchicalModel<IlumBossEntity> {
        private final ModelPart root, head, arm, otherArm, leftLeg, rightLeg, blade, bladeCore, bladeHalo, visor, eyes;
        private final BossKind kind;
        Model(BossKind kind) {
            this.kind = kind;
            root = IlumBossModel.bake(kind); head = root.getChild("head"); visor = head.getChild("visor");
            eyes=head.getChild("eyes");
            arm = root.getChild("right_arm"); otherArm = root.getChild("left_arm"); blade = arm.getChild("blade");
            bladeCore=arm.getChild("blade_core");bladeHalo=arm.getChild("blade_halo");
            leftLeg = root.getChild("left_leg"); rightLeg = root.getChild("right_leg");
        }
        @Override public ModelPart root() { return root; }
        @Override public void setupAnim(IlumBossEntity entity, float swing, float amount, float age, float yaw, float pitch) {
            root.getAllParts().forEach(ModelPart::resetPose);
            head.yRot = yaw * Mth.DEG_TO_RAD; head.xRot = pitch * Mth.DEG_TO_RAD;
            leftLeg.xRot = Mth.cos(swing * .6662f) * amount; rightLeg.xRot = -leftLeg.xRot;
            arm.xRot = entity.windup() > 0 ? -1.4f : -.9f + Mth.cos(swing * .6662f) * amount * .25f;
            arm.zRot = entity.attack() == BossAttack.GUARD ? -.7f : -.1f;
            otherArm.xRot = entity.attack() == BossAttack.PULL || entity.attack() == BossAttack.SHARDS ? -1.3f : -arm.xRot * .2f;
            float motion = ClientConfig.REDUCED_MOTION.get() ? 0 : 1;
            root.getChild("cape").xRot = .12f + Math.min(.38f, amount * .4f) + Mth.sin(age * .07f) * .025f * motion;
            root.getChild("tabard_left").xRot = Math.max(0, -leftLeg.xRot) * .55f;
            root.getChild("tabard_right").xRot = Math.max(0, -rightLeg.xRot) * .55f;
            arm.yRot = entity.windup() > 0 ? -.35f : .05f;
            if (entity.attack() == BossAttack.SAND_GUST || entity.attack() == BossAttack.REPULSE || entity.attack() == BossAttack.SANDSTORM) otherArm.xRot = -1.5f;
            if (entity.attack() == BossAttack.CROSSCUT) { arm.zRot = -.8f; arm.xRot = -1.7f; }
            if (entity.attack() == BossAttack.RENEWAL || entity.attack() == BossAttack.ROOT_SNARE || entity.attack() == BossAttack.VERDANT_GUARD) otherArm.xRot = -1.4f;
            if (entity.attack() == BossAttack.AMBUSH || entity.attack() == BossAttack.SHADOW_DASH) { arm.zRot = -.6f; otherArm.zRot = .4f; }
            else otherArm.zRot = 0;
            if (entity.attack() == BossAttack.FIRE_BOLT || entity.attack() == BossAttack.ERUPTION || entity.attack() == BossAttack.TERRAIN_SEAL) otherArm.xRot = -1.4f;
            if (entity.attack() == BossAttack.BASTION_GUARD) { arm.zRot = -.8f; otherArm.zRot = .8f; }
            if (kind.sacred() && (entity.windup() > 0 || !entity.beamProjection().isEmpty())) { otherArm.xRot = -1.5f; otherArm.zRot = .2f; }
            if (kind.swamp() && entity.windup() > 0 && entity.attack() != BossAttack.STAFF_STRIKE) { otherArm.xRot = -1.5f; otherArm.zRot = .3f; }
            // Vanilla synchronized swings keep impact animation visible after ATTACK returns to NONE.
            float strike=Mth.sin(Mth.sqrt(Math.max(0,attackTime))*Mth.PI);
            arm.xRot-=strike*1.6f;arm.yRot-=strike*.65f;
            root.getChild("body").yRot=-strike*.18f;
        }
        @Override public void renderToBuffer(PoseStack poses, VertexConsumer vertices, int light, int overlay, int color) {
            blade.visible = false;bladeCore.visible=false;bladeHalo.visible=false; visor.visible = false;eyes.visible=false;
            root.render(poses, vertices, light, overlay, color);
            // Uncovered faces keep their authored eyes; the old universal dark strip hid them.
        }
        void renderBlade(PoseStack poses, MultiBufferSource buffers,ResourceLocation material, int overlay) {
            blade.visible=true;bladeCore.visible=true;bladeHalo.visible=true;
            poses.pushPose();
            try {
                root.translateAndRotate(poses); arm.translateAndRotate(poses);
                int color = switch (kind) {
                    case TEMPLE_GUARDIAN -> 0xffbc8fff;
                    case FORCE_HERMIT -> 0xff64dfdc;
                    case RUINS_PROTECTOR -> 0xffffa451;
                    case NATURE_KEEPER -> 0xff63e589;
                    case WANDERING_KNIGHT -> 0xffffd257;
                    case GUARDIAN -> 0xff54dfff;
                    default -> 0xffff5068;
                };
                // Opaque white center and separate colored shells preserve a readable blade
                // without a shaderpack. Fixed geometry adds no animated flicker or shake.
                // BufferSource may flush its shared builder when switching RenderType.
                // Finish each pass before acquiring the next consumer.
                bladeCore.render(poses,buffers.getBuffer(RenderType.entityCutoutNoCull(material)),15728880,overlay,0xfffffff4);
                var glowVertices=buffers.getBuffer(RenderType.entityTranslucentEmissive(material));
                blade.render(poses,glowVertices,15728880,overlay,0xa0000000|(color&0xffffff));
                int alpha=Math.clamp(Math.round(34*VisualQuality.halo()),0,70);
                if(alpha>0)bladeHalo.render(poses,glowVertices,15728880,overlay,(alpha<<24)|(color&0xffffff));
            } finally { poses.popPose();blade.visible=false;bladeCore.visible=false;bladeHalo.visible=false; }
        }
        void renderEyes(PoseStack poses,VertexConsumer vertices,int overlay){
            eyes.visible=true;poses.pushPose();
            try{
                root.translateAndRotate(poses);head.translateAndRotate(poses);
                eyes.render(poses,vertices,15728880,overlay,kind.dark()?0xffff927f:0xff9aebf4);
            }finally{poses.popPose();eyes.visible=false;}
        }
    }
}
