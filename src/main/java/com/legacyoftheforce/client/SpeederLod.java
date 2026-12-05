package com.legacyoftheforce.client;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
/** One batched cuboid per occupied module, without baking or rendering item models. */
final class SpeederLod {
    private static final ResourceLocation MATERIAL=ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");
    private static final int[][] FACES={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}};
    private static final float[][] NORMALS={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
    private static final int[][] CORNERS={{-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1}};
    static void render(String kind,int primary,int secondary,boolean damaged,PoseStack poses,MultiBufferSource buffers,int light){
        boolean seat=kind.startsWith("seat"),plate=kind.startsWith("chassis")||kind.equals("armor_plate")||kind.equals("body_cowling");
        float x=seat?.23f:.44f,y=plate?.12f:seat?.45f:.3f,z=seat?.35f:.44f;
        int rgb=seat||kind.contains("engine")||kind.contains("thruster")?secondary:primary;
        if(damaged)rgb=((rgb&0xfefefe)>>1)+0x303030;
        var target=buffers.getBuffer(RenderType.entitySolid(MATERIAL));var pose=poses.last();
        for(int face=0;face<6;face++)for(int n=0;n<4;n++){var at=CORNERS[FACES[face][n]];var normal=NORMALS[face];target.addVertex(pose,at[0]*x,at[1]*y,at[2]*z).setColor(0xff000000|rgb).setUv(n==1||n==2?1:0,n>=2?1:0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,normal[0],normal[1],normal[2]);}
    }
    private SpeederLod(){}
}
