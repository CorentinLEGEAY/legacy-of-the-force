package com.legacyoftheforce.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.ResourceLocation;

/** Shared bodywork in garage and world; geometry cache is bounded and contains no live entities. */
final class SpeederHullRenderer {
    private static final ResourceLocation SURFACE=ResourceLocation.fromNamespaceAndPath("legacyoftheforce","item/precision/alloy_surface");
    private static final ResourceLocation DARK=ResourceLocation.fromNamespaceAndPath("legacyoftheforce","item/precision/gunmetal_surface");
    private static final Map<List<SpeederHullGeometry.Module>,List<SpeederHullGeometry.Face>> CACHE=new LinkedHashMap<>(16,.75f,true){
        @Override protected boolean removeEldestEntry(Map.Entry<List<SpeederHullGeometry.Module>,List<SpeederHullGeometry.Face>> eldest){return size()>16;}
    };
    static List<SpeederHullGeometry.Face> geometry(List<SpeederHullGeometry.Module> modules){return CACHE.computeIfAbsent(List.copyOf(modules),SpeederHullGeometry::build);}
    static void render(List<SpeederHullGeometry.Face> mesh,int primary,int secondary,int accent,int lighting,boolean powered,PoseStack poses,MultiBufferSource buffers,int light){
        var atlas=Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);var surface=atlas.apply(SURFACE);var dark=atlas.apply(DARK);
        var pose=poses.last();
        for(var face:mesh){
            boolean glow=face.emissive()&&powered;
            var target=buffers.getBuffer(glow?RenderType.entityTranslucentEmissive(TextureAtlas.LOCATION_BLOCKS):face.metal()?PrecisionMaterialRenderTypes.metal():RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));
            var sprite=face.zone()<0?dark:surface;
            int color=0xff000000|switch(face.zone()){case 0->primary;case 1->secondary;case 2->accent;case 3->powered?lighting:0x26333b;default->0x454b50;};
            var a=face.a();var b=face.b();var c=face.c();
            float ux=b.x()-a.x(),uy=b.y()-a.y(),uz=b.z()-a.z(),vx=c.x()-a.x(),vy=c.y()-a.y(),vz=c.z()-a.z();
            float nx=uy*vz-uz*vy,ny=uz*vx-ux*vz,nz=ux*vy-uy*vx,length=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);
            if(length<.000001f)continue;nx/=length;ny/=length;nz/=length;
            for(int i=0;i<4;i++){var p=switch(i){case 0->a;case 1->b;case 2->c;default->face.d();};target.addVertex(pose,p.x(),p.y(),p.z()).setColor(color).setUv(i==1||i==2?sprite.getU1():sprite.getU0(),i>=2?sprite.getV1():sprite.getV0()).setOverlay(OverlayTexture.NO_OVERLAY).setLight(glow?LightTexture.FULL_BRIGHT:light).setNormal(pose,nx,ny,nz);}
        }
    }
    private SpeederHullRenderer(){}
}
