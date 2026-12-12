package com.legacyoftheforce.client;

import com.legacyoftheforce.bosses.BossKind;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Original costume construction on the existing cloth, plate and hardware atlas patches. */
final class BossCostumeParts {
    record Rig(PartDefinition head,PartDefinition body,PartDefinition right,PartDefinition left,
               PartDefinition leftLeg,PartDefinition rightLeg,PartDefinition cape,
               PartDefinition tabardLeft,PartDefinition tabardRight) {}

    static void dress(BossKind kind,Rig r){
        switch(kind){
            case GUARDIAN -> crystalWarden(r);
            case FROST_LORD -> frostRegent(r);
            case WANDERING_KNIGHT -> travelingKnight(r);
            case DESERT_EXILE -> desertExile(r);
            case NATURE_KEEPER -> forestKeeper(r);
            case NIGHT_ASSASSIN -> nightAssassin(r);
            case RUINS_PROTECTOR -> ruinsBastion(r);
            case FLAME_LORD -> furnaceLord(r);
            case FORCE_HERMIT -> marshHermit(r);
            case ILLUSION_MASTER -> mirrorSeer(r);
            case TEMPLE_GUARDIAN -> templeSentinel(r);
            case RELIC_LORD -> relicCustodian(r);
        }
        saber(r.right,kind);
    }

    private static void crystalWarden(Rig r){
        helmetSides(r.head);
        piece(r.head,"ice_brow",0,96,-4.4f,-8.7f,-4.5f,8.8f,1.2f,2);
        piece(r.head,"forehead_crystal",96,96,-.7f,-11,-2.5f,1.4f,4,2,PartPose.rotation(.12f,0,.12f));
        cheeks(r.head,0,64);
        plate(r.body,"left_lamella",-2.2f,3.8f,-3.1f,4.3f,7,.8f,0,0,-.08f);
        plate(r.body,"right_lamella",2.2f,3.8f,-3.1f,4.3f,7,.8f,0,0,.08f);
        for(int i=0;i<3;i++){
            piece(r.right,"crystal_"+i,0,64,-4.4f-i*.1f,-4-i*.45f,-2.4f+i*1.6f,2.1f,4.4f,1.35f,PartPose.rotation(.12f,0,-.25f));
            piece(r.left,"crystal_"+i,0,64,2.3f+i*.1f,-4-i*.45f,-2.4f+i*1.6f,2.1f,4.4f,1.35f,PartPose.rotation(.12f,0,.25f));
        }
        cloak(r,10,7,1);
        frontPanels(r,3.7f,6,0,64);
        knees(r,0,64,4.2f);
    }

    private static void frostRegent(Rig r){
        helmetSides(r.head);cheeks(r.head,0,96);
        piece(r.head,"crown_rim",0,96,-4.7f,-9,-4.6f,9.4f,1.3f,9);
        for(int i=0;i<5;i++){
            float x=-4+i*2;
            piece(r.head,"crown_spire_"+i,0,96,x-.55f,-12.5f-(i==2?1.5f:0),-1.6f,1.1f,4.5f+(i==2?1.5f:0),2.1f,PartPose.rotation(-.12f,0,x*.035f));
        }
        piece(r.head,"central_filter",96,0,-.8f,-4.2f,-5.25f,1.6f,3.7f,.8f);
        piece(r.body,"raised_collar",64,32,-5.2f,-1.7f,1.5f,10.4f,3.5f,2.4f);
        plate(r.body,"segmented_cuirass",0,4.3f,-3.2f,9.4f,8.2f,1,0,0,0);
        for(int side:new int[]{-1,1})piece(r.body,"collar_hook_"+side,96,96,side*3.1f-.45f,-.5f,-3.35f,.9f,4,.65f);
        shoulder(r.right,false,0,96,5.2f);shoulder(r.left,true,0,96,5.2f);
        cloak(r,12.5f,19,2);frontPanels(r,4.3f,11,64,32);knees(r,0,96,4.5f);
    }

    private static void travelingKnight(Rig r){
        hood(r.head,false);
        piece(r.body,"crossed_lapel",64,32,-1.1f,-.2f,-2.75f,2.2f,10.5f,.8f,PartPose.rotation(0,0,-.42f));
        plate(r.right,"single_pauldron",-2.1f,-.5f,-2.7f,4.5f,3.8f,4.8f,0,0,.16f);
        strap(r.body,"pack_strap",-2.9f,-.3f,-2.65f,.7f,9.5f,.55f);
        piece(r.body,"worn_satchel",64,32,3.8f,6.7f,-1.5f,2.7f,4.6f,3.2f);
        trim(r.body,"satchel_flap",3.65f,6.6f,-1.7f,3,1,.6f);
        cloak(r,8.2f,14,3);frontPanels(r,3.4f,8,64,32);
        piece(r.left,"wrapped_cuff",64,32,-1.3f,5.8f,-2.3f,4.6f,2.8f,4.6f);
    }

    private static void desertExile(Rig r){
        piece(r.head,"head_wrap",64,32,-4.8f,-8.6f,-4.5f,9.6f,2.1f,9);
        piece(r.head,"folded_wrap",64,32,-4.4f,-9.3f,-3.8f,8.8f,1.1f,8.1f,PartPose.rotation(0,.06f,-.07f));
        piece(r.head,"dust_veil",64,32,-3.6f,-3.8f,-4.8f,7.2f,3.8f,.9f);
        piece(r.head,"wrap_tail",64,32,3.7f,-6.5f,2.7f,1.4f,12,1,PartPose.rotation(.12f,0,-.08f));
        piece(r.left,"layered_mantle",64,32,-1.8f,-3.3f,-3.1f,6.1f,5.8f,6.2f,PartPose.rotation(0,0,-.12f));
        strap(r.body,"bandolier",-1,0,-2.8f,1.5f,10,.65f,0,0,.45f);
        for(int i=0;i<3;i++)piece(r.body,"travel_capsule_"+i,96,0,-3.5f+i*2.7f,8,-3.1f,1.2f,3.3f,1.3f);
        cloak(r,11,13,4);frontPanels(r,4.2f,10,64,32);
    }

    private static void forestKeeper(Rig r){
        piece(r.head,"root_circlet",0,96,-4.4f,-8.4f,-3.5f,8.8f,1.1f,7);
        for(int side:new int[]{-1,1}){
            var antler=piece(r.head,"antler_"+side,0,96,-.65f,-7,0,1.3f,7,1.3f,PartPose.offsetAndRotation(side*4,-7.3f,.6f,-.16f,0,side*.24f));
            // Branches rotate at their junction, rather than around the base of the antler.
            piece(antler,"front_branch",0,96,-.5f,-.55f,-3.5f,1,1.1f,4.2f,PartPose.offsetAndRotation(0,-4.8f,.65f,-.22f,0,0));
            piece(antler,"upper_branch",0,96,-.45f,-3.3f,-.45f,.9f,3.3f,.9f,PartPose.offsetAndRotation(0,-5,.65f,0,0,-side*.45f));
        }
        for(int i=0;i<3;i++){
            piece(r.body,"bark_panel_"+i,0,64,-4.4f+i*3,1,-2.9f,2.7f,6.5f,1.3f,PartPose.rotation(0,0,(i-1)*.07f));
            piece(r.left,"leaf_"+i,64,32,1+i*.7f,-3.8f+i*.9f,-2.7f,2.4f,4.2f,5.3f,PartPose.rotation(0,.12f,-.18f));
        }
        cloak(r,11.5f,15,5);frontPanels(r,3.2f,8,64,32);
        piece(r.body,"seed_pouch",64,32,-5.2f,7,-1.5f,2.6f,3.6f,3.1f);
    }

    private static void nightAssassin(Rig r){
        hood(r.head,true);
        piece(r.head,"lower_face_wrap",64,32,-3.5f,-3.7f,-4.8f,7,3.6f,.8f);
        strap(r.body,"diagonal_harness",-1,0,-2.75f,1.3f,10,.65f,0,0,.43f);
        plate(r.right,"low_pauldron",-2.2f,-.3f,-2.7f,4.3f,3,4.7f,0,0,.22f);
        piece(r.right,"forearm_rail",0,96,-3.45f,3,-2.65f,.8f,5.8f,1.2f);
        for(int i=0;i<3;i++)piece(r.right,"brace_segment_"+i,96,0,-3.7f,3.5f+i*1.5f,-1.7f,.55f,.5f,3.4f);
        piece(r.body,"back_canister",96,0,2.9f,5.2f,2.2f,1.4f,5,1.7f,PartPose.rotation(0,0,-.2f));
        cloak(r,7,10,6);frontPanels(r,2.8f,5,64,32);
    }

    private static void ruinsBastion(Rig r){
        helmetSides(r.head);
        piece(r.head,"broad_brow",0,96,-5,-9,-4.8f,10,2.2f,9.3f);
        cheeks(r.head,0,64);
        for(int i=0;i<3;i++)strap(r.head,"jaw_grille_"+i,-2.4f+i*1.8f,-3.9f,-5.2f,.6f,3,.75f);
        plate(r.body,"bastion_shell",0,4.3f,-3.3f,10.4f,8.9f,1.6f,0,0,0);
        shoulder(r.left,true,0,64,6.2f);shoulder(r.right,false,0,64,4.8f);
        plate(r.left,"forearm_bastion",3.2f,4.4f,-3.3f,3.8f,9,1.4f,0,0,-.08f);
        for(int side:new int[]{-1,1})trim(r.body,"shell_rail_"+side,side*3.8f-.35f,1,-3.65f,.7f,6.8f,.6f);
        piece(r.body,"rear_bracket",0,96,-3.8f,.5f,2,7.6f,8,2.2f);
        cloak(r,8.5f,7,1);frontPanels(r,4.5f,6,0,64);knees(r,0,64,4.8f);
    }

    private static void furnaceLord(Rig r){
        helmetSides(r.head);cheeks(r.head,0,96);
        piece(r.head,"sealed_dome",0,96,-4.5f,-8.8f,-4.1f,9,1.4f,8.2f);
        for(int side:new int[]{-1,1}){
            piece(r.head,"breather_"+side,96,0,side*2.65f-.75f,-3.9f,-5.25f,1.5f,2.7f,1.3f);
            piece(r.body,"heat_stack_"+side,0,96,side*4.2f-1,-3.5f,2.3f,2,10,2.5f,PartPose.rotation(.13f,0,side*.05f));
            for(int i=0;i<3;i++)strap(r.body,"stack_vent_"+side+"_"+i,side*4.2f-.65f,-2+i*2.1f,4.7f,1.3f,.65f,.3f);
        }
        plate(r.body,"heat_shield",0,4.4f,-3.25f,9.2f,8.5f,1.3f,0,0,0);
        for(int i=0;i<3;i++)strap(r.body,"front_vent_"+i,-2.7f+i*2.4f,1.8f,-3.8f,.6f,4.7f,.3f);
        trim(r.body,"reactor_bezel",-1.4f,3,-4.1f,2.8f,3,1);
        shoulder(r.right,false,0,96,4.7f);shoulder(r.left,true,0,96,4.7f);
        frontPanels(r,4.2f,5,0,64);knees(r,0,96,4.5f);
    }

    private static void marshHermit(Rig r){
        hood(r.head,false);
        piece(r.head,"beard",64,32,-2,-2.4f,-4.35f,4,4.2f,.75f);
        piece(r.body,"overlapping_robe",64,32,-1.1f,-.1f,-2.7f,2.2f,11,.75f,PartPose.rotation(0,0,-.3f));
        strap(r.body,"satchel_strap",1.1f,0,-2.85f,.8f,10,.45f,0,0,.42f);
        piece(r.body,"travel_pouch",64,32,3.7f,7,-1.5f,2.8f,4.3f,3);
        piece(r.left,"staff_upper",0,96,.4f,-12,-3,1.2f,17,1.2f);
        piece(r.left,"staff_lower",0,96,.4f,5,-3,1.2f,17,1.2f);
        for(int y:new int[]{-8,3,9})strap(r.left,"staff_binding_"+y,.2f,y,-3.2f,1.6f,.6f,1.6f);
        cloak(r,10.8f,19,7);frontPanels(r,4.1f,11,64,32);
    }

    private static void mirrorSeer(Rig r){
        hood(r.head,false);
        for(int side:new int[]{-1,1}){
            piece(r.head,"mask_side_"+side,0,96,side*3.15f-.4f,-5.9f,-4.9f,.8f,6,.6f);
            piece(r.body,"fan_rib_"+side,0,96,-.5f,-4.5f,0,1,9,1,PartPose.offsetAndRotation(side*3.6f,-.8f,3,.05f,0,side*.53f));
        }
        piece(r.head,"mask_spine",0,96,-.4f,-6.2f,-5.1f,.8f,6.2f,.7f);
        piece(r.body,"folded_collar",64,32,-5.5f,-1.5f,2,11,4,1.8f);
        trim(r.body,"pendant",-.8f,2.3f,-3.1f,1.6f,3.1f,.7f);
        cloak(r,13,20,8);frontPanels(r,4.7f,12,64,32);
        piece(r.left,"wide_sleeve_cuff",64,32,-1.7f,4,-2.7f,5.4f,5,5.4f);
    }

    private static void templeSentinel(Rig r){
        helmetSides(r.head);
        piece(r.head,"forehead_ridge",0,96,-.6f,-8.8f,-4.9f,1.2f,4.4f,.7f);
        piece(r.head,"jaw_guard",0,96,-3.1f,-2.2f,-4.9f,6.2f,1.3f,.7f);
        for(int side:new int[]{-1,1}){
            var support=piece(r.head,"halo_side_"+side,0,96,-.5f,-7,0,1,7.8f,1.2f,
                    PartPose.offsetAndRotation(side*4.4f,-7.3f,1.8f,0,0,side*.28f));
            piece(support,"halo_arch",0,96,-.5f,-4,0,1,4.7f,1.3f,
                    PartPose.offsetAndRotation(0,-6.5f,0,0,0,-side*1.05f));
        }
        plate(r.body,"ceremonial_left",-2.5f,3.6f,-3,3.5f,6.8f,.9f,0,0,-.12f);
        plate(r.body,"ceremonial_right",2.5f,3.6f,-3,3.5f,6.8f,.9f,0,0,.12f);
        trim(r.body,"central_sash",-1,1,-3.4f,2,9,.6f);
        shoulder(r.right,false,0,96,4.4f);shoulder(r.left,true,0,96,4.4f);
        cloak(r,10,11,1);frontPanels(r,3.5f,12,64,32);knees(r,0,96,4.1f);
    }

    private static void relicCustodian(Rig r){
        helmetSides(r.head);
        piece(r.head,"split_crest_left",0,96,-2.6f,-12.5f,-1.2f,1.2f,5,2.4f,PartPose.rotation(-.12f,0,-.1f));
        piece(r.head,"split_crest_right",0,96,1.4f,-12.5f,-1.2f,1.2f,5,2.4f,PartPose.rotation(-.12f,0,.1f));
        piece(r.head,"long_faceplate",0,96,-.7f,-4.3f,-5.15f,1.4f,5.2f,.8f);
        cheeks(r.head,0,96);
        for(int side:new int[]{-1,1}){
            trim(r.body,"rib_frame_"+side,side*3.3f-.45f,.5f,-2.9f,.9f,8.6f,1.1f);
            piece(r.body,"reliquary_rail_"+side,0,96,side*2.6f-.5f,-1.5f,3,1,13,1.5f);
        }
        piece(r.body,"reliquary_core",96,96,-1.5f,1.2f,3,3,7,2.1f);
        piece(r.body,"reliquary_top",0,96,-3.3f,-1.8f,2.9f,6.6f,1.4f,2);
        piece(r.left,"emitter_brace",0,96,-1.7f,3.7f,-3.1f,5.4f,4.7f,6.2f);
        for(int i=0;i<3;i++)trim(r.left,"brace_lamella_"+i,-1.9f,4.2f+i*1.35f,-3.4f,5.8f,.6f,.4f);
        cloak(r,9,19,2);frontPanels(r,3.1f,12,64,32);
    }

    private static void helmetSides(PartDefinition head){
        piece(head,"helmet_left",0,96,-4.6f,-7.6f,-3.5f,1,7.4f,7.8f);
        piece(head,"helmet_right",0,96,3.6f,-7.6f,-3.5f,1,7.4f,7.8f);
        piece(head,"helmet_back",0,96,-4.5f,-8.4f,3.5f,9,8.4f,1.1f);
    }
    private static void cheeks(PartDefinition head,int u,int v){
        piece(head,"cheek_left",u,v,-3.5f,-4.5f,-4.9f,2.5f,4.3f,.8f,PartPose.rotation(0,0,.08f));
        piece(head,"cheek_right",u,v,1,-4.5f,-4.9f,2.5f,4.3f,.8f,PartPose.rotation(0,0,-.08f));
    }
    private static void hood(PartDefinition head,boolean low){
        piece(head,"hood_roof",64,32,-4.8f,low?-8.1f:-9,-4.7f,9.6f,1.2f,9.2f,PartPose.rotation(.04f,0,0));
        piece(head,"hood_back",64,32,-4.8f,-7.8f,3.4f,9.6f,8.8f,1.4f);
        piece(head,"hood_left",64,32,-4.8f,-7.7f,-4.2f,1.2f,8.5f,8.6f);
        piece(head,"hood_right",64,32,3.6f,-7.7f,-4.2f,1.2f,8.5f,8.6f);
    }
    private static void cloak(Rig r,float width,float length,int cut){
        piece(r.cape,"shoulder_fabric",64,64,-width/2,-.5f,0,width,7.7f,.8f);
        var hem=r.cape.addOrReplaceChild("hem",CubeListBuilder.create(),PartPose.offset(0,7.1f,.1f));
        float remaining=Math.max(0,length-7.1f);
        if(remaining>0){
            float left=cut==3?width*.32f:width*.48f,right=cut==6?width*.29f:width*.48f;
            piece(hem,"left_panel",64,64,-width/2,0,0,left,Math.max(1,remaining-(cut%3)),.7f,PartPose.rotation(0,-.025f,-.025f));
            piece(hem,"right_panel",64,64,width/2-right,0,0,right,remaining,.7f,PartPose.rotation(0,.025f,.025f));
        }
    }
    private static void frontPanels(Rig r,float width,float length,int u,int v){
        piece(r.tabardLeft,"fabric",u,v,-width/2,0,0,width,length,.7f);
        piece(r.tabardRight,"fabric",u,v,-width/2,0,0,width,Math.max(1,length-1),.7f);
    }
    private static void shoulder(PartDefinition arm,boolean left,int u,int v,float width){
        float x=left?-.8f:.8f-width;
        piece(arm,"shoulder_cap",u,v,x,-3.2f,-2.8f,width,3.2f,5.6f,PartPose.rotation(0,0,left?-.12f:.12f));
        piece(arm,"shoulder_lip",u,v,x-.1f,-.7f,-2.9f,width+.2f,1,5.8f);
    }
    private static void knees(Rig r,int u,int v,float width){
        for(var leg:new PartDefinition[]{r.leftLeg,r.rightLeg})piece(leg,"knee_plate",u,v,-width/2,4.4f,-2.8f,width,2.7f,1.2f);
    }
    private static PartDefinition plate(PartDefinition parent,String name,float x,float y,float z,float w,float h,float d,float rx,float ry,float rz){
        var panel=piece(parent,name,0,64,-w/2,-h/2,0,w,h,d,PartPose.offsetAndRotation(x,y,z,rx,ry,rz));
        piece(panel,"raised_inset",0,64,-w/2+.5f,-h/2+.5f,-.35f,w-1,h-1,.35f);
        for(int side:new int[]{-1,1})piece(panel,"rivet_"+side,96,0,side*(w/2-.65f)-.2f,-h/2+.5f,-.55f,.4f,.4f,.25f);
        return panel;
    }
    private static void saber(PartDefinition arm,BossKind kind){
        var grip=arm.addOrReplaceChild("hilt",CubeListBuilder.create(),PartPose.offset(-1,8.4f,0));
        piece(grip,"grip_core",96,0,-.64f,-.64f,0,1.28f,1.28f,4.2f);
        sleeve(grip,"emitter",1.03f,-1.5f,1.2f);
        sleeve(grip,"pommel",.85f,4,.65f);
        for(int i=0;i<4;i++)sleeve(grip,"grip_ring_"+i,.78f,.35f+i*.85f,.22f);
        trim(grip,"activation_stud",.7f,-.25f,2, .4f,.5f,.8f);
        if(kind==BossKind.RELIC_LORD||kind==BossKind.TEMPLE_GUARDIAN)piece(grip,"metal_guard",0,96,-2.8f,-.35f,-1,5.6f,.7f,.7f);
    }
    private static void sleeve(PartDefinition parent,String name,float radius,float z,float length){
        var ring=parent.addOrReplaceChild(name,CubeListBuilder.create(),PartPose.ZERO);
        for(int i=0;i<8;i++){
            float angle=(float)(i*Math.PI/4),width=radius*.82f;
            piece(ring,"facet_"+i,0,64,-width/2,-.14f,0,width,.28f,length,
                    PartPose.offsetAndRotation((float)Math.cos(angle)*radius,(float)Math.sin(angle)*radius,z,0,0,angle+(float)Math.PI/2));
        }
    }
    private static void trim(PartDefinition p,String n,float x,float y,float z,float w,float h,float d){piece(p,n,96,96,x,y,z,w,h,d);}
    private static void strap(PartDefinition p,String n,float x,float y,float z,float w,float h,float d){piece(p,n,96,0,x,y,z,w,h,d);}
    private static void strap(PartDefinition p,String n,float x,float y,float z,float w,float h,float d,float rx,float ry,float rz){piece(p,n,96,0,x,y,z,w,h,d,PartPose.rotation(rx,ry,rz));}
    private static PartDefinition piece(PartDefinition p,String n,int u,int v,float x,float y,float z,float w,float h,float d){return piece(p,n,u,v,x,y,z,w,h,d,PartPose.ZERO);}
    private static PartDefinition piece(PartDefinition p,String n,int u,int v,float x,float y,float z,float w,float h,float d,PartPose pose){
        return p.addOrReplaceChild(n,CubeListBuilder.create().texOffs(u,v).addBox(x,y,z,w,h,d),pose);
    }
    private BossCostumeParts(){}
}
