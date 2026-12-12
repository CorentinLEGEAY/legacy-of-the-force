package com.legacyoftheforce.client;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;
/** Paged vanilla widgets preserve focus, narration and small-window navigation. */
public final class GraphicsOptionsScreen extends Screen {
    private final Screen parent;private int page;
    public GraphicsOptionsScreen(Screen parent){super(Component.translatable("visual.legacyoftheforce.title"));this.parent=parent;}
    private record Choice(java.util.function.Supplier<Component> label,Runnable change){}
    private static Component label(String key,Object value){return Component.translatable("visual.legacyoftheforce."+key,value);}
    private static Component toggle(boolean value){return Component.translatable(value?"options.on":"options.off");}
    private static Choice flag(String key,ModConfigSpec.BooleanValue value){return new Choice(()->label(key,toggle(value.get())),()->value.set(!value.get()));}
    @Override protected void init(){
        var choices=new ArrayList<Choice>();
        choices.add(new Choice(()->label("profile",Component.translatable("visual.legacyoftheforce.profile_"+ClientConfig.PROFILE.get().name().toLowerCase(Locale.ROOT))),()->ClientConfig.PROFILE.set(ClientConfig.Profile.values()[(ClientConfig.PROFILE.get().ordinal()+1)%3])));
        choices.add(new Choice(()->label("engine_volume",Math.round(ClientConfig.ENGINE_VOLUME.get()*100)),()->ClientConfig.ENGINE_VOLUME.set(ClientConfig.ENGINE_VOLUME.get()>=.99?0:Math.min(1,ClientConfig.ENGINE_VOLUME.get()+.25))));
        choices.add(flag("motion",ClientConfig.REDUCED_MOTION));choices.add(flag("contrast",ClientConfig.HIGH_CONTRAST));choices.add(flag("hud",ClientConfig.SHOW_HUD));choices.add(flag("atmosphere",ClientConfig.PLANET_ATMOSPHERE));
        choices.add(new Choice(()->label("density",Math.round(ClientConfig.EFFECT_DENSITY.get()*100)),()->ClientConfig.EFFECT_DENSITY.set(ClientConfig.EFFECT_DENSITY.get()>=.99?0:Math.min(1,ClientConfig.EFFECT_DENSITY.get()+.25))));
        choices.add(new Choice(()->label("halo",Math.round(ClientConfig.GLOW_INTENSITY.get()*100)),()->ClientConfig.GLOW_INTENSITY.set(ClientConfig.GLOW_INTENSITY.get()>=.99?0:Math.min(1,ClientConfig.GLOW_INTENSITY.get()+.25))));
        choices.add(new Choice(()->label("detail",Math.round(VisualQuality.detailDistance())),()->ClientConfig.DETAIL_DISTANCE.set(ClientConfig.DETAIL_DISTANCE.get()>=96?16:ClientConfig.DETAIL_DISTANCE.get()+16)));
        choices.add(new Choice(()->Component.translatable("visual.legacyoftheforce.vanilla_accessibility"),()->minecraft.setScreen(new net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen(this,minecraft.options))));
        int rows=Math.max(1,Math.min(6,(height-90)/23)),pages=(choices.size()+rows-1)/rows;page=Math.min(page,pages-1);int w=Math.max(120,Math.min(310,width-24)),x=(width-w)/2;
        for(int i=page*rows;i<Math.min(choices.size(),(page+1)*rows);i++){
            var choice=choices.get(i);var key=choice.label().get();addRenderableWidget(HolographicButton.builder(key,b->{choice.change().run();if(minecraft.screen==this)b.setMessage(choice.label().get());}).bounds(x,43+(i-page*rows)*23,w,20).tooltip(Tooltip.create(Component.translatable("visual.legacyoftheforce.help"))).build());
        }
        addRenderableWidget(HolographicButton.builder(Component.translatable("visual.legacyoftheforce.previous"),b->{page=(page+pages-1)%pages;rebuildWidgets();}).bounds(x,height-27,35,20).build()).active=pages>1;
        addRenderableWidget(HolographicButton.builder(Component.translatable("gui.done"),b->onClose()).bounds(x+40,height-27,w-80,20).build());
        addRenderableWidget(HolographicButton.builder(Component.translatable("visual.legacyoftheforce.next"),b->{page=(page+1)%pages;rebuildWidgets();}).bounds(x+w-35,height-27,35,20).build()).active=pages>1;
    }
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partial){renderBackground(graphics,mouseX,mouseY,partial);super.render(graphics,mouseX,mouseY,partial);graphics.drawCenteredString(font,title,width/2,12,0xffffffff);graphics.drawCenteredString(font,Component.translatable("visual.legacyoftheforce.page",page+1),width/2,28,0xffb7d8ed);}
    @Override public void onClose(){ClientConfig.SPEC.save();minecraft.setScreen(parent);}
}
