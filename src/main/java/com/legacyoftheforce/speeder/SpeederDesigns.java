package com.legacyoftheforce.speeder;

import java.util.ArrayList;
import java.util.List;
import static com.legacyoftheforce.speeder.SpeederBlueprint.*;

/** Authored layouts only: real module definitions still determine cost and performance. */
public final class SpeederDesigns {
    public static final int COURIER_ACTION = 68;
    public static final int DUO_ACTION = 69, CARGO_ACTION = 70;
    public static SpeederBlueprint fromAction(SpeederBlueprint original,int action){
        return switch(action){case COURIER_ACTION->courier(original);case DUO_ACTION->duo(original);case CARGO_ACTION->cargo(original);default->throw new IllegalArgumentException("Unknown design");};
    }
    public static SpeederBlueprint basic(SpeederBlueprint original){
        var plan=original.plan().orElseThrow(()->new IllegalArgumentException("Unsupported blueprint"));
        return original.withModules(List.of()).withGrid(Math.max(5,plan.width()),Math.max(3,plan.height()),Math.max(3,plan.depth()))
                .withModules(SpeederContent.starterModules());
    }
    public static SpeederBlueprint courier(SpeederBlueprint original) {
        var modules = new ArrayList<PlacedModule>();
        add(modules,"chassis_light",1,0,1);
        add(modules,"body_cowling",1,0,0);
        add(modules,"battery_small",1,0,2);
        for (int x : new int[]{0,2}) {
            // Side mounts leave both north-facing intakes clear; no raised engine towers.
            add(modules,"engine_standard",x,0,1);
            add(modules,"thruster_vector",x,0,2);
        }
        add(modules,"seat_pilot",1,1,1);
        // Emptying only the draft first allows its old grid to shrink without discarding
        // identity, authorship, name, paint or opaque top-level extension fields.
        return original.withModules(List.of()).withGrid(3,3,3).withModules(modules);
    }
    public static SpeederBlueprint duo(SpeederBlueprint original){
        return original.withModules(List.of()).withGrid(3,3,4).withModules(duoModules(0,false));
    }
    public static SpeederBlueprint cargo(SpeederBlueprint original){
        var modules=duoModules(1,true);
        for(int x=1;x<=3;x++)add(modules,"cargo_crate",x,0,4);
        for(int x:new int[]{0,4})add(modules,"stabilizer_levitation",x,0,2);
        return original.withModules(List.of()).withGrid(5,3,5).withModules(modules);
    }
    private static ArrayList<PlacedModule> duoModules(int shift,boolean cargo){
        var modules=new ArrayList<PlacedModule>();int middle=shift+1;
        add(modules,"chassis_light",middle,0,1);add(modules,"chassis_light",middle,0,3);
        add(modules,"body_cowling",middle,0,0);add(modules,cargo?"chassis_light":"cargo_crate",middle,0,2);
        for(int x:new int[]{shift,shift+2}){
            add(modules,"engine_standard",x,0,1);add(modules,"thruster_vector",x,0,2);add(modules,"battery_small",x,0,3);
        }
        add(modules,"seat_pilot",middle,1,1);add(modules,"seat_passenger",middle,1,3);
        return modules;
    }
    private static void add(List<PlacedModule> modules,String kind,int x,int y,int z) {
        modules.add(new PlacedModule(SpeederContent.id(kind),new Cell(x,y,z),0));
    }
    private SpeederDesigns() {}
}
