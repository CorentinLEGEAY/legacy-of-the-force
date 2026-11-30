package com.legacyoftheforce.lightsaber;

import com.legacyoftheforce.core.operation.VerifiedEntitySaveBarrier;
import com.legacyoftheforce.core.operation.VerifiedPlayerSaveBarrier;
import java.io.IOException;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("legacyoftheforce")
@PrefixGameTestTemplate(false)
public final class RareDeathGameTests {
    private static ServerPlayer actor(GameTestHelper helper) {
        var actor = helper.makeMockServerPlayerInLevel();
        actor.setPos(helper.absolutePos(new BlockPos(2, 2, 2)).getCenter());
        return actor;
    }
    private static ItemStack saber() {
        var stack = new ItemStack(SaberContent.SABER.get());
        stack.set(SaberContent.ASSEMBLY.get(), SaberData.create(UUID.randomUUID(), SaberContent.plan(0)));
        return stack;
    }
    private static ItemStack crystal() {
        var stack = new ItemStack(SaberContent.KYBER.get());
        stack.set(SaberContent.KYBER_DATA.get(), KyberItem.freshBlue());
        return stack;
    }
    private static void die(ServerPlayer actor) {
        actor.setHealth(0);
        actor.die(actor.damageSources().genericKill());
    }

    // Separate batches isolate the global vanilla keepInventory rule from other tests.
    @GameTest(batch = "rare_death_drop", template = "empty", timeoutTicks = 120)
    public static void nativeDeathPublishesInventoryAndCursorExactlyOnce(GameTestHelper helper) {
        var level = helper.getLevel(); var server = level.getServer();
        var rule = level.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY);
        boolean previous = rule.get(); rule.set(false, server);
        var actor = actor(helper); var saber = saber(); var crystal = crystal();
        actor.getInventory().setItem(0, saber.copy());
        actor.getInventory().setItem(1, new ItemStack(Items.IRON_INGOT, 7));
        actor.inventoryMenu.setCarried(crystal.copy());
        var originalChunk = actor.chunkPosition();
        die(actor);
        helper.runAfterDelay(25, () -> {
            try {
                var receipt = actor.getData(SaberContent.DEATH_RECEIPT);
                helper.assertTrue(receipt.settled() && receipt.revision() == 1 && !receipt.keep()
                        && !RareDeaths.blockRespawn(actor), "Native death must settle one non-retained ownership batch");
                helper.assertTrue(actor.getInventory().isEmpty() && actor.inventoryMenu.getCarried().isEmpty(),
                        "Dead inventory and cursor must contain no paid world item");
                var drops = level.getEntitiesOfClass(ItemEntity.class, actor.getBoundingBox().inflate(20));
                var matching = drops.stream().filter(item -> ItemStack.matches(item.getItem(), saber)
                        || ItemStack.matches(item.getItem(), crystal) || item.getItem().is(Items.IRON_INGOT)).toList();
                helper.assertTrue(matching.size() == 3 && matching.stream().mapToInt(item -> item.getItem().getCount()).sum() == 9,
                        "Native death must publish one saber, one cursor crystal and the seven common items exactly once");
                var nativeEntities = new VerifiedEntitySaveBarrier().read(level, originalChunk).orElseThrow().getList("Entities", Tag.TAG_COMPOUND);
                for (var item : matching) {
                    helper.assertTrue(nativeEntities.stream().map(raw -> (CompoundTag) raw).filter(raw -> raw.hasUUID("UUID")
                            && raw.getUUID("UUID").equals(item.getUUID()) && raw.getCompound("Item").equals(item.getItem().save(actor.registryAccess()))).count() == 1,
                            "Every published death item must have exactly one native durable entity with the same components");
                }
                var saved = new VerifiedPlayerSaveBarrier().read(actor);
                helper.assertTrue(saved.getList("Inventory", Tag.TAG_COMPOUND).isEmpty() && SaberMenuState.fromPlayer(saved).isEmpty(),
                        "Native player file must agree with the empty paid item sources");
                helper.assertTrue(!RareDeaths.pending(actor), "Closed death must release ownership locks");
                matching.forEach(Entity::discard);
                helper.succeed();
            } catch (IOException failure) { throw new IllegalStateException(failure); }
            finally { rule.set(previous, server); server.getPlayerList().remove(actor); }
        });
    }

    @GameTest(batch = "rare_death_keep", template = "empty", timeoutTicks = 120)
    public static void nativeRespawnRestoresRetainedCursorUsingDeathTimeRule(GameTestHelper helper) {
        var level = helper.getLevel(); var server = level.getServer();
        var rule = level.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY);
        boolean previous = rule.get(); rule.set(true, server);
        var actor = actor(helper); var saber = saber(); var crystal = crystal();
        actor.getInventory().setItem(0, saber.copy()); actor.inventoryMenu.setCarried(crystal.copy());
        die(actor);
        helper.runAfterDelay(25, () -> {
            ServerPlayer current = actor;
            try {
                var receipt = actor.getData(SaberContent.DEATH_RECEIPT);
                helper.assertTrue(receipt.settled() && receipt.keep() && receipt.hasRetained() && !RareDeaths.blockRespawn(actor),
                        "Native death must retain the personal cursor and freeze its keepInventory decision");
                helper.assertTrue(actor.inventoryMenu.getCarried().isEmpty() && ItemStack.matches(actor.getInventory().getItem(0), saber),
                        "Kept inventory stays owned while the cursor is escrowed once");
                rule.set(false, server);
                current = server.getPlayerList().respawn(actor, false, Entity.RemovalReason.DISCARDED);
                helper.assertTrue(current != actor && current.isAlive(), "A genuine native respawn must create the living replacement player");
                helper.assertTrue(ItemStack.matches(current.getInventory().getItem(0), saber)
                        && ItemStack.matches(current.inventoryMenu.getCarried(), crystal), "Respawn must return both exact rare identities despite a later rule change");
                var after = current.getData(SaberContent.DEATH_RECEIPT);
                helper.assertTrue(after.revision() == 1 && !after.hasRetained() && !RareDeaths.pending(current), "Retained cursor must be released once without a new death payment");
                var saved = new VerifiedPlayerSaveBarrier().read(current);
                helper.assertTrue(saved.getList("Inventory", Tag.TAG_COMPOUND).equals(current.getInventory().save(new ListTag()))
                        && SaberMenuState.fromPlayer(saved).equals(SaberMenuState.validate(SaberMenuState.capture(current))),
                        "Native replacement profile must durably own inventory and restored cursor together");
                helper.succeed();
            } catch (IOException failure) { throw new IllegalStateException(failure); }
            finally { rule.set(previous, server); server.getPlayerList().remove(current); }
        });
    }
}
