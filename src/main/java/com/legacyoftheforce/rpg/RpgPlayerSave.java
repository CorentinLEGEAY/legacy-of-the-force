package com.legacyoftheforce.rpg;

import com.legacyoftheforce.core.operation.NativeOwnedItems;
import com.legacyoftheforce.core.operation.VerifiedPlayerSaveBarrier;
import java.io.IOException;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;

/** Confirms the three RPG attachments and owned items against the native save and current memory. */
final class RpgPlayerSave {
    private static final List<String> FIELDS=List.of("legacyoftheforce:player_progress",
            "legacyoftheforce:learned_powers","legacyoftheforce:power_mastery");

    static void persist(ServerPlayer actor) throws IOException {
        var expected=knowledge(actor);
        var expectedItems=NativeOwnedItems.capture(actor);
        var saved=new VerifiedPlayerSaveBarrier().persist(actor);
        if(!readKnowledge(saved).equals(expected)||!knowledge(actor).equals(expected)
                ||!NativeOwnedItems.read(saved).equals(expectedItems)||!NativeOwnedItems.capture(actor).equals(expectedItems))
            throw new IOException("Native RPG learning/mastery aggregate differs");
    }

    private static CompoundTag knowledge(ServerPlayer actor) {
        var provider=actor.registryAccess();var result=new CompoundTag();
        result.put(FIELDS.get(0),actor.getData(ProgressAttachments.PLAYER_PROGRESS).serializeNBT(provider));
        result.put(FIELDS.get(1),actor.getData(ProgressAttachments.LEARNED_POWERS).serializeNBT(provider));
        result.put(FIELDS.get(2),actor.getData(ProgressAttachments.POWER_MASTERY).serializeNBT(provider));
        return result;
    }

    private static CompoundTag readKnowledge(CompoundTag saved) throws IOException {
        if(!saved.contains("neoforge:attachments",Tag.TAG_COMPOUND))throw new IOException("Native RPG attachments missing");
        var attachments=saved.getCompound("neoforge:attachments");var result=new CompoundTag();
        for(var id:FIELDS) {
            if(!attachments.contains(id,Tag.TAG_COMPOUND))throw new IOException("Native RPG attachment missing: "+id);
            result.put(id,attachments.getCompound(id).copy());
        }
        return result;
    }

    private RpgPlayerSave() {}
}
