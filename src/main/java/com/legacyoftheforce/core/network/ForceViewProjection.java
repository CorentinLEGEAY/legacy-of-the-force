package com.legacyoftheforce.core.network;

import com.legacyoftheforce.core.api.ForceViewSnapshot;
import java.util.function.BiConsumer;

/** Client receiver installed at bootstrap; the dedicated server never loads rendering classes. */
public final class ForceViewProjection {
    private static BiConsumer<net.minecraft.resources.ResourceLocation,ForceViewSnapshot> receiver=(dimension,snapshot)->{};
    public static void install(BiConsumer<net.minecraft.resources.ResourceLocation,ForceViewSnapshot> implementation){receiver=java.util.Objects.requireNonNull(implementation);}
    public static void accept(net.minecraft.resources.ResourceLocation dimension,ForceViewSnapshot snapshot){receiver.accept(dimension,snapshot);}
    private ForceViewProjection(){}
}
