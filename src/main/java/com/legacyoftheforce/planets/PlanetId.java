package com.legacyoftheforce.planets;

import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.world.level.Level;

/** The six contracted destinations; adding a key alone never supplies world content. */
public enum PlanetId {
    ILUM,TATOOINE,ENDOR,MUSTAFAR,DAGOBAH,JEDHA;
    /** Stable identifiers shared with adventure evidence; this is presentation metadata, not reward authority. */
    public ResourceLocation bossId(boolean dark){
        String suffix=switch(this){
            case ILUM -> dark?"frost_lord":"guardian";
            case TATOOINE -> dark?"desert_exile":"wandering_knight";
            case ENDOR -> dark?"night_assassin":"nature_keeper";
            case MUSTAFAR -> dark?"flame_lord":"ruins_protector";
            case DAGOBAH -> dark?"illusion_master":"force_hermit";
            case JEDHA -> dark?"relic_lord":"temple_guardian";
        };
        return PlanetContent.id(key()+"_"+suffix);
    }
    public String key(){return name().toLowerCase(Locale.ROOT);}
    public ResourceLocation id(){return PlanetContent.id(key());}
    public ResourceKey<Level> dimension(){return ResourceKey.create(Registries.DIMENSION,id());}
    public String chartId(){return "legacyoftheforce:"+key()+"_coordinates";}
    public static Optional<PlanetId> from(ResourceLocation id){return Arrays.stream(values()).filter(planet->planet.id().equals(id)).findFirst();}
}
