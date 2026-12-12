package com.legacyoftheforce.client;
import com.legacyoftheforce.lightsaber.SaberWorkshopMenu;
import com.legacyoftheforce.speeder.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemDisplayContext;
/** Geometry is built only from the read-only menu projection, never used to validate a design. */
final class WorkshopPreviewRenderer {
    static void render(AbstractContainerMenu menu,GuiGraphics graphics,float x,float y,float extent,float yaw,float pitch,float zoom){
        var mc=Minecraft.getInstance();var pose=graphics.pose();var outerInverse=new org.joml.Matrix4f(pose.last().pose()).invert();org.joml.Vector3f marker=null;pose.pushPose();
        try{
            pose.translate(x,y,160);pose.mulPose(Axis.XP.rotationDegrees(pitch));pose.mulPose(Axis.YP.rotationDegrees(yaw));
            if(menu instanceof SaberWorkshopMenu saber){float scale=extent*.55f*zoom;pose.scale(scale,-scale,scale);mc.getItemRenderer().renderStatic(saber.preview(),ItemDisplayContext.NONE,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,pose,graphics.bufferSource(),mc.level,0);}
            if(menu instanceof SpeederGarageMenu garage)marker=vehicle(garage,graphics,extent,zoom);
            graphics.flush();
        }finally{pose.popPose();}
        if(marker!=null){marker.mulPosition(outerInverse);int mx=Math.round(marker.x),my=Math.round(marker.y);pose.pushPose();pose.translate(0,0,350);graphics.fill(mx-6,my-2,mx+7,my+3,0xff101010);graphics.fill(mx-2,my-6,mx+3,my+7,0xff101010);graphics.fill(mx-5,my,mx+6,my+1,0xffffffff);graphics.fill(mx,my-5,mx+1,my+6,0xffffffff);graphics.drawString(mc.font,"CM",mx+7,my-4,0xffffffff,true);pose.popPose();}
        if(menu instanceof SpeederGarageMenu garage){
            int warnings=0;for(int gy=0;gy<garage.gridHeight();gy++)for(int gz=0;gz<garage.gridDepth();gz++)for(int gx=0;gx<garage.gridWidth();gx++)if(garage.gridIssuesAt(gx,gy,gz)!=0)warnings++;
            if(warnings>0)graphics.drawCenteredString(mc.font,Component.translatable("preview.legacyoftheforce.module_warnings",warnings),(int)x,(int)(y+extent/2-23),ClientConfig.HIGH_CONTRAST.get()?0xffffffff:0xffffbf63);
            var text=garage.previewCenterReady()?Component.translatable("preview.legacyoftheforce.mass",String.format(java.util.Locale.ROOT,"%.2f",garage.previewCenterX()),String.format(java.util.Locale.ROOT,"%.2f",garage.previewCenterY()),String.format(java.util.Locale.ROOT,"%.2f",garage.previewCenterZ())):Component.translatable("preview.legacyoftheforce.invalid");
            graphics.drawCenteredString(mc.font,text,(int)x,(int)(y+extent/2-10),0xffffffff);
        }
    }
    private static org.joml.Vector3f vehicle(SpeederGarageMenu menu,GuiGraphics graphics,float extent,float zoom){
        int minX=12,minY=7,minZ=5,maxX=-1,maxY=-1,maxZ=-1;
        for(int y=0;y<menu.gridHeight();y++)for(int z=0;z<menu.gridDepth();z++)for(int x=0;x<menu.gridWidth();x++)if(menu.gridModuleAt(x,y,z)>=0){minX=Math.min(minX,x);minY=Math.min(minY,y);minZ=Math.min(minZ,z);maxX=Math.max(maxX,x);maxY=Math.max(maxY,y);maxZ=Math.max(maxZ,z);}
        if(maxX<0)return null;double cx=(minX+maxX)/2d,cy=(minY+maxY)/2d,cz=(minZ+maxZ)/2d;
        float scale=extent/(Math.max(maxX-minX+1,Math.max(maxY-minY+1,maxZ-minZ+1))+2)*zoom;
        var pose=graphics.pose();pose.scale(scale,-scale,scale);pose.translate(-cx,-cy,-cz);
        var mc=Minecraft.getInstance();
        var hullModules=new java.util.ArrayList<SpeederHullGeometry.Module>();
        for(int y=0;y<menu.gridHeight();y++)for(int z=0;z<menu.gridDepth();z++)for(int x=0;x<menu.gridWidth();x++){
            int part=menu.gridModuleAt(x,y,z);
            if(part>=0&&part<SpeederContent.PART_NAMES.size())hullModules.add(new SpeederHullGeometry.Module(SpeederContent.PART_NAMES.get(part),x,y,z,menu.gridRotationAt(x,y,z)));
        }
        SpeederHullRenderer.render(SpeederHullRenderer.geometry(hullModules),menu.primaryColor(),menu.secondaryColor(),menu.accentColor(),menu.lightingColor(),true,pose,graphics.bufferSource(),LightTexture.FULL_BRIGHT);
        for(int y=0;y<menu.gridHeight();y++)for(int z=0;z<menu.gridDepth();z++)for(int x=0;x<menu.gridWidth();x++){
            int part=menu.gridModuleAt(x,y,z);if(part<0||part>=SpeederContent.PART_NAMES.size())continue;
            pose.pushPose();pose.translate(x,y,z);pose.mulPose(Axis.YP.rotationDegrees(-90*menu.gridRotationAt(x,y,z)));
            mc.getItemRenderer().renderStatic(SpeederColors.module(part,menu.primaryColor(),menu.secondaryColor(),menu.accentColor(),menu.lightingColor(),menu.pattern(),true),ItemDisplayContext.NONE,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,pose,graphics.bufferSource(),mc.level,0);
            if(menu.gridIssuesAt(x,y,z)!=0)warningBox(graphics,ClientConfig.HIGH_CONTRAST.get()?0xffffffff:0xffffbf63);
            if(menu.gridHasThrust(x,y,z)){
                line(graphics,0,.6f,0,0,.6f,-.8f,0xffffd66b);line(graphics,0,.6f,-.8f,-.15f,.6f,-.6f,0xffffd66b);line(graphics,0,.6f,-.8f,.15f,.6f,-.6f,0xffffd66b);
            }
            pose.popPose();
        }
        for(int x=minX;x<=maxX+1;x++)line(graphics,x-.5f,minY-.52f,minZ-.5f,x-.5f,minY-.52f,maxZ+.5f,0xff658caa);
        for(int z=minZ;z<=maxZ+1;z++)line(graphics,minX-.5f,minY-.52f,z-.5f,maxX+.5f,minY-.52f,z-.5f,0xff658caa);
        if(menu.previewCenterReady()){
            float x=menu.previewCenterX(),y=menu.previewCenterY(),z=menu.previewCenterZ();
            line(graphics,x-.35f,y,z,x+.35f,y,z,0xffffffff);line(graphics,x,y-.35f,z,x,y+.35f,z,0xffffffff);line(graphics,x,y,z-.35f,x,y,z+.35f,0xffffffff);
            return new org.joml.Vector3f(x,y,z).mulPosition(pose.last().pose());
        }
        return null;
    }
    private static void line(GuiGraphics graphics,float x0,float y0,float z0,float x1,float y1,float z1,int color){
        var target=graphics.bufferSource().getBuffer(RenderType.lines());var pose=graphics.pose().last();float dx=x1-x0,dy=y1-y0,dz=z1-z0;float length=(float)Math.sqrt(dx*dx+dy*dy+dz*dz);if(length<=0)return;
        target.addVertex(pose,x0,y0,z0).setColor(color).setNormal(pose,dx/length,dy/length,dz/length);
        target.addVertex(pose,x1,y1,z1).setColor(color).setNormal(pose,dx/length,dy/length,dz/length);
    }
    private static void warningBox(GuiGraphics graphics,int color){
        float a=-.53f,b=.53f;
        for(float y:new float[]{a,b}){line(graphics,a,y,a,b,y,a,color);line(graphics,b,y,a,b,y,b,color);line(graphics,b,y,b,a,y,b,color);line(graphics,a,y,b,a,y,a,color);}
        for(float x:new float[]{a,b})for(float z:new float[]{a,b})line(graphics,x,a,z,x,b,z,color);
        line(graphics,-.35f,-.35f,b,.35f,.35f,b,color);line(graphics,-.35f,.35f,b,.35f,-.35f,b,color);
    }
    private WorkshopPreviewRenderer(){}
}
