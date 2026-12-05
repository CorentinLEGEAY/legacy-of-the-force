package com.legacyoftheforce.client;

import com.mojang.blaze3d.vertex.*;
import java.io.IOException;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Native single-pass materials. All state, programs and configuration stay on the client. */
@EventBusSubscriber(modid="legacyoftheforce",bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class PrecisionMaterialRenderTypes extends RenderType {
    private static ShaderInstance metalShader,crystalShader;
    private static final RenderType METAL=create("lotf_precision_metal",DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS,1536,true,false,CompositeState.builder()
                    .setShaderState(new ShaderStateShard(()->shader(false)))
                    .setTextureState(new TextureStateShard(TextureAtlas.LOCATION_BLOCKS,false,false))
                    .setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).setCullState(NO_CULL)
                    .createCompositeState(true));
    private static final RenderType CRYSTAL=create("lotf_precision_crystal",DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS,1536,true,true,CompositeState.builder()
                    .setShaderState(new ShaderStateShard(()->shader(true)))
                    .setTextureState(new TextureStateShard(TextureAtlas.LOCATION_BLOCKS,false,false))
                    .setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).setCullState(NO_CULL)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY).createCompositeState(true));
    private static ResourceLocation id(String name){return ResourceLocation.fromNamespaceAndPath("legacyoftheforce",name);}
    public static RenderType metal(){return METAL;}
    static RenderType crystal(){return CRYSTAL;}
    public static boolean programsReady(){return metalShader!=null&&crystalShader!=null&&metalShader.getId()>0&&crystalShader.getId()>0;}
    public static float highlights(){
        var profile=ClientConfig.PROFILE.get();
        return profile==ClientConfig.Profile.VANILLA?0:profile==ClientConfig.Profile.CINEMATIC?1:.65f;
    }
    private static ShaderInstance shader(boolean crystal){
        var shader=crystal?crystalShader:metalShader;
        if(shader==null)return crystal?GameRenderer.getRendertypeEntityTranslucentShader():GameRenderer.getRendertypeEntityCutoutNoCullShader();
        var intensity=shader.getUniform("MaterialHighlights");if(intensity!=null)intensity.set(highlights());
        return shader;
    }
    @SubscribeEvent public static void namedTypes(RegisterNamedRenderTypesEvent event){
        event.register(id("precision_metal"),RenderType.solid(),METAL);
        event.register(id("precision_crystal"),RenderType.translucent(),CRYSTAL);
    }
    @SubscribeEvent public static void shaders(RegisterShadersEvent event)throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),id("precision_metal"),DefaultVertexFormat.NEW_ENTITY),loaded->metalShader=loaded);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),id("precision_crystal"),DefaultVertexFormat.NEW_ENTITY),loaded->crystalShader=loaded);
    }
    private PrecisionMaterialRenderTypes(){super("lotf_materials",DefaultVertexFormat.NEW_ENTITY,VertexFormat.Mode.QUADS,256,false,false,()->{},()->{});}
}
