package com.legacyoftheforce.planets;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlanetOutpostSitesTest {
    @Test void reservationIsDeterministicAcrossTraversalOrderAndNegativeChunks(){
        for(int x=-40;x<40;x++)for(int z=-40;z<40;z++){
            boolean first=PlanetOutpostSites.selected(20261202,"endor",x,z,10);
            PlanetOutpostSites.selected(7,"ilum",z,x,18);
            assertEquals(first,PlanetOutpostSites.selected(20261202,"endor",x,z,10));
        }
    }
    @Test void disabledAndAlwaysSettingsAreExactAndTypicalClearingsRemainSparse(){
        int selected=0;
        for(int x=-32;x<32;x++)for(int z=-32;z<32;z++){
            assertFalse(PlanetOutpostSites.selected(20261202,"endor",x,z,0));
            assertTrue(PlanetOutpostSites.selected(20261202,"endor",x,z,1));
            if(PlanetOutpostSites.selected(20261202,"endor",x,z,10))selected++;
        }
        assertTrue(selected>300&&selected<520,"Unexpected clearing density: "+selected);
        assertThrows(IllegalArgumentException.class,()->PlanetOutpostSites.selected(0,"endor",0,0,129));
    }
}
