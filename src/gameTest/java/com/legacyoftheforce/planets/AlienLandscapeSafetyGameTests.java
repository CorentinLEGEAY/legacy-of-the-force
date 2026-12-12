package com.legacyoftheforce.planets;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("legacyoftheforce")
@PrefixGameTestTemplate(false)
public final class AlienLandscapeSafetyGameTests {
    @GameTest(template="empty",timeoutTicks=100)
    public static void directPlacementCannotTerraceAnExistingServerWorld(GameTestHelper helper){
        var level=helper.getLevel();var position=helper.absolutePos(new BlockPos(1,1,1));
        var chunk=new ChunkPos(position);if(chunk.x==0&&chunk.z==0)position=position.offset(32,0,0);
        level.setBlock(position,Blocks.STONE.defaultBlockState(),2);var before=level.getBlockState(position);
        var feature=new AlienLandscapeFeature();
        boolean placed=feature.place(new AlienLandscapeFeature.Settings("tatooine",1,8,0,1,8),level,
                level.getChunkSource().getGenerator(),RandomSource.create(1234),position);
        helper.assertFalse(placed,"Direct feature placement must refuse an already existing ServerLevel");
        helper.assertTrue(level.getBlockState(position).equals(before),"The existing ordinary stone must remain untouched");
        helper.succeed();
    }
}
