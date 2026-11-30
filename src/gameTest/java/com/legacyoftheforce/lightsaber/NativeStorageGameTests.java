package com.legacyoftheforce.lightsaber;

import com.legacyoftheforce.core.operation.VerifiedPlayerSaveBarrier;
import java.io.IOException;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.neoforged.neoforge.gametest.*;

/** Native menu clicks and disk read-back; embedded connections do not prove multiplayer sockets. */
@GameTestHolder("legacyoftheforce")
@PrefixGameTestTemplate(false)
public final class NativeStorageGameTests {
    private static ItemStack saber() {
        var stack = new ItemStack(SaberContent.SABER.get());
        stack.set(SaberContent.ASSEMBLY.get(), SaberData.create(UUID.randomUUID(), SaberContent.plan(0)));
        return stack;
    }
    private static ServerPlayer actor(GameTestHelper helper, BlockPos pos) {
        var actor = helper.makeMockServerPlayerInLevel();
        actor.setPos(pos.getCenter().add(0, 0, 2));
        return actor;
    }
    private static void persisted(GameTestHelper helper, ServerPlayer actor, BlockEntity entity, ItemStack expected, int carried, long revision) throws IOException {
        var file = new VerifiedPlayerSaveBarrier().read(actor);
        var receipt = new SaberTransferReceipt(file.getCompound("neoforge:attachments").getCompound(SaberStorageTransactions.RECEIPT));
        helper.assertTrue(receipt.stamp().orElseThrow().revision() == revision, "One native click must pay exactly one storage receipt");
        helper.assertTrue(SaberMenuState.fromPlayer(file).size() == carried, "Native player menu must own exactly the current cursor");
        if (carried == 1) helper.assertTrue(ItemStack.matches(ItemStack.parseOptional(actor.registryAccess(), SaberMenuState.fromPlayer(file).getCompound(0)), expected), "Paid cursor must retain exact saber components");
        var pos = entity.getBlockPos();
        var chunk = actor.serverLevel().getChunkSource().chunkMap.read(new ChunkPos(pos)).join().orElseThrow();
        var saved = chunk.getList("block_entities", Tag.TAG_COMPOUND).stream().map(raw -> (CompoundTag) raw)
                .filter(raw -> raw.getInt("x") == pos.getX() && raw.getInt("y") == pos.getY() && raw.getInt("z") == pos.getZ()).findFirst().orElseThrow();
        var items = saved.getList("Items", Tag.TAG_COMPOUND);
        helper.assertTrue(items.size() == 2 - carried, "Native storage file must preserve the common stack and only its owned saber");
        helper.assertTrue(items.stream().map(raw -> ItemStack.parseOptional(actor.registryAccess(), (CompoundTag) raw))
                .filter(item -> ItemStack.matches(item, expected)).count() == 1 - carried, "Native region must own the exact saber once or zero times");
        helper.assertTrue(((Container) entity).getItem(1).is(Items.IRON_INGOT) && ((Container) entity).getItem(1).getCount() == 7,
                "Mixed common items cannot disappear during rare clicks");
    }
    private static void roundTrip(GameTestHelper helper, Block block) throws IOException {
        var level = helper.getLevel(); var pos = helper.absolutePos(new BlockPos(2, 2, 2));
        var state = block.defaultBlockState(); if (block == Blocks.HOPPER) state = state.setValue(HopperBlock.ENABLED, false);
        level.setBlockAndUpdate(pos, state);
        var entity = level.getBlockEntity(pos); var container = (Container) entity;
        var actor = actor(helper, pos); var original = saber();
        AbstractContainerMenu menu = block == Blocks.SHULKER_BOX ? new ShulkerBoxMenu(31, actor.getInventory(), container)
                : block == Blocks.HOPPER ? new HopperMenu(31, actor.getInventory(), container) : new DispenserMenu(31, actor.getInventory(), container);
        actor.containerMenu = menu; container.setItem(0, original.copy()); container.setItem(1, new ItemStack(Items.IRON_INGOT, 7));
        helper.assertTrue(SaberStorageImages.endpoints(menu).size() == 1, "The exact native menu must resolve its single real endpoint");
        menu.clicked(0, 0, ClickType.PICKUP, actor);
        helper.assertTrue(container.getItem(0).isEmpty() && ItemStack.matches(menu.getCarried(), original), "Native withdrawal must really move the original saber");
        persisted(helper, actor, entity, original, 1, 1);
        menu.clicked(0, 0, ClickType.PICKUP, actor);
        helper.assertTrue(container.getItem(0).isEmpty() && ItemStack.matches(menu.getCarried(), original), "Same-tick replay must leave paid ownership unchanged");
        helper.runAfterDelay(SaberConfig.STORAGE_INTERVAL.get() + 1, () -> {
            try {
                menu.clicked(0, 0, ClickType.PICKUP, actor);
                helper.assertTrue(menu.getCarried().isEmpty() && ItemStack.matches(container.getItem(0), original), "Native deposit must return the same saber once");
                persisted(helper, actor, entity, original, 0, 2);
                helper.succeed();
            } catch (IOException failure) { throw new IllegalStateException(failure); }
            finally { actor.server.getPlayerList().remove(actor); }
        });
    }
    @GameTest(template = "empty", timeoutTicks = 120)
    public static void shulkerNativeClicksPersistBothOwners(GameTestHelper helper) throws IOException { roundTrip(helper, Blocks.SHULKER_BOX); }
    @GameTest(template = "empty", timeoutTicks = 120)
    public static void dispenserNativeClicksPersistBothOwners(GameTestHelper helper) throws IOException { roundTrip(helper, Blocks.DISPENSER); }
    @GameTest(template = "empty", timeoutTicks = 120)
    public static void dropperNativeClicksPersistBothOwners(GameTestHelper helper) throws IOException { roundTrip(helper, Blocks.DROPPER); }
    @GameTest(template = "empty", timeoutTicks = 120)
    public static void hopperNativeClicksPersistBothOwners(GameTestHelper helper) throws IOException { roundTrip(helper, Blocks.HOPPER); }

    private static ChestMenu ender(GameTestHelper helper, ServerPlayer actor, BlockPos pos) {
        helper.getLevel().setBlockAndUpdate(pos, Blocks.ENDER_CHEST.defaultBlockState());
        actor.getEnderChestInventory().setActiveChest((EnderChestBlockEntity) helper.getLevel().getBlockEntity(pos));
        var menu = ChestMenu.threeRows(32, actor.getInventory(), actor.getEnderChestInventory()); actor.containerMenu = menu;
        return menu;
    }
    @GameTest(template = "empty", timeoutTicks = 120)
    public static void enderClickPersistsCursorAndEnderInOneNativeFile(GameTestHelper helper) throws IOException {
        var pos = helper.absolutePos(new BlockPos(2, 2, 2)); var actor = actor(helper, pos); var menu = ender(helper, actor, pos);
        var original = saber(); actor.getEnderChestInventory().setItem(0, original.copy());
        helper.assertTrue(RareEnderStorage.accessible(actor, menu), "A real active Ender block must authorize the native owner");
        menu.clicked(0, 0, ClickType.PICKUP, actor);
        helper.assertTrue(actor.getEnderChestInventory().getItem(0).isEmpty() && ItemStack.matches(menu.getCarried(), original), "Real Ender withdrawal must own the exact cursor");
        var file = new VerifiedPlayerSaveBarrier().read(actor);
        helper.assertTrue(RareEnderStorage.fromPlayer(file).isEmpty() && SaberMenuState.fromPlayer(file).size() == 1,
                "Single player file must atomically own the withdrawn cursor and empty Ender source");
        helper.runAfterDelay(SaberConfig.STORAGE_INTERVAL.get() + 1, () -> {
            try {
                menu.clicked(0, 0, ClickType.PICKUP, actor);
                helper.assertTrue(menu.getCarried().isEmpty() && ItemStack.matches(actor.getEnderChestInventory().getItem(0), original), "Ender deposit must return the same instance");
                var saved = new VerifiedPlayerSaveBarrier().read(actor);
                helper.assertTrue(SaberMenuState.fromPlayer(saved).isEmpty() && RareEnderStorage.fromPlayer(saved).size() == 1
                        && ItemStack.matches(ItemStack.parseOptional(actor.registryAccess(), RareEnderStorage.fromPlayer(saved).getCompound(0)), original),
                        "Native Ender file must contain the sole original saber and no paid cursor");
                helper.succeed();
            } catch (IOException failure) { throw new IllegalStateException(failure); }
            finally { actor.server.getPlayerList().remove(actor); }
        });
    }
    @GameTest(template = "empty", timeoutTicks = 120)
    public static void enderDuplicateAndForeignContainerCannotMoveOwnedItems(GameTestHelper helper) {
        var pos = helper.absolutePos(new BlockPos(2, 2, 2)); var actor = actor(helper, pos); var menu = ender(helper, actor, pos); var original = saber();
        try {
            actor.getInventory().setItem(0, original.copy()); actor.getEnderChestInventory().setItem(0, original.copy());
            menu.clicked(0, 0, ClickType.PICKUP, actor);
            helper.assertTrue(menu.getCarried().isEmpty() && ItemStack.matches(actor.getInventory().getItem(0), original)
                    && ItemStack.matches(actor.getEnderChestInventory().getItem(0), original), "Duplicate identities must be refused without erasing either source");
            var foreign = ChestMenu.threeRows(33, actor.getInventory(), new PlayerEnderChestContainer());
            helper.assertFalse(RareEnderStorage.owned(actor, foreign) || RareEnderStorage.accessible(actor, foreign), "A different Ender container cannot acquire this actor's ownership contract");
            actor.getInventory().setItem(0, ItemStack.EMPTY);
            helper.getLevel().removeBlock(pos, false);
            menu.clicked(0, 0, ClickType.PICKUP, actor);
            helper.assertTrue(menu.getCarried().isEmpty() && ItemStack.matches(actor.getEnderChestInventory().getItem(0), original), "A missing active block must leave the sole Ender item untouched");
            helper.succeed();
        } finally { actor.server.getPlayerList().remove(actor); }
    }
}
