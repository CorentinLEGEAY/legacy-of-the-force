package com.legacyoftheforce.planets;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.*;

/** Shared deterministic reservation keeps giant trunks out of candidate forest outposts. */
final class PlanetOutpostSites {
    static boolean selected(long seed,String planet,int x,int z,int chance){
        if(chance==0)return false;
        if(chance<1||chance>128)throw new IllegalArgumentException("Outpost chance out of bounds");
        long n=seed^((long)x*341873128712L)^((long)z*132897987541L)^planet.hashCode();
        n=(n^(n>>>30))*0xbf58476d1ce4e5b9L;n=(n^(n>>>27))*0x94d049bb133111ebL;n^=n>>>31;
        return Math.floorMod(n,chance)==0;
    }
    static boolean forestClearing(WorldGenLevel world,ChunkPos chunk){
        return clearing(world,chunk,"endor");
    }
    static boolean clearing(WorldGenLevel world,ChunkPos chunk,String planet){
        var feature=world.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE)
                .get(ResourceLocation.fromNamespaceAndPath("legacyoftheforce",planet+"_alien_landscape"));
        return feature!=null&&feature.config() instanceof AlienLandscapeFeature.Settings cfg
                &&selected(world.getSeed(),planet,chunk.x,chunk.z,cfg.structureChance());
    }
    private PlanetOutpostSites(){}
}
