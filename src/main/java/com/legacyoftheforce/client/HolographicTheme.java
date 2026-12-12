package com.legacyoftheforce.client;

import net.minecraft.client.gui.GuiGraphics;

/** Shared quiet surfaces: no flashing, no gameplay state or external textures. */
final class HolographicTheme {
    static final int TEXT=0xffe6eeee, MUTED=0xff99b4be, GOLD=0xffd7bf8b, CYAN=0xff82d7e4;
    static void panel(GuiGraphics g,int x,int y,int width,int height){
        panel(g,x,y,width,height,25);
    }
    static void instrument(GuiGraphics g,int x,int y,int width,int height){panel(g,x,y,width,height,18);}
    private static void panel(GuiGraphics g,int x,int y,int width,int height,int header){
        if(width<8||height<8)return;
        g.fill(x+3,y+4,x+width+3,y+height+4,0x77000000);
        g.fill(x,y,x+width,y+height,ClientConfig.HIGH_CONTRAST.get()?0xff070e16:0xfb101b25);
        g.fill(x+1,y+1,x+width-1,y+Math.min(header,height-1),0xff192d3b);
        g.fill(x,y,x+width,y+1,0xff3d6374);g.fill(x,y+height-1,x+width,y+height,0xff28424f);
        g.fill(x,y,x+1,y+height,0xff28424f);g.fill(x+width-1,y,x+width,y+height,0xff28424f);
        g.fill(x,y,x+Math.min(30,width),y+2,GOLD);
        g.fill(x+width-12,y+height-2,x+width,y+height,GOLD);
        if(height>50)g.fill(x+5,y+header,x+width-5,y+header+1,0xff294654);
    }
    static void meter(GuiGraphics g,int x,int y,int width,int height,double fraction,int color){
        g.fill(x,y,x+width,y+height,0xff071018);
        int filled=(int)Math.round(Math.max(0,Math.min(1,Double.isFinite(fraction)?fraction:0))*width);
        if(filled>0){g.fill(x,y,x+filled,y+height,color);g.fill(x,y,x+filled,y+1,0xffc7eff0);}
        for(int i=1;i<5;i++){int tick=x+width*i/5;g.fill(tick,y,tick+1,y+height,0x66071018);}
    }
    private HolographicTheme(){}
}
