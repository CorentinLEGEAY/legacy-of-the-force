package com.legacyoftheforce.speeder;

import java.util.UUID;
import net.minecraft.nbt.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BlueprintLibraryDataTest {
    private static SpeederBlueprint design(String name) {
        return SpeederBlueprint.blank(UUID.randomUUID(), UUID.randomUUID()).withName(name);
    }
    @Test void limitCountsDistinctDesignsAndLoweringItDoesNotEraseExistingEntries() {
        var first = design("First"); var second = design("Second"); var third = design("Third");
        var data = new BlueprintLibraryData().with(first, 2).orElseThrow().with(second, 2).orElseThrow();
        assertTrue(data.with(third, 2).isEmpty());
        var renamed = first.withName("Renamed");
        var lower = data.with(renamed, 1).orElseThrow();
        assertEquals(2, lower.size()); assertEquals(renamed, lower.find(first.plan().orElseThrow().id()).orElseThrow());
        var reduced = lower.without(second.plan().orElseThrow().id()).orElseThrow();
        assertEquals(1, reduced.size()); assertTrue(reduced.with(third, 1).isEmpty());
        assertEquals(1, reduced.without(first.plan().orElseThrow().id()).orElseThrow().with(third, 1).orElseThrow().size());
    }
    @Test void roundTripCopiesDesignsWithoutGivingConsumersMutableStorage() {
        var blueprint = design("Éclaireur"); var data = new BlueprintLibraryData().with(blueprint, 16).orElseThrow();
        var encoded = (CompoundTag)data.tag(); var loaded = new BlueprintLibraryData(); loaded.deserializeNBT(null, encoded);
        encoded.putInt("schemaVersion", 99);
        assertTrue(loaded.supported()); assertEquals(data.tag(), loaded.tag());
        var copy = loaded.find(blueprint.plan().orElseThrow().id()).orElseThrow().tag(); copy.putString("name", "Foreign edit");
        assertEquals("Éclaireur", loaded.plans().getFirst().plan().orElseThrow().name());
        assertThrows(UnsupportedOperationException.class, () -> loaded.plans().clear());
    }
    @Test void futureAndDuplicateDataRemainOpaqueAndCannotBeOverwritten() {
        var blueprint = design("Future"); var future = new CompoundTag(); future.putInt("schemaVersion", 99); future.putString("opaque", "preserve");
        var data = new BlueprintLibraryData(); data.deserializeNBT(null, future);
        assertFalse(data.supported()); assertEquals(future, data.serializeNBT(null)); assertTrue(data.with(blueprint, 16).isEmpty());
        var duplicate = new CompoundTag(); duplicate.putInt("schemaVersion", 1); var entries = new ListTag();
        entries.add(blueprint.tag()); entries.add(blueprint.tag()); duplicate.put("entries", entries);
        data.deserializeNBT(null, duplicate); assertFalse(data.supported()); assertEquals(duplicate, data.tag());
        var wrongType=StringTag.valueOf("opaque future payload");data.deserializeNBT(null,wrongType);
        assertFalse(data.supported());assertEquals(wrongType,data.serializeNBT(null));
    }
}
