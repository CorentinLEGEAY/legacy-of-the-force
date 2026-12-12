package com.legacyoftheforce.client;

import com.legacyoftheforce.bosses.BossKind;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Authored 128px UV layout shared by twelve distinct, articulated costumes. */
final class IlumBossModel {
    static ModelPart bake(BossKind kind) {
        var mesh=new MeshDefinition();var root=mesh.getRoot();
        var head=root.addOrReplaceChild("head",cube(0,0,-4,-8,-4,8,8,8),PartPose.ZERO);
        head.addOrReplaceChild("visor",cube(112,0,-3,-5,-4.06f,6,1,0),PartPose.ZERO);
        var body=root.addOrReplaceChild("body",cube(16,16,-4,0,-2,8,12,4),PartPose.ZERO);
        body.addOrReplaceChild("belt",cube(96,0,-4.3f,8,-2.4f,8.6f,2,4.8f),PartPose.ZERO);
        body.addOrReplaceChild("clasp",cube(96,96,-1,2,-3.45f,2,3,1),PartPose.ZERO);
        var right=root.addOrReplaceChild("right_arm",cube(40,16,-3,-2,-2,4,12,4),PartPose.offset(-5,2,0));
        var left=root.addOrReplaceChild("left_arm",cube(40,16,-1,-2,-2,4,12,4),PartPose.offset(5,2,0));
        right.addOrReplaceChild("gauntlet",cube(0,64,-3.3f,5,-2.3f,4.6f,4,4.6f),PartPose.ZERO);
        left.addOrReplaceChild("gauntlet",cube(0,64,-1.3f,5,-2.3f,4.6f,4,4.6f),PartPose.ZERO);
        right.addOrReplaceChild("hilt",cube(96,0,-1.8f,7.6f,-.5f,1.6f,1.6f,4).addBox(-2.2f,7.2f,-1.6f,2.4f,2.4f,1.4f),PartPose.ZERO);
        right.addOrReplaceChild("blade",cube(0,0,-1.4f,8,-18,.8f,.8f,18),PartPose.ZERO);
        right.addOrReplaceChild("blade_core",cube(0,0,-1.17f,8.23f,-18.04f,.34f,.34f,18.04f),PartPose.ZERO);
        right.addOrReplaceChild("blade_halo",cube(0,0,-1.75f,7.65f,-18.15f,1.5f,1.5f,18.15f),PartPose.ZERO);
        for(boolean l:new boolean[]{true,false}){
            var leg=root.addOrReplaceChild(l?"left_leg":"right_leg",cube(0,32,-2,0,-2,4,12,4),PartPose.offset(l?1.9f:-1.9f,12,0));
            leg.addOrReplaceChild("boot",cube(0,64,-2.2f,7,-2.7f,4.4f,5,5),PartPose.ZERO);
        }
        boolean heavy=kind==BossKind.GUARDIAN||kind==BossKind.RUINS_PROTECTOR||kind==BossKind.TEMPLE_GUARDIAN;
        if(heavy){
            body.addOrReplaceChild("breastplate",cube(0,64,-4.6f,.2f,-3.2f,9.2f,7,2),PartPose.ZERO);
            right.addOrReplaceChild("pauldron",cube(0,64,-4,-3,-3,6,4,6),PartPose.rotation(0,0,.12f));
            left.addOrReplaceChild("pauldron",cube(0,64,-2,-3,-3,6,4,6),PartPose.rotation(0,0,-.12f));
        }else{
            right.addOrReplaceChild("shoulder",cube(64,32,-3.5f,-2.4f,-2.5f,5,4,5),PartPose.ZERO);
        }
        root.addOrReplaceChild("cape",cube(64,64,-5,-1,0,10,16,1),PartPose.offsetAndRotation(0,1,2.5f,.12f,0,0));
        root.addOrReplaceChild("tabard_left",cube(64,32,-2,0,-.5f,4,9,1),PartPose.offset(2.4f,10,-2.5f));
        root.addOrReplaceChild("tabard_right",cube(64,32,-2,0,-.5f,4,9,1),PartPose.offset(-2.4f,10,-2.5f));
        switch(kind){
            case GUARDIAN -> {hood(head);head.addOrReplaceChild("crystal_crest",cube(96,96,-1,-11,-1,2,4,2),PartPose.rotation(0,0,.15f));}
            case FROST_LORD -> {crown(head,5);body.addOrReplaceChild("frost_cuirass",cube(0,64,-5,-1,-3,10,6,6),PartPose.ZERO);}
            case WANDERING_KNIGHT -> {hood(head);body.addOrReplaceChild("sash",cube(64,32,-1,0,-3,2,10,1),PartPose.rotation(0,0,-.38f));body.addOrReplaceChild("satchel",cube(96,96,3,7,-3,3,4,3),PartPose.ZERO);}
            case DESERT_EXILE -> {hood(head);mask(head);head.addOrReplaceChild("turban",cube(0,96,-5,-9,-5,10,3,10),PartPose.ZERO);left.addOrReplaceChild("sand_mantle",cube(64,32,-2,-3,-3,6,6,6),PartPose.ZERO);}
            case NATURE_KEEPER -> {crown(head,3);body.addOrReplaceChild("bark",cube(0,64,-4.5f,1,-2.8f,9,6,1.5f),PartPose.ZERO);head.addOrReplaceChild("antler_left",cube(96,96,4,-13,0,1,6,1).addBox(4,-13,-2,1,1,3),PartPose.rotation(0,0,-.2f));head.addOrReplaceChild("antler_right",cube(96,96,-5,-13,0,1,6,1).addBox(-5,-13,-2,1,1,3),PartPose.rotation(0,0,.2f));}
            case NIGHT_ASSASSIN -> {hood(head);mask(head);right.addOrReplaceChild("blade_brace",cube(96,0,-3.5f,3,-2.5f,1,5,1),PartPose.ZERO);body.addOrReplaceChild("bandolier",cube(96,0,-1,0,-2.6f,2,10,1),PartPose.rotation(0,0,.48f));}
            case RUINS_PROTECTOR -> {helmet(head);body.addOrReplaceChild("vented_plate",cube(96,96,-2,1,-3.4f,4,6,1),PartPose.ZERO);}
            case FLAME_LORD -> {mask(head);crown(head,2);right.addOrReplaceChild("obsidian_spike",cube(0,96,-4,-6,-2,2,5,4),PartPose.rotation(0,0,.18f));left.addOrReplaceChild("obsidian_spike",cube(0,96,2,-6,-2,2,5,4),PartPose.rotation(0,0,-.18f));}
            case FORCE_HERMIT -> {hood(head);head.addOrReplaceChild("beard",cube(64,32,-2,-2,-4.4f,4,5,1),PartPose.ZERO);body.addOrReplaceChild("pouch",cube(96,96,3,7,-3,3,4,3),PartPose.ZERO);left.addOrReplaceChild("staff",cube(96,32,.4f,-13,-3,1.2f,35,1.2f),PartPose.ZERO);}
            case ILLUSION_MASTER -> {hood(head);mask(head);head.addOrReplaceChild("mirror_fan",cube(0,96,-6,-11,2,12,4,2),PartPose.ZERO);body.addOrReplaceChild("talisman",cube(96,96,-1,2,-3,2,3,1),PartPose.ZERO);}
            case TEMPLE_GUARDIAN -> {helmet(head);head.addOrReplaceChild("crest",cube(96,96,-.7f,-13,-2,1.4f,5,5),PartPose.ZERO);body.addOrReplaceChild("tabard",cube(64,32,-2,0,-3.5f,4,15,1),PartPose.ZERO);}
            case RELIC_LORD -> {mask(head);crown(head,4);body.addOrReplaceChild("reliquary",cube(96,96,-2,2,-3.5f,4,4,2),PartPose.ZERO);left.addOrReplaceChild("relic_bracer",cube(0,96,-2,3,-3,6,4,6),PartPose.ZERO);}
        }
        boolean masked=kind.dark()||kind==BossKind.GUARDIAN||kind==BossKind.RUINS_PROTECTOR||kind==BossKind.TEMPLE_GUARDIAN;
        if(masked)mask(head);
        head.addOrReplaceChild("eyes",masked?cube(112,0,-2.5f,-5.5f,-4.86f,1.5f,.5f,.08f).addBox(1,-5.5f,-4.86f,1.5f,.5f,.08f):CubeListBuilder.create(),PartPose.ZERO);
        if(heavy)body.addOrReplaceChild("armour_trim",cube(96,16,-4.5f,.5f,-3.25f,9,.7f,.15f),PartPose.ZERO);
        return LayerDefinition.create(mesh,128,128).bakeRoot();
    }
    private static CubeListBuilder cube(int u,int v,float x,float y,float z,float w,float h,float d){return CubeListBuilder.create().texOffs(u,v).addBox(x,y,z,w,h,d);}
    private static void hood(PartDefinition head){head.addOrReplaceChild("hood",cube(64,32,-4.6f,-8.6f,-4.5f,9.2f,1,9).addBox(-4.6f,-7.6f,3.5f,9.2f,8,1).addBox(-4.6f,-7.6f,-4,1,7,8).addBox(3.6f,-7.6f,-4,1,7,8),PartPose.ZERO);}
    private static void mask(PartDefinition head){
        head.addOrReplaceChild("mask",cube(96,64,-3.4f,-6.5f,-4.7f,6.8f,6,1),PartPose.ZERO);
        head.addOrReplaceChild("respirator",cube(96,0,-1,-3.7f,-5.1f,2,3,1).addBox(-3.9f,-4.5f,-4.6f,1,4,1).addBox(2.9f,-4.5f,-4.6f,1,4,1),PartPose.ZERO);
    }
    private static void helmet(PartDefinition head){head.addOrReplaceChild("helmet",cube(0,96,-4.7f,-9,-4.7f,9.4f,2,9.4f).addBox(-4.7f,-7,-3,1,7,7).addBox(3.7f,-7,-3,1,7,7),PartPose.ZERO);}
    private static void crown(PartDefinition head,int points){var crown=cube(0,96,-4.5f,-9,-4.5f,9,2,9);for(int i=0;i<points;i++)crown.addBox(-4+i*8f/Math.max(1,points-1),-12-(i%2),-2,1.3f,4,3);head.addOrReplaceChild("crown",crown,PartPose.ZERO);}
    private IlumBossModel(){}
}
