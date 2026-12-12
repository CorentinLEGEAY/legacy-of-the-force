package com.legacyoftheforce.speeder;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** Free native review instances of exact production designs. Not paid crafting proof. */
public final class GlobalSpeederArtFixture {
    public static SpeederEntity create(ServerLevel world,UUID owner,BlockPos position,String size){
        var blank=SpeederBlueprint.blank(UUID.randomUUID(),owner);
        var blueprint=switch(size){
            case "starter"->blank.withModules(SpeederContent.starterModules());
            case "small"->SpeederDesigns.courier(blank);
            case "medium"->SpeederDesigns.duo(blank);
            case "large"->SpeederDesigns.cargo(blank);
            default->throw new IllegalArgumentException("Unknown design");
        };
        blueprint=blueprint.withColors(0x697f89,0x243b4d).withColorZone(2,0xc3a475);
        var validation=BlueprintValidator.inspect(blueprint,SpeederCatalog.definitions(),SpeederConfig.limits());
        if(!validation.valid())throw new IllegalStateException("Production review design "+size+" rejected: "+validation.error());
        var vehicle=new SpeederEntity(SpeederContent.VEHICLE.get(),world);
        vehicle.initialize(VehicleState.create(UUID.randomUUID(),owner,blueprint,new VehicleState.Pose(world.dimension().location(),position.getX()+.5,position.getY(),position.getZ()+.5),100));
        return vehicle;
    }
}
