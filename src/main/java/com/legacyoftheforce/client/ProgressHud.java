package com.legacyoftheforce.client;

import com.legacyoftheforce.core.api.PlayerProgressSnapshot;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** Compact read-only instrument card; server snapshots remain the only source of values. */
public final class ProgressHud {
    private static PlayerProgressSnapshot snapshot;
    public static java.util.Optional<PlayerProgressSnapshot> current(){return java.util.Optional.ofNullable(snapshot);}
    public void receive(PlayerProgressSnapshot value){snapshot=value;}
    public void onLogout(ClientPlayerNetworkEvent.LoggingOut event){snapshot=null;}
    public void render(RenderGuiEvent.Post event){
        var mc=Minecraft.getInstance();var value=snapshot;
        if(value==null||mc.player==null||mc.screen!=null||mc.options.hideGui||!ClientConfig.SHOW_HUD.get())return;
        var g=event.getGuiGraphics();int width=HudLayout.instrumentWidth(g.guiWidth()),textWidth=Math.max(1,width-16),top=HudLayout.top();
        boolean compact=HudLayout.bossBar()||mc.player.isPassenger();
        Component title=value.unavailable()?Component.translatable("hud.legacyoftheforce.unavailable"):Component.translatable("hud.legacyoftheforce.instrument_title",value.level());
        Component stats=Component.translatable("hud.legacyoftheforce.instrument_stats",value.xpInLevel(),String.format(java.util.Locale.ROOT,"%+.1f",value.alignmentTenths()/10d));
        Component energy=Component.translatable("hud.legacyoftheforce.instrument_energy",Math.round(value.forceEnergy()),Math.round(value.maxForceEnergy()));
        Component shortcut=compact?ForceKeys.selectedPowerCompactHint():ForceKeys.selectedPowerHint();
        int titleHeight=mc.font.split(title,textWidth).size()*mc.font.lineHeight;
        int statsHeight=value.unavailable()||compact?0:mc.font.split(stats,textWidth).size()*mc.font.lineHeight;
        int energyHeight=value.unavailable()?0:mc.font.split(energy,textWidth).size()*mc.font.lineHeight;
        int hintHeight=value.unavailable()?0:mc.font.split(shortcut,textWidth).size()*mc.font.lineHeight;
        int height=titleHeight+statsHeight+energyHeight+hintHeight+(value.unavailable()?14:31);
        if(top+height>g.guiHeight()-62)return;
        HolographicTheme.instrument(g,6,top,width,height);
        int x=14,y=top+7;g.drawWordWrap(mc.font,title,x,y,textWidth,HolographicTheme.GOLD);y+=titleHeight+4;
        if(!value.unavailable()){
            if(!compact){g.drawWordWrap(mc.font,stats,x,y,textWidth,HolographicTheme.MUTED);y+=statsHeight+4;}
            g.drawWordWrap(mc.font,energy,x,y,textWidth,HolographicTheme.TEXT);y+=energyHeight+3;
            HolographicTheme.meter(g,x,y,textWidth,5,value.maxForceEnergy()>0?value.forceEnergy()/value.maxForceEnergy():0,HolographicTheme.CYAN);y+=10;
            g.drawWordWrap(mc.font,shortcut,x,y,textWidth,HolographicTheme.MUTED);
        }
        HudLayout.progressBottom(top+height);
    }
}
