package com.legacyoftheforce.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** Reserve the space actually used by native boss bars each frame, including other mods' bars. */
@EventBusSubscriber(modid = "legacyoftheforce", value = Dist.CLIENT)
public final class HudLayout {
    private static int top = 6, progressBottom = 22, contextBottom = 22, combatBottom = 22;
    private static boolean bossBar;
    private HudLayout() {}
    @SubscribeEvent public static void begin(RenderGuiEvent.Pre event) { top = 6; progressBottom = 22; contextBottom = 22; combatBottom = 22; bossBar=false; }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void boss(CustomizeGuiOverlayEvent.BossEventProgress event) {
        bossBar=true;
        top = Math.max(top, event.getY() + Math.max(5, event.getIncrement()) + 6);
    }
    static int top() { return top; }
    static boolean bossBar() {return bossBar;}
    // Keep a full third of the viewport free between the two combat instruments.
    static int instrumentWidth(int guiWidth) {return Math.min(160,Math.max(1,(guiWidth-24)/3));}
    static void progressBottom(int value) { progressBottom = value; }
    static void reserveTop(int value) {top=Math.max(top,value);}
    static int combatTop() {return Math.max(top,progressBottom+8);}
    static void combatBottom(int value) {combatBottom=value;}
    static int forceTop() { return Math.max(combatTop(),combatBottom+6); }
    static void contextBottom(int value) { contextBottom=value; }
    static int vehicleTop() { return Math.max(forceTop(),contextBottom+8); }
}
