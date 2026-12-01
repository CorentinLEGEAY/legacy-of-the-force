package com.legacyoftheforce.client;

import com.legacyoftheforce.lightsaber.SaberData;
import com.mojang.blaze3d.vertex.*;
import java.util.*;
import net.minecraft.client.renderer.*;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/** Original radial geometry and bounded cosmetic transitions; never changes reach, damage or item data. */
final class SaberBladeRenderer {
    private static final long EXTEND_NANOS=180_000_000L, RETRACT_NANOS=130_000_000L;
    private static final Map<UUID,Transition> TRANSITIONS=new LinkedHashMap<>(256,.75f,true){
        @Override protected boolean removeEldestEntry(Map.Entry<UUID,Transition> entry){return size()>256;}
    };
    private static final class Transition {
        float from,to;long started,duration;
        Transition(long now){started=now;}
        float sample(long now){float t=duration==0?1:Math.clamp((float)((now-started)/(double)duration),0,1);return from+(to-from)*t*t*(3-2*t);}
    }
    static float extension(SaberData data){
        UUID id=data.tag().getUUID("saberId");
        if(data.crystal().isEmpty()){TRANSITIONS.remove(id);return 0;}
        float target=data.active()?1:0;long now=System.nanoTime();
        var transition=TRANSITIONS.get(id);
        if(transition==null){if(target==0)return 0;transition=new Transition(now);TRANSITIONS.put(id,transition);}
        if(ClientConfig.REDUCED_MOTION.get()){transition.from=transition.to=target;transition.duration=0;return target;}
        if(transition.to!=target){transition.from=transition.sample(now);transition.to=target;transition.started=now;transition.duration=target==1?EXTEND_NANOS:RETRACT_NANOS;}
        return transition.sample(now);
    }
    static void render(PoseStack poses,MultiBufferSource buffers,float x0,float y0,float z0,float x1,float y1,float z1,float radius,int color){
        float dx=x1-x0,dy=y1-y0,dz=z1-z0;float length=(float)Math.sqrt(dx*dx+dy*dy+dz*dz);
        if(!Float.isFinite(length)||length<.003f)return;
        int sides=switch(ClientConfig.PROFILE.get()){case VANILLA->8;case ENHANCED->12;case CINEMATIC->16;};
        poses.pushPose();
        try{
            poses.translate(x0,y0,z0);poses.mulPose(new Quaternionf().rotationTo(0,1,0,dx/length,dy/length,dz/length));
            var vertices=buffers.getBuffer(RenderType.lightning());var matrix=poses.last().pose();float halo=VisualQuality.halo();
            if(halo>0)layer(vertices,matrix,radius*2.15f,length+radius*.3f,color,.10f*halo,sides);
            layer(vertices,matrix,radius,length,color,.82f,sides);
            layer(vertices,matrix,radius*.43f,length*.998f,0xf4fbff,1,sides);
        }finally{poses.popPose();}
    }
    private static void layer(VertexConsumer vertices,Matrix4f matrix,float radius,float length,int color,float alpha,int sides){
        float tip=Math.min(radius*2.4f,length*.30f);
        float[] heights={0,Math.min(radius*.65f,length*.1f),length-tip,length-tip*.30f,length};
        float[] widths={.82f,1,1,.62f,0};
        for(int side=0;side<sides;side++){
            double a=side*Math.PI*2/sides,b=(side+1)*Math.PI*2/sides;
            float ax=(float)Math.cos(a),az=(float)Math.sin(a),bx=(float)Math.cos(b),bz=(float)Math.sin(b);
            for(int ring=0;ring<heights.length-1;ring++){
                float lower=radius*widths[ring],upper=radius*widths[ring+1];
                vertex(vertices,matrix,ax*lower,heights[ring],az*lower,color,alpha);
                vertex(vertices,matrix,ax*upper,heights[ring+1],az*upper,color,alpha);
                vertex(vertices,matrix,bx*upper,heights[ring+1],bz*upper,color,alpha);
                vertex(vertices,matrix,bx*lower,heights[ring],bz*lower,color,alpha);
            }
            vertex(vertices,matrix,ax*radius*.82f,0,az*radius*.82f,color,alpha);
            vertex(vertices,matrix,bx*radius*.82f,0,bz*radius*.82f,color,alpha);
            vertex(vertices,matrix,0,0,0,color,alpha);vertex(vertices,matrix,0,0,0,color,alpha);
        }
    }
    private static void vertex(VertexConsumer vertices,Matrix4f matrix,float x,float y,float z,int color,float alpha){vertices.addVertex(matrix,x,y,z).setColor((color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f,alpha);}
    private SaberBladeRenderer(){}
}
