package com.legacyoftheforce.client;

import com.legacyoftheforce.speeder.SpeederEntity;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

public final class SpeederHud {
    public void render(RenderGuiEvent.Post event) {
        var minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen!=null || minecraft.options.hideGui || !ClientConfig.SHOW_HUD.get()
                || !(minecraft.player.getVehicle() instanceof SpeederEntity vehicle)) return;
        var graphics=event.getGuiGraphics();boolean pilot=vehicle.isPilotPassenger(minecraft.player);
        int top=HudLayout.vehicleTop(),width=Math.min(286,Math.max(1,graphics.guiWidth()-20)),textWidth=Math.max(1,width-16);
        var title=Component.translatable(pilot?"hud.legacyoftheforce.speeder_pilot":"hud.legacyoftheforce.speeder_passenger",vehicle.getPassengers().size(),vehicle.seatCapacity());
        var motion=Component.translatable("hud.legacyoftheforce.speeder_motion",String.format(Locale.ROOT,"%.1f",Math.abs(vehicle.speed())*20),Math.round(vehicle.charge()));
        var integrity=Component.translatable("hud.legacyoftheforce.speeder_integrity",vehicle.integrity(),vehicle.damagedModules());
        var controls=pilot ? Component.translatable("hud.legacyoftheforce.speeder_controls",
                minecraft.options.keyUp.getTranslatedKeyMessage(), minecraft.options.keyDown.getTranslatedKeyMessage(),
                minecraft.options.keyLeft.getTranslatedKeyMessage(), minecraft.options.keyRight.getTranslatedKeyMessage(),
                minecraft.options.keyShift.getTranslatedKeyMessage()) : Component.translatable("speeder.legacyoftheforce.passenger_controls",minecraft.options.keyShift.getTranslatedKeyMessage());
        int titleHeight=minecraft.font.split(title,textWidth).size()*minecraft.font.lineHeight;
        int motionHeight=minecraft.font.split(motion,textWidth).size()*minecraft.font.lineHeight;
        int integrityHeight=minecraft.font.split(integrity,textWidth).size()*minecraft.font.lineHeight;
        int controlsHeight=minecraft.font.split(controls,textWidth).size()*minecraft.font.lineHeight;
        int available=graphics.guiHeight()-top-52;
        if(titleHeight+motionHeight+integrityHeight+controlsHeight+25>available)controlsHeight=0;
        if(titleHeight+motionHeight+integrityHeight+25>available)integrityHeight=0;
        int height=titleHeight+motionHeight+integrityHeight+controlsHeight+25;if(height>available)return;
        HolographicTheme.instrument(graphics,6,top,width,height);
        int x=14,y=top+7;graphics.drawWordWrap(minecraft.font,title,x,y,textWidth,HolographicTheme.GOLD);y+=titleHeight+5;
        graphics.drawWordWrap(minecraft.font,motion,x,y,textWidth,HolographicTheme.TEXT);y+=motionHeight+3;
        if(integrityHeight>0){graphics.drawWordWrap(minecraft.font,integrity,x,y,textWidth,vehicle.damagedModules()>0?0xffffba85:HolographicTheme.MUTED);y+=integrityHeight+3;}
        if(controlsHeight>0)graphics.drawWordWrap(minecraft.font,controls,x,y,textWidth,HolographicTheme.MUTED);
    }
}
