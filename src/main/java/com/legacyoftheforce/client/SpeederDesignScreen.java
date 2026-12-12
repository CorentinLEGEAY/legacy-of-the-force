package com.legacyoftheforce.client;

import com.legacyoftheforce.speeder.SpeederDesigns;
import com.legacyoftheforce.speeder.SpeederGarageMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A choice replaces the unsaved draft only; server menu guards and paid assembly stay in force. */
final class SpeederDesignScreen extends Screen {
    private final SpeederGarageScreen parent;
    private final SpeederGarageMenu menu;
    private int panelWidth,panelHeight,left,top;
    SpeederDesignScreen(SpeederGarageScreen parent,SpeederGarageMenu menu){
        super(Component.translatable("speeder.legacyoftheforce.models_title"));this.parent=parent;this.menu=menu;
    }
    @Override protected void init(){
        panelWidth=Math.min(340,width-12);panelHeight=Math.min(230,height-12);left=(width-panelWidth)/2;top=(height-panelHeight)/2;
        int buttonWidth=(panelWidth-26)/2;
        addRenderableWidget(HolographicButton.builder(Component.translatable("speeder.legacyoftheforce.model_basic"),b->choose(57))
                .bounds(left+10,top+panelHeight-82,buttonWidth,20).tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("speeder.legacyoftheforce.models_warning"))).build());
        addRenderableWidget(HolographicButton.builder(Component.translatable("speeder.legacyoftheforce.model_courier"),b->choose(SpeederDesigns.COURIER_ACTION))
                .bounds(left+16+buttonWidth,top+panelHeight-82,buttonWidth,20).tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("speeder.legacyoftheforce.models_warning"))).build());
        addRenderableWidget(HolographicButton.builder(Component.translatable("speeder.legacyoftheforce.model_duo"),b->choose(SpeederDesigns.DUO_ACTION))
                .bounds(left+10,top+panelHeight-57,buttonWidth,20).tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("speeder.legacyoftheforce.models_warning"))).build());
        addRenderableWidget(HolographicButton.builder(Component.translatable("speeder.legacyoftheforce.model_cargo"),b->choose(SpeederDesigns.CARGO_ACTION))
                .bounds(left+16+buttonWidth,top+panelHeight-57,buttonWidth,20).tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("speeder.legacyoftheforce.models_warning"))).build());
        addRenderableWidget(HolographicButton.builder(Component.translatable("gui.back"),b->onClose())
                .bounds(left+10,top+panelHeight-30,panelWidth-20,20).build());
    }
    private void choose(int action){
        if(minecraft.player!=null&&minecraft.player.containerMenu==menu&&minecraft.gameMode!=null&&menu.getCarried().isEmpty()){
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,action);
        }
        onClose();
    }
    @Override public void onClose(){
        minecraft.setScreen(minecraft.player!=null&&minecraft.player.containerMenu==menu?parent:null);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void tick(){if(minecraft.player==null||minecraft.player.containerMenu!=menu)minecraft.setScreen(null);}
    @Override public void renderBackground(GuiGraphics graphics,int mouseX,int mouseY,float partial){
        // Screen.render invokes this before widgets. Drawing here avoids a second native
        // blur over the panel and explanatory text in Minecraft 1.21.1.
        super.renderBackground(graphics,mouseX,mouseY,partial);
        HolographicTheme.panel(graphics,left,top,panelWidth,panelHeight);
        graphics.drawString(font,title,left+10,top+9,HolographicTheme.GOLD,false);
        graphics.enableScissor(left+8,top+28,left+panelWidth-8,top+panelHeight-90);
        try{
            graphics.drawWordWrap(font,Component.translatable("speeder.legacyoftheforce.models_help"),left+10,top+32,panelWidth-28,HolographicTheme.TEXT);
        }finally{graphics.disableScissor();}
    }
}
