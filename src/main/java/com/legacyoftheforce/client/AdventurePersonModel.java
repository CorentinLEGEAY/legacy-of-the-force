package com.legacyoftheforce.client;

import com.legacyoftheforce.quests.AdventurePersonEntity;
import com.legacyoftheforce.quests.AdventureRole;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

/** Original occupational clothing and mounted props; no equipment or inventory is synthesized. */
final class AdventurePersonModel extends HumanoidModel<AdventurePersonEntity> {
    private final AdventureRole role;
    AdventurePersonModel(AdventureRole role){super(bake(role));this.role=role;}
    private static ModelPart bake(AdventureRole role){
        var mesh=new MeshDefinition();var root=mesh.getRoot();
        var head=root.addOrReplaceChild("head",box(0,0,-4,-8,-4,8,8,8),PartPose.ZERO);
        root.addOrReplaceChild("hat",CubeListBuilder.create(),PartPose.ZERO);
        var body=root.addOrReplaceChild("body",box(16,16,-4,0,-2,8,12,4),PartPose.ZERO);
        var right=root.addOrReplaceChild("right_arm",box(40,16,-3,-2,-2,4,12,4),PartPose.offset(-5,2,0));
        var left=root.addOrReplaceChild("left_arm",box(40,16,-1,-2,-2,4,12,4),PartPose.offset(5,2,0));
        var rightLeg=root.addOrReplaceChild("right_leg",box(0,16,-2,0,-2,4,12,4),PartPose.offset(-1.9f,12,0));
        var leftLeg=root.addOrReplaceChild("left_leg",box(0,16,-2,0,-2,4,12,4),PartPose.offset(1.9f,12,0));
        boot(rightLeg,-.15f);boot(leftLeg,.15f);
        band(body,"belt_front_left",-4.2f,8.5f,-2.5f,4.2f,1.3f,.5f);
        band(body,"belt_front_right",0,8.5f,-2.5f,4.2f,1.3f,.5f);
        switch(role){
            case JEDI -> {
                hood(head,0);
                fabric(body,"shoulder_mantle",-5,-.4f,1.7f,10,5.5f,1.1f);
                fabric(left,"folded_shawl",-1.5f,-2.6f,-2.8f,5.1f,4.5f,5.5f);
                fabric(body,"crossed_lapel",-1,-.2f,-2.75f,2,10.5f,.7f,PartPose.rotation(0,0,-.35f));
                coatTail(leftLeg,7.5f);coatTail(rightLeg,8.5f);
                band(right,"cuff",-3.2f,6.6f,-2.2f,4.4f,1.2f,2);
            }
            case HERMIT -> {
                hood(head,.3f);
                fabric(body,"weathered_poncho",-5.2f,-.5f,-2.5f,10.4f,5.6f,5);
                fabric(body,"blanket_roll",-4.4f,1,2.4f,8.8f,3.3f,3.4f,PartPose.rotation(0,0,.07f));
                band(body,"roll_binding_left",-2.7f,.8f,5.65f,.7f,3.7f,.35f);
                band(body,"roll_binding_right",2,.8f,5.65f,.7f,3.7f,.35f);
                fabric(body,"pouch",3.6f,7,-1.4f,2.5f,3.8f,2.8f);
                band(left,"staff_upper",.5f,-10.7f,-3,1,16,1);
                band(left,"staff_lower",.5f,5.3f,-3,1,16,1);
                coatTail(leftLeg,8.3f);coatTail(rightLeg,7.5f);
            }
            case SITH -> {
                hood(head,-.2f);
                fabric(body,"high_collar",-4.8f,-2,1.8f,9.6f,4.5f,1.7f);
                fabric(body,"left_lapel",-4.2f,.2f,-2.7f,2.5f,8.6f,.9f,PartPose.rotation(0,0,-.08f));
                fabric(body,"right_lapel",1.7f,.2f,-2.7f,2.5f,8.6f,.9f,PartPose.rotation(0,0,.08f));
                band(body,"fastener",-.65f,3.2f,-3.1f,1.3f,2.6f,.6f);
                coatTail(leftLeg,10.2f);coatTail(rightLeg,10.2f);
                band(right,"forearm_guard",-3.25f,3.5f,-2.4f,4.5f,4.8f,1.1f);
                band(left,"forearm_guard",-1.25f,3.5f,-2.4f,4.5f,4.8f,1.1f);
            }
            case EXPLORER -> {
                fabric(head,"field_cap",-4.3f,-8.4f,-4.2f,8.6f,1.8f,8.4f);
                fabric(head,"sun_brim",-4.4f,-6.8f,-6.4f,8.8f,.7f,2.5f);
                fabric(body,"pack_lower",-3.2f,4.8f,2.2f,6.4f,5.7f,3.4f);
                fabric(body,"pack_upper",-2.8f,1,2.2f,5.6f,3.6f,3.1f);
                band(body,"shoulder_strap_left",-3.1f,-.3f,-2.65f,.75f,9.5f,.55f);
                band(body,"shoulder_strap_right",2.35f,-.3f,-2.65f,.75f,9.5f,.55f);
                fabric(body,"rolled_map",3.3f,2.3f,3.1f,1.6f,7.7f,1.6f,PartPose.rotation(0,0,-.12f));
                band(body,"map_band",3.15f,6,2.95f,1.9f,.7f,1.9f);
                kneepad(leftLeg);kneepad(rightLeg);
            }
            case MERCHANT -> {
                fabric(head,"cloth_wrap",-4.5f,-8.5f,-4.4f,9,1.9f,8.8f);
                fabric(head,"wrap_fold",-4.2f,-9,-3.7f,8.4f,.9f,7.8f,PartPose.rotation(0,.04f,-.07f));
                fabric(left,"shoulder_shawl",-1.6f,-2.8f,-2.7f,5.4f,4.9f,5.4f);
                fabric(body,"shawl_tail",1.7f,3,2.25f,3.8f,13,.75f,PartPose.rotation(.04f,0,-.06f));
                fabric(body,"leather_satchel",-6.1f,5.8f,-1.2f,3.1f,5.1f,3.4f);
                fabric(body,"satchel_flap",-6.25f,5.6f,-1.5f,3.4f,1.2f,.55f);
                band(body,"satchel_buckle",-5.1f,7,-1.8f,.75f,1,.4f);
                band(body,"cross_body_strap",-1,0,-2.7f,.9f,10,.5f,PartPose.rotation(0,0,-.45f));
                fabric(body,"small_pouch",3.6f,7.2f,-1.3f,2.2f,3.2f,2.7f);
            }
            case PILOT -> {
                band(head,"helmet_roof",-4.4f,-8.6f,-3.8f,8.8f,1.2f,7.8f);
                band(head,"ear_cup_left",-5,-6.4f,-1.8f,1.4f,4.8f,4.6f);
                band(head,"ear_cup_right",3.6f,-6.4f,-1.8f,1.4f,4.8f,4.6f);
                part(head,"visor_glass",8,10,-3.3f,-6.1f,-4.28f,6.6f,2.4f,.12f,PartPose.ZERO);
                band(head,"visor_rim_left",-3.7f,-6.35f,-4.45f,.45f,3,.35f);
                band(head,"visor_rim_right",3.25f,-6.35f,-4.45f,.45f,3,.35f);
                band(head,"visor_mount_left",-4.6f,-5.7f,-4.3f,1.2f,1.6f,3);
                band(head,"visor_mount_right",3.4f,-5.7f,-4.3f,1.2f,1.6f,3);
                fabric(body,"chest_harness",-2.4f,1.3f,-3,4.8f,5.2f,1.1f);
                band(body,"harness_strap_left",-3.1f,-.3f,-2.7f,.75f,9,.5f);
                band(body,"harness_strap_right",2.35f,-.3f,-2.7f,.75f,9,.5f);
                for(int side:new int[]{-1,1}){
                    fabric(body,"flight_pack_"+side,side*2.35f-.9f,1,2.2f,1.8f,8.2f,2.3f);
                    band(body,"pack_cap_"+side,side*2.35f-1,1,2.1f,2,.75f,2.5f);
                }
                kneepad(leftLeg);kneepad(rightLeg);
            }
            case HUNTER -> {
                fabric(head,"face_scarf",-4.2f,-2.9f,-4.3f,8.4f,2.9f,.6f);
                band(head,"rangefinder_stem",4.1f,-9.6f,.2f,.65f,5,.65f);
                band(head,"rangefinder_head",3.5f,-9.8f,-1,1.8f,.85f,1.9f);
                band(left,"armour_cap",-.8f,-2.8f,-2.7f,4.8f,3,5.2f);
                fabric(body,"vest_left",-4.3f,.8f,-2.85f,3.7f,6.8f,.9f);
                fabric(body,"vest_right",.6f,.8f,-2.85f,3.7f,6.8f,.9f);
                for(int i=0;i<3;i++)band(body,"field_tool_"+i,-3.1f+i*2.5f,7.5f,-3.1f,1.2f,2.7f,1.2f);
                fabric(body,"field_pack",-2.7f,1.7f,2.1f,5.4f,7,3.1f);
                kneepad(leftLeg);kneepad(rightLeg);
            }
        }
        return LayerDefinition.create(mesh,64,64).bakeRoot();
    }
    @Override public void setupAnim(AdventurePersonEntity person,float swing,float amount,float age,float yaw,float pitch){
        super.setupAnim(person,swing,amount,age,yaw,pitch);
        float idle=ClientConfig.REDUCED_MOTION.get()?0:Mth.sin(age*.055f)*.018f;
        if(role==AdventureRole.MERCHANT){rightArm.xRot-=.18f;leftArm.xRot-=.1f;}
        else if(role==AdventureRole.HERMIT)leftArm.xRot-=.12f;
        else if(role==AdventureRole.PILOT)rightArm.zRot+=.04f;
        rightArm.xRot+=idle;leftArm.xRot-=idle;
    }
    private static void boot(PartDefinition leg,float outward){
        band(leg,"boot_toe",outward-2.05f,8.4f,-2.7f,4.1f,3.6f,2.6f);
        band(leg,"boot_heel",outward-2.05f,8.4f,-.1f,4.1f,3.6f,2.4f);
    }
    private static void hood(PartDefinition head,float rise){
        fabric(head,"hood_roof",-4.6f,-8.8f-rise,-4.5f,9.2f,1.2f,8.9f);
        fabric(head,"hood_back",-4.6f,-7.7f,3.4f,9.2f,8.4f,1.2f);
        fabric(head,"hood_left",-4.6f,-7.6f,-4,1.1f,7.8f,8);
        fabric(head,"hood_right",3.5f,-7.6f,-4,1.1f,7.8f,8);
    }
    private static void coatTail(PartDefinition leg,float length){fabric(leg,"coat_front",-2.05f,-.1f,-2.55f,4.1f,length,.6f);fabric(leg,"coat_back",-2.05f,-.1f,2,4.1f,Math.max(1,length-1),.6f);}
    private static void kneepad(PartDefinition leg){band(leg,"knee_pad",-1.75f,4.4f,-2.65f,3.5f,2.2f,.8f);}
    private static void fabric(PartDefinition p,String n,float x,float y,float z,float w,float h,float d){fabric(p,n,x,y,z,w,h,d,PartPose.ZERO);}
    private static void fabric(PartDefinition p,String n,float x,float y,float z,float w,float h,float d,PartPose pose){part(p,n,16,32,x,y,z,w,h,d,pose);}
    private static void band(PartDefinition p,String n,float x,float y,float z,float w,float h,float d){band(p,n,x,y,z,w,h,d,PartPose.ZERO);}
    private static void band(PartDefinition p,String n,float x,float y,float z,float w,float h,float d,PartPose pose){part(p,n,0,32,x,y,z,w,h,d,pose);}
    private static void part(PartDefinition p,String n,int u,int v,float x,float y,float z,float w,float h,float d,PartPose pose){p.addOrReplaceChild(n,box(u,v,x,y,z,w,h,d),pose);}
    private static CubeListBuilder box(int u,int v,float x,float y,float z,float w,float h,float d){return CubeListBuilder.create().texOffs(u,v).addBox(x,y,z,w,h,d);}
}
