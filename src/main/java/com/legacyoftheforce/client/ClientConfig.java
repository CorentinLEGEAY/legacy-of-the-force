package com.legacyoftheforce.client;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ClientConfig {
    public static final ModConfigSpec SPEC;
    public enum Profile { VANILLA, ENHANCED, CINEMATIC }
    public static final ModConfigSpec.EnumValue<Profile> PROFILE;
    public static final ModConfigSpec.BooleanValue HIGH_CONTRAST;
    public static final ModConfigSpec.DoubleValue EFFECT_DENSITY, GLOW_INTENSITY, ENGINE_VOLUME;
    public static final ModConfigSpec.IntValue DETAIL_DISTANCE;
    public static final ModConfigSpec.BooleanValue SHOW_HUD;
    public static final ModConfigSpec.BooleanValue REDUCED_MOTION;
    public static final ModConfigSpec.BooleanValue PLANET_ATMOSPHERE;
    public static final ModConfigSpec.DoubleValue ILUM_FOG_DISTANCE;
    public static final ModConfigSpec.DoubleValue FOREST_FOG_DISTANCE;
    public static final ModConfigSpec.DoubleValue SWAMP_FOG_DISTANCE;
    public static final ModConfigSpec.DoubleValue DESERT_FOG_DISTANCE;
    public static final ModConfigSpec.DoubleValue VOLCANIC_FOG_DISTANCE;
    public static final ModConfigSpec.DoubleValue SACRED_FOG_DISTANCE;
    static {
        var builder = new ModConfigSpec.Builder();
        ENGINE_VOLUME=builder.defineInRange("speederEngineVolume",.6d,0,1);
        PROFILE=builder.defineEnum("graphicsProfile",Profile.ENHANCED);
        HIGH_CONTRAST=builder.define("highContrast",false);
        EFFECT_DENSITY=builder.defineInRange("cosmeticParticleDensity",1d,0,1);
        GLOW_INTENSITY=builder.defineInRange("bladeHaloIntensity",1d,0,1);
        DETAIL_DISTANCE=builder.defineInRange("speederDetailDistance",48,16,128);
        SHOW_HUD = builder.define("showHud", true);
        REDUCED_MOTION = builder.define("reducedMotion", false);
        PLANET_ATMOSPHERE = builder.define("planetAtmosphere", true);
        FOREST_FOG_DISTANCE = builder.defineInRange("endorFogDistance", 96d, 48, 192);
        SWAMP_FOG_DISTANCE = builder.defineInRange("dagobahFogDistance", 64d, 32, 128);
        ILUM_FOG_DISTANCE=builder.defineInRange("ilumFogDistance",112d,48,192);
        DESERT_FOG_DISTANCE=builder.defineInRange("tatooineFogDistance",224d,64,512);
        VOLCANIC_FOG_DISTANCE=builder.defineInRange("mustafarFogDistance",144d,48,384);
        SACRED_FOG_DISTANCE=builder.defineInRange("jedhaFogDistance",256d,64,512);
        SPEC = builder.build();
    }
    private ClientConfig() {}
}
