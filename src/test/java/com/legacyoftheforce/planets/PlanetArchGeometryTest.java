package com.legacyoftheforce.planets;

import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlanetArchGeometryTest {
    record Cell(int x,int y,int z){}
    @Test void everyAllowedHeightProducesOneAnchoredSixConnectedArchWithAnOpening(){
        for(int height=8;height<=36;height++){
            var remaining=new HashSet<Cell>();
            for(int x=-6;x<=6;x++)for(int y=-5;y<=height;y++)for(int z=-1;z<=1;z++)
                if(PlanetArchGeometry.contains(height,x,y,z))remaining.add(new Cell(x,y,z));
            assertTrue(remaining.contains(new Cell(-6,-5,0)));assertTrue(remaining.contains(new Cell(6,-5,0)));
            assertFalse(remaining.contains(new Cell(0,0,0)),"Passage must stay open");
            var queue=new ArrayDeque<Cell>();var first=remaining.iterator().next();remaining.remove(first);queue.add(first);
            while(!queue.isEmpty()){
                var at=queue.remove();
                for(int[] d:new int[][]{{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}}){
                    var next=new Cell(at.x()+d[0],at.y()+d[1],at.z()+d[2]);if(remaining.remove(next))queue.add(next);
                }
            }
            assertTrue(remaining.isEmpty(),"Disconnected arch at height "+height);
        }
    }
}
