package com.legacyoftheforce.client;

import com.legacyoftheforce.bosses.BossAttack;
import com.legacyoftheforce.bosses.IlumBossEntity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** Reads only the vanilla-synchronized boss fields; observing a fight never implies reward eligibility. */
public final class BossHud {
    private IlumBossEntity boss;
    private net.minecraft.client.multiplayer.ClientLevel world;
    private net.minecraft.client.player.LocalPlayer owner;
    private int nextScan;
    public void tick(ClientTickEvent.Post event){
        var minecraft=Minecraft.getInstance();
        if(world!=minecraft.level||owner!=minecraft.player){boss=null;world=minecraft.level;owner=minecraft.player;nextScan=0;}
        if(minecraft.player==null||world==null){boss=null;return;}
        if(minecraft.player.tickCount<nextScan&&(boss==null||!boss.isRemoved()))return;
        nextScan=minecraft.player.tickCount+5;
        var player=minecraft.player;
        boss=world.getEntitiesOfClass(IlumBossEntity.class,player.getBoundingBox().inflate(32),entity->entity.isAlive()&&!entity.isRemoved()&&entity.distanceToSqr(player)<=32*32)
                .stream().min(Comparator.comparingInt((IlumBossEntity entity)->entity.windup()>0?0:1).thenComparingDouble(entity->entity.distanceToSqr(player))).orElse(null);
    }
    public void render(RenderGuiEvent.Post event){
        var minecraft=Minecraft.getInstance();var current=boss;
        if(current==null||current.level()!=minecraft.level||minecraft.level!=world||minecraft.player==null||!minecraft.player.isAlive()
                ||current.isRemoved()||!current.isAlive()||current.distanceToSqr(minecraft.player)>32*32||minecraft.screen!=null||minecraft.options.hideGui||!ClientConfig.SHOW_HUD.get())return;
        var lines=new ArrayList<Component>();int phase=Math.clamp(current.phase(),0,3);
        lines.add(Component.translatable("bosshud.legacyoftheforce.phase",current.getDisplayName(),phase));
        if(phase==0)lines.add(Component.translatable("bosshud.legacyoftheforce.preparing"));
        if(current.attack()!=BossAttack.NONE){
            lines.add(Component.literal(current.windup()>0?"[!] ":"[~] ").append(Component.translatable("boss.legacyoftheforce.attack."+current.attack().name().toLowerCase(Locale.ROOT))));
            if(current.windup()>0)lines.add(Component.translatable("bosshud.legacyoftheforce.windup",String.format(Locale.ROOT,"%.1f",Math.max(0,current.windup())/20d)));
        }
        var graphics=event.getGuiGraphics();int cardWidth=HudLayout.instrumentWidth(graphics.guiWidth()),width=Math.max(1,cardWidth-16),top=HudLayout.top(),height=0;
        int x=graphics.guiWidth()-cardWidth-6;
        for(var line:lines)height+=minecraft.font.split(line,width).size()*minecraft.font.lineHeight;
        // Telegraphs are supplementary to the native bar; never cover health/food/hotbar.
        if(top+height+14>graphics.guiHeight()-62)return;
        HolographicTheme.instrument(graphics,x,top,cardWidth,height+14);top+=7;
        for(var line:lines){graphics.drawWordWrap(minecraft.font,line,x+8,top,width,current.windup()>0?0xffffd085:HolographicTheme.TEXT);top+=minecraft.font.split(line,width).size()*minecraft.font.lineHeight;}
    }
}
