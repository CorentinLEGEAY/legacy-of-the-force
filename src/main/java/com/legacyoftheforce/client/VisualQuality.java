package com.legacyoftheforce.client;
/** Local presentation only; never supplied to a gameplay service or packet. */
final class VisualQuality {
    static double particles(){return ClientConfig.EFFECT_DENSITY.get()*switch(ClientConfig.PROFILE.get()){case VANILLA->.35;case ENHANCED->.7;case CINEMATIC->1;};}
    static double detailDistance(){return ClientConfig.DETAIL_DISTANCE.get()*switch(ClientConfig.PROFILE.get()){case VANILLA->.5;case ENHANCED->1;case CINEMATIC->1.5;};}
    static float halo(){return ClientConfig.GLOW_INTENSITY.get().floatValue()*(ClientConfig.PROFILE.get()==ClientConfig.Profile.VANILLA?.65f:1f);}
    private VisualQuality(){}
}
