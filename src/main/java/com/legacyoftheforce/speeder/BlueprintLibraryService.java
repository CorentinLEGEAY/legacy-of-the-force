package com.legacyoftheforce.speeder;

import com.legacyoftheforce.core.api.PlayerInventoryHooks;
import com.legacyoftheforce.core.operation.NativeOwnedItems;
import com.legacyoftheforce.core.operation.VerifiedPlayerSaveBarrier;
import com.legacyoftheforce.core.security.VanillaProtectedWorldService;
import java.io.IOException;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Library and physical blueprint changes share the same verified native player save. */
public final class BlueprintLibraryService {
    public static final String ATTACHMENT_ID = "legacyoftheforce:speeder_blueprint_library";
    public enum Result { SAVED, LOADED, FORGOTTEN, FULL, UNAVAILABLE, INVALID, HOLD_PLAN, NEAR_GARAGE, CHANGED, PENDING }
    record Candidate(Result result, BlueprintLibraryData data) {}
    private BlueprintLibraryService() {}

    static BlueprintLibraryData data(ServerPlayer actor) {
        return actor.hasData(SpeederContent.BLUEPRINT_LIBRARY.get()) ? actor.getData(SpeederContent.BLUEPRINT_LIBRARY.get()) : new BlueprintLibraryData();
    }
    static Candidate candidate(ServerPlayer actor, SpeederBlueprint design) {
        var current = data(actor);
        if (!current.supported()) return new Candidate(Result.UNAVAILABLE, null);
        return current.with(design, SpeederConfig.SAVED_BLUEPRINTS.get()).map(value -> new Candidate(Result.SAVED, value))
                .orElse(new Candidate(Result.FULL, null));
    }
    static boolean savedMatches(ServerPlayer actor, CompoundTag saved, BlueprintLibraryData expected) {
        return java.util.Objects.equals(saved.getCompound("neoforge:attachments").get(ATTACHMENT_ID), expected.tag()) && data(actor).tag().equals(expected.tag());
    }
    static boolean fitsPlayerSave(ServerPlayer actor, BlueprintLibraryData next, SpeederBlueprint physical) {
        var image = actor.saveWithoutId(new CompoundTag());
        var old = image.getCompound("neoforge:attachments").get(ATTACHMENT_ID);
        long estimate = image.sizeInBytes() - (old == null ? 0 : old.sizeInBytes()) + next.tag().sizeInBytes()
                + (physical == null ? 0 : physical.tag().sizeInBytes()) + 2048L;
        return estimate <= 4L * 1024 * 1024;
    }
    static boolean ready(ServerPlayer actor) {
        return actor.server.isSameThread() && actor.isAlive() && !actor.isFakePlayer() && !actor.isSpectator()
                && actor.containerMenu == actor.inventoryMenu && PlayerInventoryHooks.ready(actor);
    }
    private static boolean garage(ServerPlayer actor) {
        var world = actor.serverLevel(); var origin = actor.blockPosition(); var policy = new VanillaProtectedWorldService();
        for (var pos : BlockPos.betweenClosed(origin.offset(-4, -4, -4), origin.offset(4, 4, 4)))
            if (world.hasChunkAt(pos) && world.getBlockState(pos).is(SpeederContent.GARAGE.get()) && actor.canInteractWithBlock(pos, 4)
                    && policy.mayUseContainer(actor, world, pos)) return true;
        return false;
    }
    private static SpeederBlueprint held(ServerPlayer actor) {
        var stack = actor.getMainHandItem();
        var design = stack.is(SpeederContent.BLUEPRINT_ITEM.get()) && stack.getCount() == 1 ? stack.get(SpeederContent.BLUEPRINT.get()) : null;
        return design != null && design.plan().isPresent() ? design : null;
    }
    public static Result archive(ServerPlayer actor) {
        if (!ready(actor)) return Result.UNAVAILABLE;
        if (!garage(actor)) return Result.NEAR_GARAGE;
        var held = held(actor); if (held == null) return Result.HOLD_PLAN;
        if (!BlueprintValidator.inspect(held, SpeederCatalog.definitions(), SpeederConfig.limits()).valid()) return Result.INVALID;
        var candidate = candidate(actor, held); if (candidate.data() == null) return candidate.result();
        return write(actor, candidate.data(), null, Result.SAVED);
    }
    public static Result load(ServerPlayer actor, UUID id) {
        if (!ready(actor) || !data(actor).supported()) return Result.UNAVAILABLE;
        if (!garage(actor)) return Result.NEAR_GARAGE;
        var held = held(actor); if (held == null) return Result.HOLD_PLAN;
        var source = data(actor).find(id); if (source.isEmpty()) return Result.CHANGED;
        if (!BlueprintValidator.inspect(source.get(), SpeederCatalog.definitions(), SpeederConfig.limits()).valid()) return Result.INVALID;
        var tag = source.get().tag(); tag.putUUID("blueprintId", held.plan().orElseThrow().id());
        return write(actor, null, new SpeederBlueprint(tag), Result.LOADED);
    }
    public static Result forget(ServerPlayer actor, UUID id, SpeederBlueprint expected) {
        if (!ready(actor) || !data(actor).supported()) return Result.UNAVAILABLE;
        var current = data(actor).find(id);
        if (current.isEmpty() || !current.get().equals(expected)) return Result.CHANGED;
        var next = data(actor).without(id); if (next.isEmpty()) return Result.UNAVAILABLE;
        return write(actor, next.get(), null, Result.FORGOTTEN);
    }
    private static Result write(ServerPlayer actor, BlueprintLibraryData library, SpeederBlueprint physical, Result success) {
        try {
            NativeOwnedItems.capture(actor);
            if (!fitsPlayerSave(actor, library == null ? data(actor) : library, physical)) return Result.FULL;
        }
        catch (RuntimeException invalid) { return Result.UNAVAILABLE; }
        if (library != null) actor.setData(SpeederContent.BLUEPRINT_LIBRARY.get(), library);
        if (physical != null) { actor.getMainHandItem().set(SpeederContent.BLUEPRINT.get(), physical); actor.getInventory().setChanged(); }
        try {
            var expected = NativeOwnedItems.capture(actor); var expectedLibrary = data(actor);
            var saved = new VerifiedPlayerSaveBarrier().persist(actor);
            if (!NativeOwnedItems.read(saved).equals(expected) || !NativeOwnedItems.capture(actor).equals(expected)
                    || !savedMatches(actor, saved, expectedLibrary)) throw new IOException("Native blueprint library aggregate differs");
            actor.inventoryMenu.broadcastChanges(); return success;
        } catch (IOException | RuntimeException failure) {
            com.legacyoftheforce.LegacyOfTheForce.LOGGER.error("Blueprint library save uncertain; retaining live profile for native recovery", failure);
            actor.connection.disconnect(Component.translatable("speeder.legacyoftheforce.save_pending")); return Result.PENDING;
        }
    }
}
