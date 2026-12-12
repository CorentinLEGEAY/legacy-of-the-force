package com.legacyoftheforce.speeder;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

/** Free staged prototypes for rendering review only, never production content or paid assembly. */
public final class GlobalSpeederArtFixture {
    public static SpeederEntity create(ServerLevel world,UUID owner,BlockPos position,String size){
        int length=switch(size){case "small"->5;case "medium"->8;case "large"->12;default->throw new IllegalArgumentException("Unknown design");};
        var modules=new ArrayList<SpeederBlueprint.PlacedModule>();
        for(int x=0;x<length;x++)add(modules,"chassis_light",x,0,1,0);
        for(int z:new int[]{0,2}){add(modules,"thruster_vector",0,0,z,0);add(modules,"armor_plate",length/2,0,z,0);add(modules,"lamp_module",length-1,0,z,0);}
        add(modules,"engine_standard",0,1,1,0);add(modules,"battery_small",1,1,1,0);add(modules,"seat_pilot",length-3,1,1,0);add(modules,"body_cowling",length-1,1,1,0);
        if(length>5){add(modules,"seat_passenger",length-5,1,1,0);add(modules,"cargo_crate",length/2,1,0,0);}
        if(length>8)for(int x=2;x<length-2;x+=3)add(modules,"chassis_forest",x,0,0,0);
        var blueprint=SpeederBlueprint.blank(UUID.randomUUID(),owner);var tag=blueprint.tag();tag.putIntArray("gridSize",new int[]{length,3,3});
        blueprint=new SpeederBlueprint(tag).withModules(modules).withColors(0xa6b8bf,0x96472e).withColorZone(2,0xcfb074);
        var validation=BlueprintValidator.inspect(blueprint,SpeederCatalog.definitions(),SpeederConfig.limits());
        // Larger real designs require lift; keep production constraints enabled.
        for(int x=2;x<length-1&&validation.error()==BlueprintValidator.Error.LIFT;x++){
            final int column=x;
            if(modules.stream().anyMatch(p->p.at().equals(new SpeederBlueprint.Cell(column,1,1))))continue;
            add(modules,"stabilizer_levitation",x,1,1,0);blueprint=blueprint.withModules(modules);
            validation=BlueprintValidator.inspect(blueprint,SpeederCatalog.definitions(),SpeederConfig.limits());
        }
        if(!validation.valid())throw new IllegalStateException("Review prototype rejected by native validator: "+validation.error());
        var vehicle=new SpeederEntity(SpeederContent.VEHICLE.get(),world);
        vehicle.initialize(VehicleState.create(UUID.randomUUID(),owner,blueprint,new VehicleState.Pose(world.dimension().location(),position.getX()+.5,position.getY(),position.getZ()+.5),100));
        return vehicle;
    }
    private static void add(List<SpeederBlueprint.PlacedModule> parts,String key,int x,int y,int z,int rotation){parts.add(new SpeederBlueprint.PlacedModule(ResourceLocation.fromNamespaceAndPath("legacyoftheforce",key),new SpeederBlueprint.Cell(x,y,z),rotation));}
}
