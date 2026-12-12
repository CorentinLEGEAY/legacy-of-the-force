package com.legacyoftheforce.client;

import com.legacyoftheforce.bosses.BossKind;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Native humanoid joints with separately authored, articulated costume assemblies. */
final class IlumBossModel {
    static ModelPart bake(BossKind kind){
        var mesh=new MeshDefinition();var root=mesh.getRoot();
        var head=root.addOrReplaceChild("head",cube(0,0,-4,-8,-4,8,8,8),PartPose.ZERO);
        head.addOrReplaceChild("visor",CubeListBuilder.create(),PartPose.ZERO);
        var body=root.addOrReplaceChild("body",cube(16,16,-4,0,-2,8,12,4),PartPose.ZERO);
        // Split faces keep every side inside the dark hardware UV patch.
        body.addOrReplaceChild("belt",cube(96,0,-4.3f,8.4f,-2.5f,4.3f,1.5f,.4f)
                .addBox(0,8.4f,-2.5f,4.3f,1.5f,.4f).addBox(-4.3f,8.4f,2.1f,4.3f,1.5f,.4f)
                .addBox(0,8.4f,2.1f,4.3f,1.5f,.4f).addBox(-4.3f,8.4f,-2.5f,.4f,1.5f,5)
                .addBox(3.9f,8.4f,-2.5f,.4f,1.5f,5),PartPose.ZERO);
        var right=root.addOrReplaceChild("right_arm",cube(40,16,-3,-2,-2,4,12,4),PartPose.offset(-5,2,0));
        var left=root.addOrReplaceChild("left_arm",cube(40,16,-1,-2,-2,4,12,4),PartPose.offset(5,2,0));
        right.addOrReplaceChild("gauntlet",cube(0,64,-3.3f,5,-2.3f,4.6f,4,4.6f),PartPose.ZERO);
        left.addOrReplaceChild("gauntlet",cube(0,64,-1.3f,5,-2.3f,4.6f,4,4.6f),PartPose.ZERO);
        right.addOrReplaceChild("blade",cube(0,0,-1.4f,8,-18,.8f,.8f,18),PartPose.ZERO);
        var rightLeg=root.addOrReplaceChild("right_leg",cube(0,32,-2,0,-2,4,12,4),PartPose.offset(-1.9f,12,0));
        var leftLeg=root.addOrReplaceChild("left_leg",cube(0,32,-2,0,-2,4,12,4),PartPose.offset(1.9f,12,0));
        for(var leg:new PartDefinition[]{rightLeg,leftLeg})leg.addOrReplaceChild("boot",cube(0,64,-2.2f,7,-2.7f,4.4f,5,5),PartPose.ZERO);
        var cape=root.addOrReplaceChild("cape",CubeListBuilder.create(),PartPose.offsetAndRotation(0,1,2.2f,.1f,0,0));
        cape.addOrReplaceChild("hem",CubeListBuilder.create(),PartPose.offset(0,7.1f,.1f));
        var tabardLeft=root.addOrReplaceChild("tabard_left",CubeListBuilder.create(),PartPose.offset(2.4f,10,-2.5f));
        var tabardRight=root.addOrReplaceChild("tabard_right",CubeListBuilder.create(),PartPose.offset(-2.4f,10,-2.5f));
        BossCostumeParts.dress(kind,new BossCostumeParts.Rig(head,body,right,left,leftLeg,rightLeg,cape,tabardLeft,tabardRight));
        boolean masked=kind.dark()||kind==BossKind.GUARDIAN||kind==BossKind.RUINS_PROTECTOR||kind==BossKind.TEMPLE_GUARDIAN;
        head.addOrReplaceChild("eyes",masked?cube(112,0,-2.5f,-5.5f,-4.86f,1.5f,.5f,.08f)
                .addBox(1,-5.5f,-4.86f,1.5f,.5f,.08f):CubeListBuilder.create(),PartPose.ZERO);
        return LayerDefinition.create(mesh,128,128).bakeRoot();
    }
    private static CubeListBuilder cube(int u,int v,float x,float y,float z,float w,float h,float d){
        return CubeListBuilder.create().texOffs(u,v).addBox(x,y,z,w,h,d);
    }
    private IlumBossModel(){}
}
