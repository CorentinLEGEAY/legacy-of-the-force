package com.legacyoftheforce.client;

import com.legacyoftheforce.lightsaber.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.client.extensions.common.*;

/** Draws the actual part IDs. Render stacks are transient and never enter inventories or saves. */
public final class CompositeSaberRenderer extends BlockEntityWithoutLevelRenderer {
    private CompositeSaberRenderer(){super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),Minecraft.getInstance().getEntityModels());}
    public static void register(RegisterClientExtensionsEvent event){event.registerItem(new IClientItemExtensions(){
        private CompositeSaberRenderer renderer;
        @Override public BlockEntityWithoutLevelRenderer getCustomRenderer(){if(renderer==null)renderer=new CompositeSaberRenderer();return renderer;}
    },SaberContent.SABER.get());}
    @Override public void renderByItem(ItemStack stack,ItemDisplayContext context,PoseStack poses,MultiBufferSource buffers,int light,int overlay){
        var data=stack.get(SaberContent.ASSEMBLY.get());if(data==null||!data.supported())data=SaberData.create(new java.util.UUID(0,0),SaberContent.plan(0));
        var appearance=data.appearance().orElseThrow();var type=data.type();boolean gui=context==ItemDisplayContext.GUI;float extension=gui||context==ItemDisplayContext.NONE?0:SaberBladeRenderer.extension(data);float scale=gui?1: .6f;if(type==SaberType.SHORT)scale*=.8f;
        poses.pushPose();poses.translate(.5,.5,.5);poses.scale(scale,scale,scale);poses.translate(-.5,-.5,-.5);
        for(var entry:data.parts().orElseThrow().entrySet()){
            if(entry.getKey()==SaberSlot.CIRCUIT)continue;
            poses.pushPose();if(type==SaberType.CURVED&&upper(entry.getKey()))curve(poses);
            part(entry.getValue(),entry.getKey(),appearance,poses,buffers,light,overlay);poses.popPose();
        }
        if(extension>0){poses.pushPose();if(type==SaberType.CURVED)curve(poses);blade(poses,buffers,(type==SaberType.SHORT?1.3f:1.8f)*extension,color(data));
            if(type==SaberType.CROSSGUARD){SaberBladeRenderer.render(poses,buffers,.18f,.785f,.5f,.18f-.38f*extension,.785f,.5f,.027f,color(data));SaberBladeRenderer.render(poses,buffers,.82f,.785f,.5f,.82f+.38f*extension,.785f,.5f,.027f,color(data));}poses.popPose();}
        if(type==SaberType.DOUBLE){poses.pushPose();poses.translate(.5,11.5/16,.5);poses.mulPose(Axis.ZP.rotationDegrees(180));poses.translate(-.5,0,-.5);
            part(data.secondaryEmitter().orElseThrow(),SaberSlot.EMITTER,appearance,poses,buffers,light,overlay);if(extension>0)blade(poses,buffers,1.8f*extension,color(data));poses.popPose();}
        poses.popPose();
    }
    private static boolean upper(SaberSlot slot){return slot==SaberSlot.CONTROL||slot==SaberSlot.NECK||slot==SaberSlot.EMITTER;}
    private static void curve(PoseStack poses){poses.translate(.5,7.45/16,.5);poses.mulPose(Axis.ZP.rotationDegrees(-22.5f));poses.translate(-.5,-7.45/16,-.5);}
    private static void part(net.minecraft.resources.ResourceLocation id,SaberSlot zone,SaberAppearance appearance,PoseStack poses,MultiBufferSource buffers,int light,int overlay){
        if(SaberContent.partIndex(id)<0)return;poses.pushPose();poses.translate(.5,.5,.5);
        Minecraft.getInstance().getItemRenderer().renderStatic(SaberFinishColors.part(id,zone,appearance),ItemDisplayContext.NONE,light,overlay,poses,buffers,Minecraft.getInstance().level,0);poses.popPose();
    }
    private static int color(SaberData data){var crystal=data.crystal().orElseThrow().tag();var state=crystal.getString("state");if(state.equals("corrupted"))return 0xff3b36;if(state.equals("purified"))return 0xe8faff;
        return switch(crystal.getString("baseKind")){case "yellow"->0xffdb48;case "green"->0x54e881;case "orange"->0xff953e;case "cyan"->0x4fe1ea;case "purple"->0xb27aff;default->0x4c9dff;};}
    private static void blade(PoseStack poses,MultiBufferSource buffers,float length,int color){SaberBladeRenderer.render(poses,buffers,.5f,13.65f/16,.5f,.5f,13.65f/16+length,.5f,.035f,color);}
}
