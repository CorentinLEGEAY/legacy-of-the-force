package com.legacyoftheforce.planets;

import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlanetOutpostGeometryTest {
    private static final List<String> PLANETS=List.of("ilum","tatooine","endor","mustafar","dagobah","jedha");
    @Test void allVariantsStayInsideOneChunkAndThePlacementBudget(){
        for(var planet:PLANETS)for(int variant=0;variant<3;variant++)for(int rotation=0;rotation<4;rotation++){
            var cells=PlanetOutpostGeometry.build(planet,variant,rotation);assertTrue(cells.size()>80&&cells.size()<=1536,planet);
            var entrance=PlanetOutpostGeometry.entrance(planet,rotation);
            assertTrue(cells.stream().anyMatch(c->c.x()==entrance.x()&&c.y()==entrance.y()&&c.z()==entrance.z()),planet+" missing entry step");
            var positions=new HashSet<String>();
            for(var cell:cells){
                assertTrue(cell.x()>=0&&cell.x()<16&&cell.z()>=0&&cell.z()<16&&cell.y()>=0&&cell.y()<=12);
                if(cell.x()<1||cell.x()>13||cell.z()<1||cell.z()>13)assertTrue(PlanetOutpostGeometry.approach(planet,rotation).contains(cell));
                assertTrue(positions.add(cell.x()+":"+cell.y()+":"+cell.z()));
                assertTrue(cell.material().startsWith(planet+"_"));
                assertFalse(cell.material().contains("crystal"));
            }
        }
    }
    @Test void everyAuthoredRouteHasAContinuousFloorAndPlayerHeadroom(){
        for(var planet:PLANETS)for(int variant=0;variant<3;variant++)for(int rotation=0;rotation<4;rotation++){
            var occupied=new HashSet<String>();
            for(var c:PlanetOutpostGeometry.build(planet,variant,rotation))occupied.add(c.x()+":"+c.y()+":"+c.z());
            var route=PlanetOutpostGeometry.route(planet,rotation);assertEquals(PlanetOutpostGeometry.entrance(planet,rotation),route.getFirst());
            for(int i=0;i<route.size();i++){
                var p=route.get(i);assertTrue(occupied.contains(p.x()+":"+p.y()+":"+p.z()),planet+" missing walking floor");
                for(int up=1;up<=2;up++)assertFalse(occupied.contains(p.x()+":"+(p.y()+up)+":"+p.z()),planet+" blocked headroom");
                // Either direction must allow a player's head to rise onto a higher step.
                if(i>0&&route.get(i-1).y()>p.y()||i+1<route.size()&&route.get(i+1).y()>p.y())
                    assertFalse(occupied.contains(p.x()+":"+(p.y()+3)+":"+p.z()),planet+" blocked jump headroom at "+p);
                if(i>0){var prior=route.get(i-1);assertEquals(1,Math.abs(p.x()-prior.x())+Math.abs(p.z()-prior.z()));assertTrue(Math.abs(p.y()-prior.y())<=1);}
            }
            for(var landing:PlanetOutpostGeometry.approach(planet,rotation))assertTrue(occupied.contains(landing.x()+":"+landing.y()+":"+landing.z()));
        }
    }
    @Test void platformsHaveStairsAndDifferentWorldsHaveDifferentSilhouettes(){
        var forest=PlanetOutpostGeometry.build("endor",0,0);
        for(int step=0;step<4;step++){
            final int y=step,z=2+step;
            assertTrue(forest.stream().anyMatch(c->c.x()==3&&c.y()==y&&c.z()==z));
        }
        var signatures=new HashSet<List<String>>();
        for(var planet:PLANETS)signatures.add(PlanetOutpostGeometry.build(planet,0,0).stream().map(c->c.x()+":"+c.y()+":"+c.z()).sorted().toList());
        assertEquals(6,signatures.size());
    }
}
