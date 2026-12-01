package com.legacyoftheforce.client;

import com.legacyoftheforce.bosses.BossKind;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;

/** 64px material atlas: face, tailored torso, gauntlets, boots and separate cloth panels. */
final class IlumBossModel {
    private IlumBossModel() {}

    static ModelPart bake(BossKind kind) {
        boolean guardian = kind == BossKind.GUARDIAN;
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4, -8, -4, 8, 8, 8), PartPose.ZERO);
        head.addOrReplaceChild("visor", CubeListBuilder.create().texOffs(48, 0)
                .addBox(-3, -5, -4.1f, 6, 1, 0), PartPose.ZERO);
        var torso = CubeListBuilder.create().texOffs(16, 16).addBox(-4, 0, -2, 8, 12, 4);
        if (guardian) {
            torso.texOffs(16, 40).addBox(-5, 9, -3, 10, 7, 6);
            torso.texOffs(32, 32).addBox(-5, -1, -3, 10, 4, 6);
            torso.texOffs(40, 16).addBox(-4, 7, -3, 8, 2, 1);
            head.addOrReplaceChild("hood", CubeListBuilder.create().texOffs(16, 40)
                    .addBox(-4.5f, -8.5f, -4, 9, 1, 8)
                    .addBox(-4.5f, -7.5f, 3.5f, 9, 8, 1)
                    .addBox(-4.5f, -7.5f, -3.5f, 1, 7, 7)
                    .addBox(3.5f, -7.5f, -3.5f, 1, 7, 7), PartPose.ZERO);
        } else {
            torso.texOffs(16, 40).addBox(-6, -1, 2, 12, 18, 1.5f).addBox(-6, 10, -3.5f, 12, 7, 7);
            torso.texOffs(32, 32).addBox(-5, -1, -3, 10, 3, 6);
            head.addOrReplaceChild("ice_crown", CubeListBuilder.create().texOffs(0, 48)
                    .addBox(-4.5f, -9, -4.5f, 9, 2, 9)
                    .texOffs(32, 32)
                    .addBox(-4, -12, -2, 2, 4, 3).addBox(2, -12, -2, 2, 4, 3)
                    .addBox(-1, -11, 1, 2, 3, 3), PartPose.ZERO);
        }
        root.addOrReplaceChild("body", torso, PartPose.ZERO);
        var arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-3, -2, -2, 4, 12, 4)
                .texOffs(0, 48).addBox(-3.5f, -2.5f, -2.5f, 5, 4, 5), PartPose.offset(-5, 2, 0));
        arm.addOrReplaceChild("hilt", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-1.7f, 7.6f, -.6f, 1.4f, 1.6f, 4)
                .texOffs(0, 48).addBox(-2, 7.3f, -1.4f, 2, 2.2f, 1), PartPose.ZERO);
        arm.addOrReplaceChild("blade", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-1.4f, 8, -17, .8f, .8f, 17), PartPose.ZERO);
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-1, -2, -2, 4, 12, 4)
                .texOffs(0, 48).addBox(-1.5f, -2.5f, -2.5f, 5, 4, 5), PartPose.offset(5, 2, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 32)
                .addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(1.9f, 12, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 32)
                .addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(-1.9f, 12, 0));
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }
}
