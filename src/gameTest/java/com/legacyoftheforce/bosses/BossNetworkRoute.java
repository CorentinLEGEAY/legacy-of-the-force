package com.legacyoftheforce.bosses;

import java.util.Arrays;
import java.util.List;

/** Immutable test itinerary shared by genuine client drivers and their server observer. */
public final class BossNetworkRoute {
    private static final String PLANET=System.getProperty("lotf.validation.bossPlanet","ilum");
    private static final List<BossKind> KINDS=Arrays.stream(BossKind.values())
            .filter(kind->kind.dimension().getPath().equals(PLANET)).toList();
    public static String planet(){if(KINDS.size()!=2)throw new IllegalArgumentException("Unknown boss fixture planet");return PLANET;}
    public static List<BossKind> kinds(){planet();return KINDS;}
    public static boolean campaign(){return Boolean.getBoolean("lotf.validation.bossCampaign");}
    public static BossAttack signature(BossKind kind){
        return switch(kind){
            case GUARDIAN->BossAttack.HEAVY;case FROST_LORD->BossAttack.NOVA;
            case WANDERING_KNIGHT->BossAttack.CROSSCUT;case DESERT_EXILE->BossAttack.SAND_RING;
            case NATURE_KEEPER->BossAttack.CANOPY_WAVE;case NIGHT_ASSASSIN->BossAttack.AMBUSH;
            case RUINS_PROTECTOR->BossAttack.RUIN_BREAKER;case FLAME_LORD->BossAttack.ERUPTION;
            case FORCE_HERMIT->BossAttack.MIRE_WAVE;case ILLUSION_MASTER->BossAttack.SHADOW_CHORUS;
            case TEMPLE_GUARDIAN->BossAttack.TEMPLE_WAVE;case RELIC_LORD->BossAttack.RELIC_STORM;
        };
    }
    private BossNetworkRoute(){}
}
