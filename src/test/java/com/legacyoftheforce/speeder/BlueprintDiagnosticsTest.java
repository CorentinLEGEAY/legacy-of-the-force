package com.legacyoftheforce.speeder;

import java.util.*;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.legacyoftheforce.speeder.SpeederBlueprint.*;

class BlueprintDiagnosticsTest {
    private static Map<ResourceLocation,SpeederModule> catalog(){
        var all=EnumSet.allOf(Direction.class);
        return Map.of(SpeederContent.id("chassis_light"),new SpeederModule(SpeederModule.Family.CHASSIS,3,0,0,0,.6,all),
                SpeederContent.id("engine_standard"),new SpeederModule(SpeederModule.Family.ENGINE,2,25,24,0,.2,all),
                SpeederContent.id("battery_small"),new SpeederModule(SpeederModule.Family.BATTERY,2,0,0,1000,0,all),
                SpeederContent.id("seat_pilot"),new SpeederModule(SpeederModule.Family.PILOT,1,0,0,0,.2,Set.of(Direction.DOWN)));
    }
    private static SpeederBlueprint blueprint(List<PlacedModule> parts){return SpeederBlueprint.blank(UUID.randomUUID(),UUID.randomUUID()).withModules(parts);}
    @Test void cleanConnectedDesignIsUnchangedAndHasNoWarnings(){
        var blueprint=blueprint(SpeederContent.starterModules());var original=blueprint.tag();
        assertTrue(BlueprintDiagnostics.available(blueprint.plan().orElseThrow(),catalog()));
        assertTrue(BlueprintDiagnostics.inspect(blueprint.plan().orElseThrow(),catalog()).isEmpty());assertEquals(original,blueprint.tag());
    }
    @Test void disconnectedAndOverlappingCellsCarryExplicitImmutableFlags(){
        var parts=new ArrayList<>(SpeederContent.starterModules());var detached=new Cell(4,2,2);
        parts.set(2,new PlacedModule(SpeederContent.id("battery_small"),detached,0));
        var hints=BlueprintDiagnostics.inspect(blueprint(parts).plan().orElseThrow(),catalog());
        assertTrue((hints.getOrDefault(detached,0)&BlueprintDiagnostics.DETACHED)!=0);
        assertThrows(UnsupportedOperationException.class,()->hints.clear());
        parts=new ArrayList<>(SpeederContent.starterModules());var overlap=parts.getFirst().at();parts.add(new PlacedModule(SpeederContent.id("battery_small"),overlap,0));
        assertTrue((BlueprintDiagnostics.inspect(blueprint(parts).plan().orElseThrow(),catalog()).getOrDefault(overlap,0)&BlueprintDiagnostics.OVERLAP)!=0);
    }
    @Test void blockedSeatAndEngineAreLocalizedWithoutTrustingTheDraft(){
        var parts=new ArrayList<>(SpeederContent.starterModules());
        parts.add(new PlacedModule(SpeederContent.id("battery_small"),new Cell(2,2,0),0));
        parts.add(new PlacedModule(SpeederContent.id("battery_small"),new Cell(1,1,0),0));
        var hints=BlueprintDiagnostics.inspect(blueprint(parts).plan().orElseThrow(),catalog());
        assertTrue((hints.getOrDefault(new Cell(2,2,1),0)&BlueprintDiagnostics.SEAT_BLOCKED)!=0);
        assertTrue((hints.getOrDefault(new Cell(1,1,1),0)&BlueprintDiagnostics.PROPULSION)!=0);
        var future=new ArrayList<>(parts);future.add(new PlacedModule(SpeederContent.id("future_module"),new Cell(0,0,0),0));
        var plan=blueprint(future).plan().orElseThrow();assertFalse(BlueprintDiagnostics.available(plan,catalog()));
        assertTrue(BlueprintDiagnostics.inspect(plan,catalog()).isEmpty());
    }
}
