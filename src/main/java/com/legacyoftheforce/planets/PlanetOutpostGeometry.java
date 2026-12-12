package com.legacyoftheforce.planets;

import java.util.*;

/** Ordinary, traversable landmarks. No loot, entity, crystal reward or retro-generation. */
final class PlanetOutpostGeometry {
    record Cell(int x,int y,int z,String material) {}
    record Entrance(int x,int y,int z) {}
    static Entrance entrance(String planet,int rotation){
        int x=planet.equals("endor")?-4:0,z=-6;
        for(int i=0;i<Math.floorMod(rotation,4);i++){int next=-z;z=x;x=next;}
        return new Entrance(x+7,planet.equals("dagobah")?1:0,z+7);
    }
    private record Position(int x,int y,int z) {}
    private final Map<Position,String> cells=new LinkedHashMap<>();
    private void put(int x,int y,int z,String material){
        if(x<1||x>13||z<1||z>13||y<0||y>12)throw new IllegalArgumentException("Outpost exceeds generation chunk");
        cells.put(new Position(x,y,z),material);
    }
    private void floor(int x0,int x1,int z0,int z1,int y,String material){for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)put(x,y,z,material);}
    private void post(int x,int z,int start,int top,String material){for(int y=start;y<=top;y++)put(x,y,z,material);}
    static List<Cell> build(String planet,int variant,int rotation){
        var g=new PlanetOutpostGeometry();
        switch(planet){
            case "ilum"->g.polarRelay(variant);
            case "tatooine"->g.desertCourtyard(variant);
            case "endor"->g.forestStation(variant);
            case "mustafar"->g.thermalRelay(variant);
            case "dagobah"->g.swampShelter(variant);
            case "jedha"->g.sacredColonnade(variant);
            default->throw new IllegalArgumentException("Unknown outpost planet");
        }
        var result=new ArrayList<Cell>();
        for(var entry:g.cells.entrySet()){
            var p=entry.getKey();int x=p.x-7,z=p.z-7;
            for(int i=0;i<Math.floorMod(rotation,4);i++){int next=-z;z=x;x=next;}
            result.add(new Cell(x+7,p.y,z+7,entry.getValue()));
        }
        if(result.size()>1536)throw new IllegalStateException("Outpost block budget exceeded");
        return List.copyOf(result);
    }
    private void polarRelay(int variant){
        floor(3,11,3,11,0,"ilum_glacier_stone");
        for(int x=3;x<=11;x++)for(int z=3;z<=11;z++){
            int r=Math.abs(x-7)+Math.abs(z-7);
            if(r==5)for(int y=1;y<=4;y++)if(!(z<7&&Math.abs(x-7)<=1&&y<=3))put(x,y,z,y==3?"ilum_veined_ice":"ilum_rime");
            if(r<=5&&r>=2)put(x,7-r/2,z,"ilum_rime");
        }
        for(int x:new int[]{2,12})for(int z:new int[]{4,10})post(x,z,0,4+(variant+x)%3,"ilum_veined_ice");
        post(7,7,1,2,"ilum_glacier_stone");put(7,3,7,"ilum_glow_geode");
        floor(6,8,1,4,0,"ilum_veined_ice");
    }
    private void desertCourtyard(int variant){
        floor(2,12,2,12,0,"tatooine_ochre_rock");
        floor(6,8,1,1,0,"tatooine_ochre_rock");
        for(int x=2;x<=12;x++)for(int z=2;z<=12;z++){
            boolean wall=x==2||x==12||z==12;
            if(wall)for(int y=1;y<=3;y++)if((x+z+y+variant)%13!=0)put(x,y,z,"tatooine_strata");
        }
        for(int x:new int[]{3,11}){
            post(x,4,1,7,"tatooine_ochre_rock");
            floor(x-1,x+1,3,5,5,"tatooine_strata");
            post(x,4,8,9,"tatooine_strata");
        }
        // A shaded open shelter, distinct from a sealed rectangular hut.
        for(int x:new int[]{5,9})post(x,10,1,4,"tatooine_strata");
        floor(5,9,9,12,4,"tatooine_dune_crust");
        for(int z=3;z<=11;z++)put(7,0,z,"tatooine_dune_crust");
    }
    private void forestStation(int variant){
        String wood="endor_redwood";
        floor(2,6,6,11,3,wood);floor(8,12,6,11,3,wood);floor(6,8,8,9,3,wood);
        for(int x:new int[]{2,6,8,12})for(int z:new int[]{6,11})post(x,z,0,6,wood);
        // Raised platforms have a usable staircase rather than an inaccessible decoration.
        for(int step=0;step<4;step++)floor(3,4,2+step,2+step,step,wood);
        floor(3,4,1,1,0,wood);
        for(int x=2;x<=12;x++)for(int z=6;z<=11;z++)if((x<=6||x>=8)&&(x+z+variant)%9!=0)put(x,7-(x%2),z,"endor_canopy");
        for(int x:new int[]{2,12})for(int z=7;z<=10;z++)put(x,4,z,"endor_rootstone");
        put(5,4,10,"endor_lantern_fern");put(9,4,10,"endor_lantern_fern");
    }
    private void thermalRelay(int variant){
        String stone="mustafar_obsidian_strata";
        floor(2,12,3,11,0,stone);
        floor(6,8,1,3,0,stone);
        for(int z=3;z<=11;z++)for(int x:new int[]{2,12})post(x,z,1,2,stone);
        for(int x:new int[]{4,10}){
            post(x,8,1,6+variant%2,stone);
            for(int z=6;z<=10;z++)put(x,5,z,"mustafar_emberstone");
        }
        floor(4,10,8,9,7,stone);
        for(int x:new int[]{5,9})put(x,1,4,"mustafar_ash_crust");
        for(int z=3;z<=11;z++)put(7,0,z,"mustafar_emberstone");
        for(int x:new int[]{3,11})put(x,3,6,"mustafar_emberstone");
    }
    private void swampShelter(int variant){
        String wood="dagobah_gnarled_wood";
        floor(3,11,6,11,3,wood);floor(6,8,2,6,2,wood);
        floor(6,8,1,1,1,wood);
        for(int x:new int[]{3,7,11})for(int z:new int[]{6,11})post(x,z,0,5,wood);
        for(int x=3;x<=11;x++)for(int z=7;z<=11;z++){
            if(x<6||x>8)put(x,6+(x%2),z,"dagobah_canopy");
        }
        for(int z=8;z<=11;z++){put(3,4,z,"dagobah_rootstone");put(11,4,z,"dagobah_rootstone");}
        for(int x:new int[]{4,10})put(x,4,10,"dagobah_shelf_fungus");
        post(12,9,0,5+variant%3,wood);
    }
    private void sacredColonnade(int variant){
        floor(2,12,2,12,0,"jedha_sacred_stone");
        floor(6,8,1,1,0,"jedha_sacred_stone");
        for(int x=3;x<=11;x++)for(int z=3;z<=11;z++)if(Math.abs(x-7)==Math.abs(z-7))put(x,0,z,"jedha_strata");
        for(int x:new int[]{3,11})for(int z:new int[]{4,8,11}){
            floor(x-1,x+1,z-1,z+1,1,"jedha_strata");
            int height=z==4?7:3+Math.floorMod(x+z+variant,4);
            post(x,z,2,height,"jedha_windstone");
            if(height>=6)floor(x-1,x+1,z-1,z+1,height+1,"jedha_sacred_stone");
        }
        for(int x=3;x<=11;x++){int y=8+Math.min(x-3,11-x)/2;put(x,y,4,"jedha_sacred_stone");if(x>3&&x<11)put(x,y-1,4,"jedha_strata");}
        floor(5,9,10,12,1,"jedha_strata");
    }
}
