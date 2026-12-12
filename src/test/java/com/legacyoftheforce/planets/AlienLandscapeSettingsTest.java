package com.legacyoftheforce.planets;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AlienLandscapeSettingsTest {
    @Test void oldDatapacksRetainADefaultAndOutpostsCanBeDisabled(){
        var old=JsonParser.parseString("{\"planet\":\"endor\",\"landmark_chance\":8,\"maximum_height\":24,\"detail_attempts\":22}");
        assertEquals(18,AlienLandscapeFeature.Settings.CODEC.parse(JsonOps.INSTANCE,old).getOrThrow().structureChance());
        old.getAsJsonObject().addProperty("structure_chance",0);
        assertEquals(0,AlienLandscapeFeature.Settings.CODEC.parse(JsonOps.INSTANCE,old).getOrThrow().structureChance());
    }
    @Test void unboundedOutpostFrequencyIsRejected(){
        for(int chance:new int[]{-1,129}){
            var input=JsonParser.parseString("{\"planet\":\"jedha\",\"landmark_chance\":8,\"maximum_height\":24,\"detail_attempts\":22,\"structure_chance\":"+chance+"}");
            assertTrue(AlienLandscapeFeature.Settings.CODEC.parse(JsonOps.INSTANCE,input).error().isPresent());
        }
    }
    @Test void datapackCannotRequestUnknownWorldOrUnboundedGeneration(){
        for(String invalid:new String[]{"unknown,3,24,12","ilum,0,24,12","ilum,65,24,12",
                "endor,3,37,12","dagobah,3,7,12","jedha,3,24,33","mustafar,3,24,-1"}){
            var args=invalid.split(",");
            var json=JsonParser.parseString("{\"planet\":\""+args[0]+"\",\"landmark_chance\":"+args[1]+",\"maximum_height\":"+args[2]+",\"detail_attempts\":"+args[3]+"}");
            assertTrue(AlienLandscapeFeature.Settings.CODEC.parse(JsonOps.INSTANCE,json).error().isPresent(),invalid);
        }
        for(var planet:PlanetId.values()){
            var expected=new AlienLandscapeFeature.Settings(planet.key(),3,24,12);
            assertEquals(expected,AlienLandscapeFeature.Settings.CODEC.parse(JsonOps.INSTANCE,
                    AlienLandscapeFeature.Settings.CODEC.encodeStart(JsonOps.INSTANCE,expected).getOrThrow()).getOrThrow());
        }
    }
}
