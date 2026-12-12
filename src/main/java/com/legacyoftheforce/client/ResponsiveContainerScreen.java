package com.legacyoftheforce.client;
import java.util.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
/** Coordinates are logical throughout native slot handling, widgets and deferred tooltips. */
public abstract class ResponsiveContainerScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    private double scale=1;private boolean preview;private Button opener;
    private final List<AbstractWidget> normal=new ArrayList<>();private final List<Button> controls=new ArrayList<>();
    protected float viewYaw=35,viewPitch=25,viewZoom=1;
    protected ResponsiveContainerScreen(T menu,Inventory inventory,Component title){super(menu,inventory,title);}
    public double layoutScale(){return scale;}
    public boolean previewOpen(){return preview;}
    public int layoutWidth(){return width;}public int layoutHeight(){return height;}
    @Override protected void init(){
        int actualWidth=minecraft.getWindow().getGuiScaledWidth(),actualHeight=minecraft.getWindow().getGuiScaledHeight();
        scale=Math.min(1,Math.min((actualWidth-8d)/imageWidth,(actualHeight-8d)/imageHeight));scale=Math.max(.25,scale);
        width=(int)Math.ceil(actualWidth/scale);height=(int)Math.ceil(actualHeight/scale);super.init();normal.clear();controls.clear();
    }
    protected void initPreview(){
        for(var child:children())if(child instanceof AbstractWidget widget)normal.add(widget);
        opener=addRenderableWidget(HolographicButton.builder(Component.translatable("preview.legacyoftheforce.open"),b->{if(menu.getCarried().isEmpty()){preview=true;setFocused(null);normal.forEach(w->w.visible=false);opener.visible=false;controls.forEach(w->w.visible=true);}}).bounds(leftPos+imageWidth-120,topPos+imageHeight-22,112,18).build());
        opener.active=menu.getCarried().isEmpty()&&(!(menu instanceof com.legacyoftheforce.speeder.SpeederGarageMenu garage)||!garage.diagnostic());
        String[] keys={"left","right","up","down","out","in","reset","back"};int bw=Math.max(24,Math.min(76,(width-24)/8));int start=(width-bw*8)/2;
        for(int i=0;i<keys.length;i++){int action=i;var button=addRenderableWidget(HolographicButton.builder(Component.translatable("preview.legacyoftheforce."+keys[i]),b->control(action)).bounds(start+i*bw,height-25,bw-2,20).build());button.visible=preview;controls.add(button);}
    }
    private void control(int action){switch(action){case 0->viewYaw-=15;case 1->viewYaw+=15;case 2->viewPitch=Math.min(80,viewPitch+10);case 3->viewPitch=Math.max(-65,viewPitch-10);case 4->viewZoom=Math.max(.4f,viewZoom/1.2f);case 5->viewZoom=Math.min(3,viewZoom*1.2f);case 6->{viewYaw=35;viewPitch=25;viewZoom=1;}case 7->{preview=false;rebuildWidgets();}}viewYaw%=360;}
    @Override protected void containerTick(){super.containerTick();if(opener!=null)opener.active=menu.getCarried().isEmpty()&&(!(menu instanceof com.legacyoftheforce.speeder.SpeederGarageMenu garage)||!garage.diagnostic());}
    public void drawPreview(GuiGraphics graphics,int mouseX,int mouseY,float partial){
        normal.forEach(w->w.visible=false);opener.visible=false;
        graphics.fill(0,0,width,height,0xff101c28);graphics.drawCenteredString(font,Component.translatable("preview.legacyoftheforce.title"),width/2,8,0xffffffff);
        graphics.drawWordWrap(font,Component.translatable("preview.legacyoftheforce.help"),8,23,width-16,0xffbfdaec);
        int top=48,bottom=height-33;graphics.fill(8,top,width-8,bottom,0xff172c3c);
        // GuiGraphics scissor coordinates are mapped by the same scoped client mixin.
        graphics.enableScissor(8,top,width-8,bottom);
        try{WorkshopPreviewRenderer.render(menu,graphics,width/2f,(top+bottom)/2f,Math.min(width-32,bottom-top-8),viewYaw,viewPitch,viewZoom);graphics.flush();}finally{graphics.disableScissor();}
        for(var button:controls)button.render(graphics,mouseX,mouseY,partial);
    }
    @Override public boolean mouseClicked(double x,double y,int button){x/=scale;y/=scale;if(preview){for(var control:controls)if(control.mouseClicked(x,y,button)){setFocused(control);return true;}return true;}return super.mouseClicked(x,y,button);}
    @Override public boolean mouseReleased(double x,double y,int button){return preview||super.mouseReleased(x/scale,y/scale,button);}
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){if(preview){if(button==0){viewYaw=(viewYaw+(float)dx*.5f)%360;viewPitch=Math.clamp(viewPitch+(float)dy*.5f,-65,80);}return true;}return super.mouseDragged(x/scale,y/scale,button,dx/scale,dy/scale);}
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){if(preview){if(vertical!=0)control(vertical>0?5:4);return true;}return super.mouseScrolled(x/scale,y/scale,horizontal,vertical);}
    @Override public void mouseMoved(double x,double y){super.mouseMoved(x/scale,y/scale);}
    @Override public boolean keyPressed(int key,int scan,int modifiers){if(preview){switch(key){case 256->control(7);case 263->control(0);case 262->control(1);case 265->control(2);case 264->control(3);case 45,333->control(4);case 61,334->control(5);case 268->control(6);case 258->{return super.keyPressed(key,scan,modifiers);}case 257,335->{if(getFocused()!=null)getFocused().keyPressed(key,scan,modifiers);return true;}default->{}}return true;}return super.keyPressed(key,scan,modifiers);}
}
