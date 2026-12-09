package com.legacyoftheforce.planets;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Ordinary biome sound events. Playback remains under Minecraft's ambient volume control. */
public final class PlanetAmbience {
    private static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(Registries.SOUND_EVENT,"legacyoftheforce");
    static {for(var planet:PlanetId.values()){
        String name="ambience_"+planet.key();
        SOUNDS.register(name,()->SoundEvent.createVariableRangeEvent(PlanetContent.id(name)));
    }}
    public static void register(IEventBus bus){SOUNDS.register(bus);}
    private PlanetAmbience(){}
}
