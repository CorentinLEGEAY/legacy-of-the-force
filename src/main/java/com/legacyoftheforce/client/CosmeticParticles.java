package com.legacyoftheforce.client;
import com.legacyoftheforce.core.api.VisualEffects;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
/** Original steady particles. Density affects only these cosmetic types, not boss warnings. */
final class CosmeticParticles extends TextureSheetParticle {
    private final SpriteSet sprites;
    private CosmeticParticles(ClientLevel level,double x,double y,double z,double dx,double dy,double dz,SpriteSet sprites,boolean wake){
        super(level,x,y,z,dx,dy,dz);this.sprites=sprites;xd=dx;yd=dy;zd=dz;lifetime=wake?14:8;quadSize=wake?.07f:.035f;gravity=0;friction=.88f;hasPhysics=false;
        if(ClientConfig.REDUCED_MOTION.get()){xd=0;yd=0;zd=0;lifetime=6;}
        setColor(wake?.35f:.65f,wake?.7f:.8f,1f);setSpriteFromAge(sprites);
    }
    @Override public ParticleRenderType getRenderType(){return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;}
    @Override public void tick(){super.tick();if(isAlive())setSpriteFromAge(sprites);alpha=Math.max(0,1-age/(float)lifetime)*.65f;}
    static void register(RegisterParticleProvidersEvent event){
        event.registerSpriteSet(VisualEffects.FORCE_ARC.get(),sprites->(type,level,x,y,z,dx,dy,dz)->level.random.nextDouble()<VisualQuality.particles()?new CosmeticParticles(level,x,y,z,dx,dy,dz,sprites,false):null);
        event.registerSpriteSet(VisualEffects.SPEEDER_WAKE.get(),sprites->(type,level,x,y,z,dx,dy,dz)->level.random.nextDouble()<VisualQuality.particles()?new CosmeticParticles(level,x,y,z,dx,dy,dz,sprites,true):null);
    }
}
