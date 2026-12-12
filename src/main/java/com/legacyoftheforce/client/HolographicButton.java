package com.legacyoftheforce.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Native button behavior/narration/tooltips with a shared instrument-panel finish. */
final class HolographicButton extends Button {
    private HolographicButton(Button.Builder builder){super(builder);}
    public static Button.Builder builder(Component message,OnPress press){
        return new Button.Builder(message,press){@Override public Button build(){return new HolographicButton(this);}};
    }
    @Override protected void renderWidget(GuiGraphics g,int mouseX,int mouseY,float partial){
        int x=getX(),y=getY(),w=getWidth(),h=getHeight();
        boolean focus=isFocused(),hover=isHovered();
        int border=!active?0xff263943:focus?HolographicTheme.GOLD:hover?HolographicTheme.CYAN:0xff41616e;
        g.fill(x,y,x+w,y+h,border);
        g.fill(x+1,y+1,x+w-1,y+h-1,!active?0xff111c25:hover||focus?0xff24404c:0xff182c38);
        if(focus){g.fill(x,y,x+2,y+h,HolographicTheme.GOLD);g.fill(x+w-2,y,x+w,y+h,HolographicTheme.GOLD);}
        if(active)g.fill(x+2,y+1,x+w-2,y+2,0x354da6b6);
        renderScrollingString(g,Minecraft.getInstance().font,4,active?HolographicTheme.TEXT:0xff83959c);
    }
}
