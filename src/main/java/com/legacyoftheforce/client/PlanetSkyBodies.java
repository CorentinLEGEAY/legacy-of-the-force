package com.legacyoftheforce.client;

import com.legacyoftheforce.planets.PlanetId;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/** Original distant celestial vistas. Two unlit sky quads, no entities, hitboxes or world light. */
@EventBusSubscriber(modid="legacyoftheforce",value=Dist.CLIENT)
public final class PlanetSkyBodies {
    private static final Map<PlanetId,ResourceLocation> TEXTURES=new EnumMap<>(PlanetId.class);
    static {for(var planet:PlanetId.values())TEXTURES.put(planet,ResourceLocation.fromNamespaceAndPath("legacyoftheforce","textures/environment/"+planet.key()+"_body.png"));}
    @SubscribeEvent public static void sky(RenderLevelStageEvent event){
        var mc=Minecraft.getInstance();var level=mc.level;
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_SKY||level==null||!ClientConfig.PLANET_ATMOSPHERE.get()
                ||event.getCamera().getFluidInCamera()!=FogType.NONE||mc.player==null
                ||mc.player.hasEffect(MobEffects.BLINDNESS)||mc.player.hasEffect(MobEffects.DARKNESS))return;
        PlanetId planet=null;for(var candidate:TEXTURES.keySet())if(candidate.dimension().equals(level.dimension())){planet=candidate;break;}
        if(planet==null)return;
        var previousShader=RenderSystem.getShader();int previousTexture=RenderSystem.getShaderTexture(0);
        float rain=1-level.getRainLevel(event.getPartialTick().getGameTimeDeltaPartialTick(false));
        float alpha=rain*(planet==PlanetId.DAGOBAH?.3f:planet==PlanetId.MUSTAFAR?.6f:.8f);
        var matrix=new Matrix4f(event.getModelViewMatrix()).rotateY((float)Math.toRadians(45));
        try {
            RenderSystem.depthMask(false);RenderSystem.disableCull();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);RenderSystem.setShaderTexture(0,TEXTURES.get(planet));
            float radius=planet==PlanetId.ENDOR?28:planet==PlanetId.JEDHA?21:planet==PlanetId.TATOOINE?10:17;
            quad(matrix,-17,27,-160,radius,alpha);
            if(planet==PlanetId.TATOOINE)quad(matrix,8,36,-160,7,alpha*.8f);
        } finally {
            RenderSystem.depthMask(true);RenderSystem.disableBlend();RenderSystem.enableCull();
            RenderSystem.setShaderTexture(0,previousTexture);RenderSystem.setShader(()->previousShader);
        }
    }
    private static void quad(Matrix4f matrix,float x,float y,float z,float radius,float alpha){
        var buffer=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        buffer.addVertex(matrix,x-radius,y-radius,z).setUv(0,1).setColor(1f,1f,1f,alpha);
        buffer.addVertex(matrix,x+radius,y-radius,z).setUv(1,1).setColor(1f,1f,1f,alpha);
        buffer.addVertex(matrix,x+radius,y+radius,z).setUv(1,0).setColor(1f,1f,1f,alpha);
        buffer.addVertex(matrix,x-radius,y+radius,z).setUv(0,0).setColor(1f,1f,1f,alpha);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }
    private PlanetSkyBodies(){}
}
