package com.legacyoftheforce.speeder;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

/** Free staged prototypes for rendering review only, never production content or paid assembly. */
public final class GlobalSpeederArtFixture {
    public static SpeederEntity create(ServerLevel world,UUID owner,BlockPos position,String size){
        var modules=new ArrayList<SpeederBlueprint.PlacedModule>();
        int width,depth;
        if(size.equals("starter")){
            width=5;depth=3;modules.addAll(SpeederContent.starterModules());
        }else if(size.equals("small")){
            width=3;depth=5;
            // A longitudinal bike, facing north like its pilot and propulsion. The previous
            // fixture stretched across X and therefore presented a sideways train as a bike.
            for(int z=0;z<5;z++)add(modules,"chassis_light",1,0,z,0);
            for(int x:new int[]{0,2}){
                add(modules,"chassis_light",x,0,3,0);add(modules,"engine_standard",x,1,3,0);
                add(modules,"thruster_vector",x,0,4,0);add(modules,"lamp_module",x,0,0,0);
            }
            add(modules,"seat_pilot",1,1,2,0);add(modules,"battery_small",1,1,4,0);add(modules,"body_cowling",1,1,0,0);
        }else if(size.equals("medium")||size.equals("large")){
            width=size.equals("medium")?8:12;depth=5;int center=width/2;
            // Broad transport craft still obey the configured 12 x 7 x 5 grid. Swept
            // shoulders preserve clear forward intakes instead of rotating the saved grid.
            for(int x=0;x<width;x++)for(int z=(x==center||x==center-1?0:Math.abs(x-center)>2?3:2);z<5;z++)
                add(modules,"chassis_light",x,0,z,0);
            for(int x:new int[]{1,width-2})add(modules,"engine_standard",x,1,4,0);
            for(int x:new int[]{0,width-1}){add(modules,"thruster_vector",x,1,4,0);add(modules,"lamp_module",x,0,2,0);}
            add(modules,"seat_pilot",center,1,2,0);add(modules,"seat_passenger",center-2,1,3,0);
            add(modules,"battery_small",center,1,4,0);add(modules,"cargo_crate",center+1,1,4,0);
            for(int x:new int[]{center-1,center})add(modules,"body_cowling",x,1,0,0);
        }else throw new IllegalArgumentException("Unknown design");
        var blueprint=SpeederBlueprint.blank(UUID.randomUUID(),owner);var tag=blueprint.tag();tag.putIntArray("gridSize",new int[]{width,3,depth});
        blueprint=new SpeederBlueprint(tag).withModules(modules).withColors(0x697f89,0x243b4d).withColorZone(2,0xc3a475);
        var validation=BlueprintValidator.inspect(blueprint,SpeederCatalog.definitions(),SpeederConfig.limits());
        // Larger real designs require lift; keep production constraints enabled.
        for(int z=depth-1;z>=2&&validation.error()==BlueprintValidator.Error.LIFT;z--)for(int x=0;x<width&&validation.error()==BlueprintValidator.Error.LIFT;x++){
            final int column=x,back=z;
            if(modules.stream().anyMatch(p->p.at().equals(new SpeederBlueprint.Cell(column,1,back))))continue;
            if(modules.stream().noneMatch(p->p.at().equals(new SpeederBlueprint.Cell(column,0,back))))continue;
            if(modules.stream().anyMatch(p->p.rotation()==0&&p.at().x()==column&&p.at().y()==1&&p.at().z()==back+1
                    &&(p.kind().getPath().startsWith("engine_")||p.kind().getPath().startsWith("seat_"))))continue;
            add(modules,"stabilizer_levitation",x,1,back,0);blueprint=blueprint.withModules(modules);
            validation=BlueprintValidator.inspect(blueprint,SpeederCatalog.definitions(),SpeederConfig.limits());
        }
        if(!validation.valid())throw new IllegalStateException("Review prototype "+size+" rejected by native validator: "+validation.error());
        var vehicle=new SpeederEntity(SpeederContent.VEHICLE.get(),world);
        vehicle.initialize(VehicleState.create(UUID.randomUUID(),owner,blueprint,new VehicleState.Pose(world.dimension().location(),position.getX()+.5,position.getY(),position.getZ()+.5),100));
        return vehicle;
    }
    private static void add(List<SpeederBlueprint.PlacedModule> parts,String key,int x,int y,int z,int rotation){parts.add(new SpeederBlueprint.PlacedModule(ResourceLocation.fromNamespaceAndPath("legacyoftheforce",key),new SpeederBlueprint.Cell(x,y,z),rotation));}
}
