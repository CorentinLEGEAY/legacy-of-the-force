package com.legacyoftheforce.core.network;

import com.legacyoftheforce.core.api.SaberViewSnapshot;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;

public final class SaberViewProjection {
    private static BiConsumer<ResourceLocation,SaberViewSnapshot> receiver=(dimension,snapshot)->{};
    public static void install(BiConsumer<ResourceLocation,SaberViewSnapshot> implementation){receiver=java.util.Objects.requireNonNull(implementation);}
    public static void accept(ResourceLocation dimension,SaberViewSnapshot snapshot){receiver.accept(dimension,snapshot);}
    private SaberViewProjection(){}
}
