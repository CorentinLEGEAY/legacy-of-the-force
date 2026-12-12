package com.legacyoftheforce.client;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

/** Local bodywork in grid units. Never consulted by vehicle physics or validation. */
final class SpeederHullGeometry {
    record Module(String kind,int x,int y,int z,int rotation) {}
    record Point(float x,float y,float z) {}
    record Face(Point a,Point b,Point c,Point d,int zone,boolean metal,boolean emissive) {}
    private record Cell(int x,int y,int z) {}
    private static final int[][] SIDES={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}};

    static List<Face> build(List<Module> modules){
        if(modules.isEmpty()||modules.size()>128)return List.of();
        var result=new ArrayList<Face>();
        Set<Cell> occupied=new HashSet<>();
        for(var module:modules)occupied.add(new Cell(module.x,module.y,module.z));
        int floor=modules.stream().mapToInt(Module::y).min().orElse(0);
        for(var module:modules){
            var local=new ArrayList<Face>();var kind=module.kind();
            if(module.y()>floor&&occupied.contains(new Cell(module.x,module.y-1,module.z))
                    &&(kind.startsWith("seat_")||kind.startsWith("engine_")||kind.startsWith("stabilizer_")||kind.equals("cargo_crate")||kind.equals("battery_small")||kind.equals("body_cowling"))){
                // Adapt the immediate mount, never invent a solid tower down to the lowest
                // cell under a component attached sideways in the player's construction.
                taperedMount(local);
            }
            if(kind.startsWith("chassis")){
                // Joined deck tiles retain the builder's outline instead of imposing a fixed bike.
                bevel(local,-.5f,-.35f,-.5f,.5f,-.1f,.5f,.1f,0,true);
                box(local,-.47f,-.09f,-.47f,.47f,-.04f,.47f,1,false);
                box(local,-.08f,-.035f,-.48f,.08f,-.02f,.48f,2,true);
                for(float x:new float[]{-.39f,.39f})box(local,x-.025f,-.03f,-.39f,x+.025f,0,-.34f,2,true);
                // Only exposed deck edges receive skirts. Joined bays retain a continuous
                // center deck; a sparse custom outline never acquires filled-in extra cells.
                if(!neighbour(occupied,module,0,-1))bow(local);
                if(!neighbour(occupied,module,0,1))bevel(local,-.43f,-.29f,.42f,.43f,-.11f,.61f,.06f,1,true);
                for(int side:new int[]{-1,1})if(!neighbour(occupied,module,side,0)){
                    float x=side<0?-.56f:.41f;
                    bevel(local,x,-.3f,-.43f,x+.15f,-.05f,.43f,.04f,0,true);
                    for(int i=0;i<3;i++)box(local,side<0?-.568f:.56f,-.22f,-.22f+i*.17f,
                            side<0?-.56f:.568f,-.12f,-.13f+i*.17f,-1,false);
                }
            }else if(kind.equals("body_cowling")){
                wedge(local,-.48f,-.32f,-.5f,.48f,.22f,.48f,0);
                wedge(local,-.31f,-.29f,-.48f,.31f,.25f,.42f,1);
                box(local,-.27f,-.18f,-.505f,.27f,-.11f,-.49f,3,false,true);
                for(float x:new float[]{-.4f,.35f})for(float z:new float[]{-.05f,.07f,.19f})box(local,x,.0f,z,x+.05f,.04f,z+.05f,2,true);
            }else if(kind.startsWith("seat_")){
                // Pilot controls, footboards and saddle base connect to the visible seat.
                bevel(local,-.44f,-.47f,-.43f,.44f,-.25f,.43f,.08f,0,true);
                for(float x:new float[]{-.53f,.36f})box(local,x,-.32f,-.23f,x+.17f,-.24f,.45f,2,true);
                if(kind.equals("seat_pilot")){
                    wedge(local,-.36f,-.23f,-.6f,.36f,.18f,-.28f,0);
                    box(local,-.25f,.12f,-.36f,.25f,.18f,-.2f,2,true);
                    box(local,-.18f,.183f,-.335f,.18f,.19f,-.23f,3,false,true);
                    for(float x:new float[]{-.49f,.31f})box(local,x,.11f,-.29f,x+.18f,.2f,-.16f,-1,false);
                }
            }else if(kind.startsWith("engine_")||kind.startsWith("thruster_")){
                // Octagonal nacelle, inlet ring and spaced louvers; the original engine stays visible.
                bevel(local,-.45f,-.35f,-.43f,.45f,-.08f,.43f,.11f,0,true);
                for(float x:new float[]{-.47f,.35f}){
                    bevel(local,x,-.22f,-.38f,x+.12f,.25f,.36f,.04f,1,true);
                    for(int i=0;i<4;i++)box(local,x-.01f,.04f,-.27f+i*.14f,x+.13f,.095f,-.23f+i*.14f,2,true);
                }
                for(float x:new float[]{-.3f,.21f})box(local,x,-.17f,.43f,x+.09f,-.08f,.45f,3,false,true);
            }else if(kind.equals("armor_plate")){
                bevel(local,-.48f,-.35f,-.48f,.48f,-.03f,.48f,.13f,0,true);
                box(local,-.035f,-.02f,-.43f,.035f,.0f,.43f,1,true);
            }else if(kind.equals("battery_small")){
                bevel(local,-.37f,-.4f,-.37f,.37f,-.17f,.37f,.06f,0,true);
                for(float x:new float[]{-.36f,.32f})box(local,x,-.17f,-.32f,x+.04f,.28f,.32f,2,true);
            }else if(kind.startsWith("stabilizer_")){
                bevel(local,-.46f,-.39f,-.46f,.46f,-.22f,.46f,.15f,0,true);
            }else if(kind.equals("cargo_crate")){
                for(float z:new float[]{-.35f,.3f})box(local,-.47f,-.39f,z,.47f,-.29f,z+.05f,2,true);
            }
            for(var face:local)result.add(new Face(transform(face.a,module),transform(face.b,module),transform(face.c,module),transform(face.d,module),face.zone,face.metal,face.emissive));
        }
        return List.copyOf(result);
    }
    private static boolean neighbour(Set<Cell> cells,Module module,int x,int z){
        for(int i=0;i<Math.floorMod(module.rotation,4);i++){int next=-z;z=x;x=next;}
        return cells.contains(new Cell(module.x+x,module.y,module.z+z));
    }
    private static void taperedMount(List<Face> out){
        var points=new Point[]{new Point(-.44f,-1.03f,-.4f),new Point(.44f,-1.03f,-.4f),
                new Point(.29f,-.23f,-.22f),new Point(-.29f,-.23f,-.22f),
                new Point(-.44f,-1.03f,.4f),new Point(.44f,-1.03f,.4f),
                new Point(.29f,-.23f,.22f),new Point(-.29f,-.23f,.22f)};
        for(var side:SIDES)face(out,points[side[0]],points[side[1]],points[side[2]],points[side[3]],1,true,false);
        // Twin sills show how the body meets the deck without enclosing the whole bay.
        for(float x:new float[]{-.46f,.39f})box(out,x,-1.02f,-.35f,x+.07f,-.91f,.35f,2,true);
    }
    private static void bow(List<Face> out){
        var points=new Point[]{new Point(-.23f,-.28f,-.85f),new Point(.23f,-.28f,-.85f),
                new Point(.23f,-.16f,-.85f),new Point(-.23f,-.16f,-.85f),
                new Point(-.49f,-.31f,-.32f),new Point(.49f,-.31f,-.32f),
                new Point(.49f,-.045f,-.32f),new Point(-.49f,-.045f,-.32f)};
        for(var side:SIDES)face(out,points[side[0]],points[side[1]],points[side[2]],points[side[3]],0,true,false);
        box(out,-.17f,-.235f,-.858f,.17f,-.19f,-.85f,3,false,true);
    }
    private static Point transform(Point p,Module module){
        float x=p.x,z=p.z;
        for(int i=0;i<Math.floorMod(module.rotation,4);i++){float next=-z;z=x;x=next;}
        return new Point(x+module.x,p.y+module.y,z+module.z);
    }
    private static void box(List<Face> out,float x0,float y0,float z0,float x1,float y1,float z1,int zone,boolean metal){box(out,x0,y0,z0,x1,y1,z1,zone,metal,false);}
    private static void box(List<Face> out,float x0,float y0,float z0,float x1,float y1,float z1,int zone,boolean metal,boolean glow){
        var corners=new Point[]{new Point(x0,y0,z0),new Point(x1,y0,z0),new Point(x1,y1,z0),new Point(x0,y1,z0),new Point(x0,y0,z1),new Point(x1,y0,z1),new Point(x1,y1,z1),new Point(x0,y1,z1)};
        for(var side:SIDES)face(out,corners[side[0]],corners[side[1]],corners[side[2]],corners[side[3]],zone,metal,glow);
    }
    private static void bevel(List<Face> out,float x0,float y0,float z0,float x1,float y1,float z1,float inset,int zone,boolean metal){
        var bottom=new Point[]{new Point(x0+inset,y0,z0+inset),new Point(x1-inset,y0,z0+inset),new Point(x1-inset,y0,z1-inset),new Point(x0+inset,y0,z1-inset)};
        var rim=new Point[]{new Point(x0,y1-.05f,z0),new Point(x1,y1-.05f,z0),new Point(x1,y1-.05f,z1),new Point(x0,y1-.05f,z1)};
        var top=new Point[]{new Point(x0+inset,y1,z0+inset),new Point(x1-inset,y1,z0+inset),new Point(x1-inset,y1,z1-inset),new Point(x0+inset,y1,z1-inset)};
        face(out,bottom[0],bottom[1],bottom[2],bottom[3],zone,metal,false);
        face(out,top[3],top[2],top[1],top[0],zone,metal,false);
        for(int i=0;i<4;i++){int j=(i+1)%4;face(out,bottom[j],bottom[i],rim[i],rim[j],zone,metal,false);face(out,rim[j],rim[i],top[i],top[j],2,true,false);}
    }
    private static void wedge(List<Face> out,float x0,float y0,float z0,float x1,float y1,float z1,int zone){
        var p=new Point[]{new Point(x0,y0,z0),new Point(x1,y0,z0),new Point(x1,y0+.1f,z0),new Point(x0,y0+.1f,z0),new Point(x0,y0,z1),new Point(x1,y0,z1),new Point(x1,y1,z1),new Point(x0,y1,z1)};
        for(var side:SIDES)face(out,p[side[0]],p[side[1]],p[side[2]],p[side[3]],zone,true,false);
    }
    private static void face(List<Face> out,Point a,Point b,Point c,Point d,int zone,boolean metal,boolean glow){out.add(new Face(a,b,c,d,zone,metal,glow));}
    private SpeederHullGeometry(){}
}
