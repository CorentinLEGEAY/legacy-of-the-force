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
                assertTrue(cell.x()>=1&&cell.x()<=13&&cell.z()>=1&&cell.z()<=13&&cell.y()>=0&&cell.y()<=12);
                assertTrue(positions.add(cell.x()+":"+cell.y()+":"+cell.z()));
                assertTrue(cell.material().startsWith(planet+"_"));
                assertFalse(cell.material().contains("crystal"));
            }
        }
    }
    @Test void everyGroundLevelColumnHasWalkingHeadroomOnTheEntrancePath(){
        for(var planet:List.of("ilum","tatooine","mustafar","jedha")){
            var occupied=new HashSet<String>();
            for(var c:PlanetOutpostGeometry.build(planet,0,0))occupied.add(c.x()+":"+c.y()+":"+c.z());
            for(int z=1;z<=6;z++)for(int y=1;y<=2;y++)assertFalse(occupied.contains("7:"+y+":"+z),planet+" entrance obstructed");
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
