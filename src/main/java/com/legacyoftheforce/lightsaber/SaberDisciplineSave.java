package com.legacyoftheforce.lightsaber;

import com.legacyoftheforce.core.operation.NativeOwnedItems;
import com.legacyoftheforce.core.operation.VerifiedPlayerSaveBarrier;
import java.io.IOException;
import net.minecraft.server.level.ServerPlayer;

/** Teaching payment and selected discipline belong to one native player aggregate. */
final class SaberDisciplineSave {
    static void persist(ServerPlayer actor)throws IOException {
        var expected=actor.getData(SaberContent.DISCIPLINE).serializeNBT(actor.registryAccess());
        var items=NativeOwnedItems.capture(actor);
        var saved=new VerifiedPlayerSaveBarrier().persist(actor);
        if(!expected.equals(saved.getCompound("neoforge:attachments").get("legacyoftheforce:saber_discipline"))
                ||!expected.equals(actor.getData(SaberContent.DISCIPLINE).serializeNBT(actor.registryAccess()))
                ||!items.equals(NativeOwnedItems.read(saved))||!items.equals(NativeOwnedItems.capture(actor)))
            throw new IOException("Native combat discipline or owned items differ");
    }
    private SaberDisciplineSave(){}
}
