package com.legacyoftheforce.client;

import com.legacyoftheforce.quests.AdventurePersonEntity;
import com.legacyoftheforce.quests.AdventureRole;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;

/** Distinct silhouettes on native humanoid joints; original 64px costume UVs. */
final class AdventurePersonModel extends HumanoidModel<AdventurePersonEntity> {
    AdventurePersonModel(AdventureRole role){super(bake(role));}
    private static ModelPart bake(AdventureRole role){
        var root=new MeshDefinition();var parts=root.getRoot();
        var head=parts.addOrReplaceChild("head",box(0,0,-4,-8,-4,8,8,8),PartPose.ZERO);
        parts.addOrReplaceChild("hat",CubeListBuilder.create(),PartPose.ZERO);
        var body=parts.addOrReplaceChild("body",box(16,16,-4,0,-2,8,12,4),PartPose.ZERO);
        parts.addOrReplaceChild("right_arm",box(40,16,-3,-2,-2,4,12,4),PartPose.offset(-5,2,0));
        parts.addOrReplaceChild("left_arm",box(40,16,-1,-2,-2,4,12,4),PartPose.offset(5,2,0));
        parts.addOrReplaceChild("right_leg",box(0,16,-2,0,-2,4,12,4),PartPose.offset(-1.9f,12,0));
        parts.addOrReplaceChild("left_leg",box(0,16,-2,0,-2,4,12,4),PartPose.offset(1.9f,12,0));
        if(role==AdventureRole.JEDI||role==AdventureRole.HERMIT||role==AdventureRole.SITH){
            head.addOrReplaceChild("hood",box(16,32,-4.5f,-8.5f,-4,9,1,8).addBox(-4.5f,-7.5f,3,9,8,1).addBox(-4.5f,-7.5f,-4,1,7,7).addBox(3.5f,-7.5f,-4,1,7,7),PartPose.ZERO);
            body.addOrReplaceChild("robe",box(16,32,-4.5f,9,-2.5f,9,7,5),PartPose.ZERO);
            if(role==AdventureRole.HERMIT)body.addOrReplaceChild("roll",box(0,32,-4,1,2.1f,8,4,4),PartPose.ZERO);
        }else{
            body.addOrReplaceChild("utility_belt",box(0,32,-4.3f,8,-2.3f,8.6f,2,4.6f),PartPose.ZERO);
            if(role==AdventureRole.EXPLORER){
                body.addOrReplaceChild("pack",box(0,32,-3,1,2,6,8,4),PartPose.ZERO);
                head.addOrReplaceChild("cap",box(16,32,-4.3f,-8.4f,-4.2f,8.6f,2,8.4f).addBox(-4,-6.5f,-6,8,1,2),PartPose.ZERO);
            }else if(role==AdventureRole.MERCHANT){
                body.addOrReplaceChild("satchel",box(0,32,-5.5f,6,-3,4,5,4),PartPose.ZERO);
                head.addOrReplaceChild("head_wrap",box(16,32,-4.4f,-8.4f,-4.4f,8.8f,2,8.8f),PartPose.ZERO);
            }else if(role==AdventureRole.PILOT){
                head.addOrReplaceChild("flight_helmet",box(0,32,-4.5f,-8.5f,-3.5f,9,1,8).addBox(-5,-6,-2,1,5,5).addBox(4,-6,-2,1,5,5),PartPose.ZERO);
                body.addOrReplaceChild("flight_rig",box(0,32,-2,2,-3,4,4,1),PartPose.ZERO);
            }else if(role==AdventureRole.HUNTER){
                body.addOrReplaceChild("armour",box(0,32,-4.4f,0,-3,8.8f,7,1),PartPose.ZERO);
                head.addOrReplaceChild("scarf",box(16,32,-4.3f,-2.5f,-4.4f,8.6f,2.5f,1),PartPose.ZERO);
            }
        }
        return LayerDefinition.create(root,64,64).bakeRoot();
    }
    private static CubeListBuilder box(int u,int v,float x,float y,float z,float w,float h,float d){return CubeListBuilder.create().texOffs(u,v).addBox(x,y,z,w,h,d);}
}
