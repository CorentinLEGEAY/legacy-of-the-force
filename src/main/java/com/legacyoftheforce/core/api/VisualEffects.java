package com.legacyoftheforce.core.api;
import java.util.function.Supplier;
import net.minecraft.core.particles.*;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
/** Cosmetic registry shared by producers; no renderer is loaded on a dedicated server. */
public final class VisualEffects {
    private static final DeferredRegister<ParticleType<?>> TYPES=DeferredRegister.create(Registries.PARTICLE_TYPE,"legacyoftheforce");
    public static final Supplier<SimpleParticleType> FORCE_ARC=TYPES.register("force_arc",()->new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> SPEEDER_WAKE=TYPES.register("speeder_wake",()->new SimpleParticleType(false));
    public static void register(IEventBus bus){TYPES.register(bus);}
    private VisualEffects(){}
}
