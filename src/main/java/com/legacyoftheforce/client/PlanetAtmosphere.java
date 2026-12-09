package com.legacyoftheforce.client;

import com.legacyoftheforce.planets.PlanetId;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Planet-specific atmospheric depth; native fluid/status fog remains at least as restrictive. */
public final class PlanetAtmosphere {
    @SubscribeEvent public void fog(ViewportEvent.RenderFog event) {
        var level = Minecraft.getInstance().level;
        if (level == null || !ClientConfig.PLANET_ATMOSPHERE.get()
                || event.getType() != FogType.NONE || event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) return;
        var planet=java.util.Arrays.stream(PlanetId.values()).filter(p->p.dimension().equals(level.dimension())).findFirst();
        if(planet.isEmpty())return;
        double configured=switch(planet.get()){
            case ILUM->ClientConfig.ILUM_FOG_DISTANCE.get();case TATOOINE->ClientConfig.DESERT_FOG_DISTANCE.get();
            case ENDOR->ClientConfig.FOREST_FOG_DISTANCE.get();case MUSTAFAR->ClientConfig.VOLCANIC_FOG_DISTANCE.get();
            case DAGOBAH->ClientConfig.SWAMP_FOG_DISTANCE.get();case JEDHA->ClientConfig.SACRED_FOG_DISTANCE.get();};
        float far = (float)Math.min(event.getFarPlaneDistance(),configured);
        if (!Float.isFinite(far) || far <= 0) return;
        event.setFarPlaneDistance(far); event.setNearPlaneDistance(Math.min(event.getNearPlaneDistance(), far * .5f)); event.setCanceled(true);
    }
}
