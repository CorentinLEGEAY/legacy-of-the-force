package com.legacyoftheforce.bosses;

import com.legacyoftheforce.core.operation.VerifiedChunkSaveBarrier;
import java.io.IOException;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.gametest.*;

/** Publication contract only: no claim of twelve completed fights or earned rewards. */
@GameTestHolder("legacyoftheforce")
@PrefixGameTestTemplate(false)
public final class BossAltarRewardGameTests {
    @GameTest(template = "empty", timeoutTicks = 120)
    public static void ineligibleVictoryLeavesEveryAltarEmptyAndReusable(GameTestHelper helper) throws IOException {
        var level = helper.getLevel();
        var blocks = BuiltInRegistries.BLOCK.stream().filter(block -> block instanceof BossAltarBlock)
                .map(block -> (BossAltarBlock) block).toList();
        helper.assertTrue(blocks.size() == BossKind.values().length
                && blocks.stream().map(BossAltarBlock::kind).distinct().count() == BossKind.values().length,
                "Every registered boss kind must have its real native altar");
        var positions = new HashSet<BlockPos>(); var victories = new HashMap<BlockPos, UUID>();
        for (int index = 0; index < blocks.size(); index++) {
            var block = blocks.get(index); var pos = helper.absolutePos(new BlockPos(1 + index % 4, 1, 1 + index / 4));
            level.setBlockAndUpdate(pos, block.defaultBlockState());
            var altar = (BossAltarEntity) level.getBlockEntity(pos); var first = UUID.randomUUID();
            altar.publish(first, false);
            helper.assertTrue(altar.isEmpty() && first.equals(altar.lootVictory()) && altar.pendingClaim() == null,
                    block.kind() + " must stamp an ineligible victory without publishing any inaccessible loot");
            // A later victory must not be blocked by an uncollectible residual item.
            var next = UUID.randomUUID(); altar.publish(next, false);
            helper.assertTrue(altar.isEmpty() && next.equals(altar.lootVictory()), "Empty ineligible publication must remain reusable");
            positions.add(pos); victories.put(pos, next);
        }
        new VerifiedChunkSaveBarrier().persist(level, positions);
        for (var pos : positions) {
            var chunk = level.getChunkSource().chunkMap.read(new ChunkPos(pos)).join().orElseThrow();
            var saved = chunk.getList("block_entities", Tag.TAG_COMPOUND).stream().map(raw -> (CompoundTag) raw)
                    .filter(raw -> raw.getInt("x") == pos.getX() && raw.getInt("y") == pos.getY() && raw.getInt("z") == pos.getZ()).findFirst().orElseThrow();
            helper.assertTrue(saved.getList("Items", Tag.TAG_COMPOUND).isEmpty() && saved.getUUID("lootVictory").equals(victories.get(pos)),
                    "Native region must preserve the victory stamp and zero ineligible items");
            var altar = (BossAltarEntity) level.getBlockEntity(pos);
            altar.publish(UUID.randomUUID(), true);
            helper.assertFalse(altar.isEmpty(), "Fix must preserve eligible publication after an ineligible victory");
        }
        helper.succeed();
    }
}
