package com.legacyoftheforce.speeder;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpeederDesignsTest {
    @Test void lowCourierFitsTheOriginalLightEnvelopeAndPaysForEveryRealModule() throws Exception {
        var courier=SpeederDesigns.courier(SpeederBlueprint.blank(UUID.randomUUID(),UUID.randomUUID()));
        var plan=courier.plan().orElseThrow();var catalog=new HashMap<ResourceLocation,SpeederModule>();
        for(var part:plan.modules())if(!catalog.containsKey(part.kind())){
            try(var stream=getClass().getResourceAsStream("/data/legacyoftheforce/speeder_modules/"+part.kind().getPath()+".json")){
                assertNotNull(stream,part.kind().toString());
                var json=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
                var connectors=EnumSet.noneOf(Direction.class);
                for(var value:json.getAsJsonArray("connectors"))connectors.add(Direction.valueOf(value.getAsString().toUpperCase(Locale.ROOT)));
                catalog.put(part.kind(),new SpeederModule(SpeederModule.Family.valueOf(json.get("family").getAsString().toUpperCase(Locale.ROOT)),
                        json.get("mass").getAsDouble(),json.get("thrust").getAsDouble(),json.get("lift").getAsDouble(),
                        json.get("capacity").getAsDouble(),json.get("stability").getAsDouble(),connectors));
            }
        }
        var result=BlueprintValidator.inspect(courier,catalog,new BlueprintValidator.Limits(5,3,3,45,20,1.2,.25));
        assertTrue(result.valid(),result.error().name());
        assertEquals(8,result.bill().values().stream().mapToInt(Integer::intValue).sum());
        assertEquals(Map.of(SpeederContent.id("chassis_light"),1,SpeederContent.id("engine_standard"),2,
                SpeederContent.id("battery_small"),1,SpeederContent.id("seat_pilot"),1,
                SpeederContent.id("body_cowling"),1,SpeederContent.id("thruster_vector"),2),result.bill());
        assertTrue(plan.modules().stream().filter(p->!p.kind().getPath().equals("seat_pilot")).allMatch(p->p.at().y()==0));
        assertTrue(plan.modules().stream().allMatch(p->p.at().x()<3&&p.at().z()<3&&p.at().y()<2));
        var basic=SpeederDesigns.basic(courier);
        assertTrue(BlueprintValidator.inspect(basic,catalog,new BlueprintValidator.Limits(5,3,3,45,20,1.2,.25)).valid(),"Returning to the four-part example must expand the courier's narrow draft");
    }
    @Test void loadingIsAnImmutableDraftReplacementAndKeepsIdentityPaintAndOpaqueMetadata(){
        var original=SpeederBlueprint.blank(UUID.randomUUID(),UUID.randomUUID()).withModules(SpeederContent.starterModules())
                .withGrid(12,7,5).withName("Mon modèle").withColors(0x123456,0xabcdef).withColorZone(2,0x102030).withPattern(2);
        var tag=original.tag();tag.putString("extension","keep");original=new SpeederBlueprint(tag);
        var before=original.tag();var loaded=SpeederDesigns.courier(original);var a=original.plan().orElseThrow();var b=loaded.plan().orElseThrow();
        assertEquals(before,original.tag());assertEquals(a.id(),b.id());assertEquals(a.author(),b.author());assertEquals(a.name(),b.name());
        for(int zone=0;zone<4;zone++)assertEquals(a.color(zone),b.color(zone));
        assertEquals(a.pattern(),b.pattern());assertEquals("keep",loaded.tag().getString("extension"));
        assertEquals(4,a.modules().size());assertEquals(8,b.modules().size());
    }
    @Test void futurePlansCannotBeConvertedIntoCurrentTemplates(){
        var tag=SpeederBlueprint.blank(UUID.randomUUID(),UUID.randomUUID()).tag();tag.putInt("schemaVersion",99);
        var future=new SpeederBlueprint(tag);assertThrows(IllegalArgumentException.class,()->SpeederDesigns.courier(future));assertEquals(tag,future.tag());
    }
}
