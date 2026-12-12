package com.legacyoftheforce.client;

import com.legacyoftheforce.core.api.SaberViewSnapshot;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** Cosmetic countdowns never announce availability before the server projects a zero cooldown. */
public final class SaberHud {
    private static long lastVitalsRender;
    static boolean isShowingVitals(){long age=System.nanoTime()-lastVitalsRender;return lastVitalsRender!=0&&age>=0&&age<500_000_000L;}
    private SaberViewSnapshot snapshot;
    private net.minecraft.client.multiplayer.ClientLevel world;
    private net.minecraft.client.player.LocalPlayer owner;
    private long receivedAt;
    public void receive(ResourceLocation dimension,SaberViewSnapshot value){
        var minecraft=Minecraft.getInstance();
        if(minecraft.player==null||minecraft.level==null||!minecraft.level.dimension().location().equals(dimension))return;
        snapshot=value;world=minecraft.level;owner=minecraft.player;receivedAt=System.nanoTime();
    }
    public void tick(ClientTickEvent.Post event){
        var minecraft=Minecraft.getInstance();
        if(owner!=minecraft.player||world!=minecraft.level){snapshot=null;lastVitalsRender=0;owner=minecraft.player;world=minecraft.level;}
    }
    public void logout(ClientPlayerNetworkEvent.LoggingOut event){snapshot=null;world=null;owner=null;lastVitalsRender=0;}
    private Component timer(int ticks){
        if(ticks==0)return Component.translatable("saberhud.legacyoftheforce.ready");
        long elapsed=Math.max(0,System.nanoTime()-receivedAt)/50_000_000L;
        return Component.literal(String.format(Locale.ROOT,"~%.1f s",Math.max(1,ticks-elapsed)/20d));
    }
    private Component window(int ticks){
        if(ticks==0)return Component.translatable("saberhud.legacyoftheforce.closed");
        long elapsed=Math.max(0,System.nanoTime()-receivedAt)/50_000_000L;
        return elapsed>=ticks?Component.translatable("saberhud.legacyoftheforce.refreshing"):
                Component.translatable("saberhud.legacyoftheforce.open",timer(ticks));
    }
    private static Component blade(boolean active){return Component.translatable("saberhud.legacyoftheforce."+(active?"on":"off"));}
    public void render(RenderGuiEvent.Post event){
        var minecraft=Minecraft.getInstance();var value=snapshot;
        if(minecraft.player==null||minecraft.player!=owner||minecraft.level!=world||!minecraft.player.isAlive()||minecraft.player.isSpectator()
                ||minecraft.screen!=null||minecraft.options.hideGui||!ClientConfig.SHOW_HUD.get()||value==null||!value.equipped())return;
        var lines=new ArrayList<Component>();
        var discipline=Component.translatable("saberhud.legacyoftheforce.discipline",Component.translatable("saber.legacyoftheforce.style_"+new String[]{"defensive","balanced","aggressive"}[value.style()]),
                    Component.translatable("saber.legacyoftheforce.form_"+new String[]{"basic","precision","ward","momentum","twin"}[value.form()]));
        if(System.nanoTime()-receivedAt>=4_000_000_000L)lines.add(Component.translatable("saberhud.legacyoftheforce.waiting"));
        else if(!value.available())lines.add(Component.translatable("saberhud.legacyoftheforce.unavailable"));
        else {
            if(HudLayout.bossBar()) {
                lines.add(Component.translatable("saberhud.legacyoftheforce.compact",blade((value.equipment()&1)!=0?value.mainActive():value.offActive()),Math.round(value.endurance())));
                lines.add(Component.translatable("saberhud.legacyoftheforce.compact_parry",window(value.parryTicks())));
                lines.add(Component.translatable("saberhud.legacyoftheforce.compact_counter",window(value.counterTicks())));
                if(value.attackTicks()>0)lines.add(Component.translatable("saberhud.legacyoftheforce.compact_attack",timer(value.attackTicks())));
                lines.add(discipline);
            } else {
            lines.add(Component.translatable("saberhud.legacyoftheforce."+((value.equipment()&1)!=0?"main":"off_only"),blade((value.equipment()&1)!=0?value.mainActive():value.offActive()),Math.round(value.endurance())));
            lines.add(Component.translatable("saberhud.legacyoftheforce.parry",window(value.parryTicks()),timer(value.guardTicks())));
            lines.add(Component.translatable("saberhud.legacyoftheforce.attack",timer(value.attackTicks()),window(value.counterTicks())));
            lines.add(discipline);
            lines.add(Component.translatable("saberhud.legacyoftheforce.crystal",Component.translatable("saberhud.legacyoftheforce.crystal_"+value.crystalState()),value.bond(),value.condition()));
            if((value.equipment()&3)==3)lines.add(Component.translatable("saberhud.legacyoftheforce.secondary",blade(value.offActive())));
            }
        }
        var graphics=event.getGuiGraphics();int cardWidth=HudLayout.instrumentWidth(graphics.guiWidth()),width=Math.max(1,cardWidth-16),top=HudLayout.combatTop();
        int minimum=Math.min(3,lines.size());
        while(lines.size()>minimum&&top+height(lines,width,minecraft)+14>graphics.guiHeight()-62)lines.remove(lines.size()-1);
        int height=height(lines,width,minecraft);if(top+height+14>graphics.guiHeight()-62)return;
        HolographicTheme.instrument(graphics,6,top,cardWidth,height+14);top+=7;
        for(var line:lines){graphics.drawWordWrap(minecraft.font,line,14,top,width,HolographicTheme.TEXT);top+=minecraft.font.split(line,width).size()*minecraft.font.lineHeight;}
        HudLayout.combatBottom(top+7);
        if(value.available()&&lines.contains(discipline)&&System.nanoTime()-receivedAt<4_000_000_000L)lastVitalsRender=System.nanoTime();
        else lastVitalsRender=0;
    }
    private static int height(List<Component> lines,int width,Minecraft minecraft){
        int height=0;for(var line:lines)height+=minecraft.font.split(line,width).size()*minecraft.font.lineHeight;return height;
    }
}
