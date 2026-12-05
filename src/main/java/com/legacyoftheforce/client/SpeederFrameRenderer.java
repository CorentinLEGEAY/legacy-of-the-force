package com.legacyoftheforce.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.ResourceLocation;

/** Cosmetic structural supports, cached with the server-owned plan. No mass, hitbox or driving logic. */
final class SpeederFrameRenderer {
    record Point(float x,float y,float z) {}
    record Box(float x0,float y0,float z0,float x1,float y1,float z1,boolean pad) {}
    private static final ResourceLocation STEEL=ResourceLocation.fromNamespaceAndPath("legacyoftheforce","item/precision/gunmetal_surface");
    private static final ResourceLocation ALLOY=ResourceLocation.fromNamespaceAndPath("legacyoftheforce","item/precision/alloy_surface");
    private static final int[][] FACES={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}};
    private static final int[][] NORMALS={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
    private static final int[][] CORNERS={{0,0,0},{1,0,0},{1,1,0},{0,1,0},{0,0,1},{1,0,1},{1,1,1},{0,1,1}};

    static List<Box> layout(List<Point> points){
        if(points.size()<2||points.size()>128)return List.of();
        var result=new ArrayList<Box>();int root=0;
        for(int i=1;i<points.size();i++)if(points.get(i).y()<points.get(root).y())root=i;
        var connected=new boolean[points.size()];connected[root]=true;
        // A sparse support tree follows the actual module centres. Orthogonal
        // members stay below the deck, with posts rising into upper hardpoints.
        for(int count=1;count<points.size();count++){
            int from=-1,to=-1;float best=Float.POSITIVE_INFINITY;
            for(int i=0;i<points.size();i++)if(connected[i])for(int j=0;j<points.size();j++)if(!connected[j]){
                var a=points.get(i);var b=points.get(j);
                float d=(a.x-b.x)*(a.x-b.x)+(a.y-b.y)*(a.y-b.y)+(a.z-b.z)*(a.z-b.z);
                if(d<best){best=d;from=i;to=j;}
            }
            if(to<0)break;
            var a=points.get(from);var b=points.get(to);connected[to]=true;
            if(a.y>b.y){var swap=a;a=b;b=swap;}
            var corner=new Point(b.x,a.y,a.z);var below=new Point(b.x,a.y,b.z);
            beam(result,a,corner);beam(result,corner,below);beam(result,below,b);
        }
        for(var p:points)result.add(new Box(p.x-.09f,p.y-.03f,p.z-.09f,p.x+.09f,p.y+.03f,p.z+.09f,true));
        return List.copyOf(result);
    }
    private static void beam(List<Box> boxes,Point a,Point b){
        if(Math.abs(a.x-b.x)+Math.abs(a.y-b.y)+Math.abs(a.z-b.z)<.001f)return;
        float r=.035f;
        boxes.add(new Box(Math.min(a.x,b.x)-r,Math.min(a.y,b.y)-r,Math.min(a.z,b.z)-r,
                Math.max(a.x,b.x)+r,Math.max(a.y,b.y)+r,Math.max(a.z,b.z)+r,false));
    }
    static void render(List<Box> boxes,PoseStack poses,MultiBufferSource buffers,int light){
        var atlas=Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        var steel=atlas.apply(STEEL);var alloy=atlas.apply(ALLOY);
        var target=buffers.getBuffer(PrecisionMaterialRenderTypes.metal());var pose=poses.last();
        for(var box:boxes){
            var sprite=box.pad?alloy:steel;
            for(int face=0;face<6;face++)for(int n=0;n<4;n++){
                var corner=CORNERS[FACES[face][n]];var normal=NORMALS[face];
                target.addVertex(pose,corner[0]==0?box.x0:box.x1,corner[1]==0?box.y0:box.y1,corner[2]==0?box.z0:box.z1)
                        .setColor(0xffffffff).setUv(n==1||n==2?sprite.getU1():sprite.getU0(),n>=2?sprite.getV1():sprite.getV0())
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,normal[0],normal[1],normal[2]);
            }
        }
    }
    private SpeederFrameRenderer(){}
}
