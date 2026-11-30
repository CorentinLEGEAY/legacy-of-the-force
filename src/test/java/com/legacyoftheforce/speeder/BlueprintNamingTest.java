package com.legacyoftheforce.speeder;
import java.util.UUID;
import net.minecraft.nbt.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class BlueprintNamingTest {
    @Test void renamePreservesLegacyAndExtendedOwnedEnvelopes(){
        for(int schema=1;schema<=2;schema++){
            var blueprint=SpeederBlueprint.blank(UUID.randomUUID(),UUID.randomUUID()).withModules(SpeederContent.starterModules());
            if(schema==2)blueprint=blueprint.withColorZone(2,0x123456);
            var source=blueprint.tag();var opaque=new CompoundTag();opaque.putString("authorNote","preserved");source.put("futureExtension",opaque);blueprint=new SpeederBlueprint(source);
            var renamed=blueprint.withName("Éclaireur 🌌");var expected=source.copy();expected.putString("name","Éclaireur 🌌");
            assertEquals(expected,renamed.tag());assertEquals(source,blueprint.tag());assertEquals(schema,renamed.tag().getInt("schemaVersion"));
            var exported=renamed.tag();exported.getCompound("futureExtension").putString("authorNote","changed");assertEquals("preserved",renamed.tag().getCompound("futureExtension").getString("authorNote"));
        }
    }
    @Test void textBoundsAndMalformedUnicodeCannotModifyTheSource(){
        var source=SpeederBlueprint.blank(UUID.randomUUID(),UUID.randomUUID());var original=source.tag();
        assertTrue(SpeederBlueprint.validName("A".repeat(40)));assertTrue(SpeederBlueprint.validName("星の旅"));
        for(String invalid:new String[]{""," "," A","A ","A".repeat(41),"line\nbreak","§aName",String.valueOf((char)0xd800),String.valueOf((char)0xdc00)})assertThrows(IllegalArgumentException.class,()->source.withName(invalid));
        assertEquals(original,source.tag());
        var future=original.copy();future.putInt("schemaVersion",99);var retained=new SpeederBlueprint(future);assertThrows(IllegalArgumentException.class,()->retained.withName("New name"));assertEquals(future,retained.tag());
    }
}
