package com.legacyoftheforce.speeder;

import java.util.ArrayList;
import java.util.List;
import static com.legacyoftheforce.speeder.SpeederBlueprint.*;

/** Authored layouts only: real module definitions still determine cost and performance. */
public final class SpeederDesigns {
    public static final int COURIER_ACTION = 68;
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
    private static void add(List<PlacedModule> modules,String kind,int x,int y,int z) {
        modules.add(new PlacedModule(SpeederContent.id(kind),new Cell(x,y,z),0));
    }
    private SpeederDesigns() {}
}
