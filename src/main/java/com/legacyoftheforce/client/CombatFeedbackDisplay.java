package com.legacyoftheforce.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.NarratorStatus;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;

/** Condense repetitive hit text only when the same server-projected stamina is already visible. */
@EventBusSubscriber(modid="legacyoftheforce",value=Dist.CLIENT)
public final class CombatFeedbackDisplay {
    @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true)
    public static void receive(ClientChatReceivedEvent.System event){
        var mc=Minecraft.getInstance();
        if(event.isCanceled()||!event.isOverlay()||mc.player==null||mc.screen!=null||mc.options.hideGui
                ||!ClientConfig.SHOW_HUD.get()||!SaberHud.isShowingVitals()||mc.options.narrator().get()!=NarratorStatus.OFF)return;
        // Normal-priority consumers still receive the original message before display filtering.
        if(event.getMessage().getContents() instanceof TranslatableContents text
                &&(text.getKey().equals("saber.legacyoftheforce.combo_hit")
                ||text.getKey().equals("saber.legacyoftheforce.endurance")))event.setCanceled(true);
    }
    private CombatFeedbackDisplay(){}
}
