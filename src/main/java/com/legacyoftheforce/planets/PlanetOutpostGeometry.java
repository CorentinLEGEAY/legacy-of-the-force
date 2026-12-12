package com.legacyoftheforce.planets;

import java.util.*;

/** Ordinary, traversable landmarks. No loot, entity, crystal reward or retro-generation. */
final class PlanetOutpostGeometry {
    static final int VERSION=3;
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
        g.details(planet,variant);
        String pathMaterial=pathMaterial(planet);
        var route=route(planet,0);
        for(int index=0;index<route.size();index++){
            var step=route.get(index);
            if(planet.equals("mustafar")||planet.equals("endor"))for(int y=0;y<step.y();y++)g.put(step.x(),y,step.z(),pathMaterial);
            g.put(step.x(),step.y(),step.z(),pathMaterial);
            g.cells.remove(new Position(step.x(),step.y()+1,step.z()));
            g.cells.remove(new Position(step.x(),step.y()+2,step.z()));
            // Walking clearance alone traps a jumping player's head under low beams.
            // Both traversal directions need the lower side of every rise cleared.
            if(index>0&&route.get(index-1).y()>step.y()||index+1<route.size()&&route.get(index+1).y()>step.y())
                g.cells.remove(new Position(step.x(),step.y()+3,step.z()));
        }
        var result=new ArrayList<Cell>();
        for(var entry:g.cells.entrySet()){
            var p=entry.getKey();int x=p.x-7,z=p.z-7;
            for(int i=0;i<Math.floorMod(rotation,4);i++){int next=-z;z=x;x=next;}
            result.add(new Cell(x+7,p.y,z+7,entry.getValue()));
        }
        result.addAll(approach(planet,rotation));
        if(result.size()>1536)throw new IllegalStateException("Outpost block budget exceeded");
        return List.copyOf(result);
    }
    private static String pathMaterial(String planet){return switch(planet){
        case "ilum"->"ilum_veined_ice";case "tatooine"->"tatooine_dune_crust";case "endor"->"endor_redwood";
        case "mustafar"->"mustafar_obsidian_strata";case "dagobah"->"dagobah_gnarled_wood";case "jedha"->"jedha_sacred_stone";
        default->throw new IllegalArgumentException("Unknown outpost planet");};}
    /** Ordered floor positions. One-block rises are ordinary Minecraft jump steps. */
    static List<Entrance> route(String planet,int rotation){
        var path=new ArrayList<Entrance>();
        if(planet.equals("endor")){
            for(int z=1;z<=8;z++)path.add(new Entrance(3,Math.clamp(z-2,0,3),z));
            for(int x=4;x<=9;x++)path.add(new Entrance(x,3,8));
        }else{
            int end=planet.equals("ilum")?6:planet.equals("mustafar")?9:10;
            for(int z=1;z<=end;z++){
                int y=planet.equals("dagobah")?(z==1?1:z<=6?2:3):planet.equals("mustafar")?Math.max(0,z-4):planet.equals("jedha")&&z==10?1:0;
                path.add(new Entrance(7,y,z));
            }
        }
        return path.stream().map(p->rotate(p,rotation)).toList();
    }
    private static Entrance rotate(Entrance point,int rotation){
        int x=point.x()-7,z=point.z()-7;
        for(int i=0;i<Math.floorMod(rotation,4);i++){int next=-z;z=x;x=next;}
        return new Entrance(x+7,point.y(),z+7);
    }
    /** Three-wide landing reaches the edge of this chunk, never a neighbor chunk. */
    static List<Cell> approach(String planet,int rotation){
        var entry=entrance(planet,0);var result=new ArrayList<Cell>();
        for(int forward=1;forward<=2;forward++)for(int side=-1;side<=1;side++){
            var p=rotate(new Entrance(entry.x()+side,entry.y(),entry.z()-forward),rotation);
            if(p.x()>=0&&p.x()<16&&p.z()>=0&&p.z()<16)result.add(new Cell(p.x(),p.y(),p.z(),pathMaterial(planet)));
        }
        return List.copyOf(result);
    }
    private void details(String planet,int variant){
        switch(planet){
            case "ilum"->{
                // A continuous stepped vault with an oculus, rather than a flat ice cap.
                for(int y=5;y<=9;y++)for(int x=2;x<=12;x++)for(int z=2;z<=12;z++){
                    int r=Math.abs(x-7)+Math.abs(z-7),radius=10-y;
                    if(r>=radius&&r<=radius+1)put(x,y,z,y%2==0?"ilum_veined_ice":"ilum_rime");
                }
                put(7,10,7,"ilum_glow_geode");
                for(int x:new int[]{5,9})post(x,2,0,4,"ilum_glacier_stone");
                floor(5,9,2,2,4,"ilum_veined_ice");
                for(int x:new int[]{4,10}){post(x,9,1,2,"ilum_glacier_stone");put(x,3,9,"ilum_glow_geode");}
            }
            case "tatooine"->{
                floor(3,11,4,4,6,"tatooine_ochre_rock");
                for(int x:new int[]{2,9})floor(x,x+3,6,10,4,"tatooine_dune_crust");
                for(int x:new int[]{2,12})for(int z:new int[]{6,9})cells.remove(new Position(x,2,z));
                floor(4,10,11,11,1,"tatooine_strata");
                for(int x:new int[]{4,10})post(x,10,1,2,"tatooine_ochre_rock");
                if(variant!=2)floor(4,10,12,12,4,"tatooine_ochre_rock");
            }
            case "endor"->{
                for(int x=2;x<=12;x++)if(x<=6||x>=8)for(int z=5;z<=12;z++){
                    int ridge=x<=6?4:10,y=8-Math.abs(x-ridge);
                    if((x+z+variant)%17!=0)put(x,y,z,"endor_canopy");
                }
                for(int x:new int[]{4,10})floor(x,x,5,12,8,"endor_redwood");
                floor(3,11,11,11,4,"endor_redwood");
                for(int z:new int[]{7,10})floor(6,8,z,z,4,"endor_redwood");
                for(int x:new int[]{2,12})floor(x,x,6,11,5,"endor_redwood");
                put(11,5,9,"endor_lantern_fern");
            }
            case "mustafar"->{
                for(int center:new int[]{4,10})for(int y=1;y<=9;y++)for(int x=center-1;x<=center+1;x++)for(int z=7;z<=9;z++){
                    if(Math.max(Math.abs(x-center),Math.abs(z-8))!=1)continue;
                    put(x,y,z,(y==3||y==6)&&z==7?"mustafar_emberstone":"mustafar_obsidian_strata");
                }
                floor(5,9,9,10,5,"mustafar_obsidian_strata");
                for(int x:new int[]{5,9})post(x,10,0,6,"mustafar_obsidian_strata");
                floor(4,10,8,9,8,"mustafar_obsidian_strata");
                for(int x:new int[]{6,8})put(x,6,10,"mustafar_emberstone");
                if(variant==1)floor(3,5,10,11,1,"mustafar_ash_crust");
            }
            case "dagobah"->{
                for(int x=3;x<=11;x++)for(int z=6;z<=12;z++){
                    int y=8-Math.abs(x-7)/2;put(x,y,z,"dagobah_canopy");
                }
                for(int z:new int[]{6,11})floor(3,11,z,z,6,"dagobah_gnarled_wood");
                for(int x:new int[]{3,11})for(int z=8;z<=11;z++){
                    put(x,5,z,"dagobah_gnarled_wood");
                    if(z%2==variant%2)cells.remove(new Position(x,5,z));
                }
                put(4,5,10,"dagobah_shelf_fungus");put(10,5,10,"dagobah_shelf_fungus");
                floor(4,10,11,11,4,"dagobah_rootstone");
            }
            case "jedha"->{
                for(int x:new int[]{3,11})post(x,8,2,variant==2&&x==11?4:7,"jedha_windstone");
                for(int x=3;x<=11;x++){
                    int y=8+Math.min(x-3,11-x)/2;
                    if(variant!=2||x<=7){put(x,y,8,"jedha_sacred_stone");put(x,y-1,8,"jedha_strata");}
                }
                for(int x:new int[]{2,12})for(int z=5;z<=10;z++)put(x,2,z,"jedha_strata");
                for(int x=4;x<=10;x++)for(int z=5;z<=9;z++)if((x+z+variant)%3==0)put(x,0,z,"jedha_windstone");
            }
            default->throw new IllegalArgumentException("Unknown outpost planet");
        }
    }
    private void polarRelay(int variant){
        floor(3,11,3,11,0,"ilum_glacier_stone");
        for(int x=3;x<=11;x++)for(int z=3;z<=11;z++){
            int r=Math.abs(x-7)+Math.abs(z-7);
            if(r==5)for(int y=1;y<=4;y++)if(!(z<7&&Math.abs(x-7)<=1&&y<=3))put(x,y,z,y==3?"ilum_veined_ice":"ilum_rime");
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
        for(int x:new int[]{5,9})put(x,1,4,"mustafar_ash_crust");
        for(int z=3;z<=11;z++)put(7,0,z,"mustafar_emberstone");
        for(int x:new int[]{3,11})put(x,3,6,"mustafar_emberstone");
    }
    private void swampShelter(int variant){
        String wood="dagobah_gnarled_wood";
        floor(3,11,6,11,3,wood);floor(6,8,2,6,2,wood);
        floor(6,8,1,1,1,wood);
        for(int x:new int[]{3,7,11})for(int z:new int[]{6,11})post(x,z,0,5,wood);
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
