package com.legacyoftheforce.force;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Native collision regression cases, prepared for the grouped campaign; not a shield/socket fixture. */
@GameTestHolder("legacyoftheforce")
@PrefixGameTestTemplate(false)
public final class DebrisShieldCollisionGameTests {
    @GameTest(template="empty",timeoutTicks=40)
    public static void coverBehindVictimCannotCancelTheEarlierNativeImpact(GameTestHelper helper) {
        var victim=helper.spawnWithNoFreeWill(EntityType.COW,2.7f,1,1.5f);
        var arrow=helper.spawn(EntityType.ARROW,1.1f,1.4f,1.5f);
        arrow.setNoGravity(true);arrow.setDeltaMovement(3.5,0,0);arrow.setBaseDamage(2);
        var start=arrow.position();var end=start.add(arrow.getDeltaMovement());
        float health=victim.getHealth();
        double nativeImpact=DebrisShieldController.firstNativeCollision(arrow,start,end);
        var frontCover=new AABB(start.x+.2,start.y-.2,start.z-.2,start.x+.4,start.y+.2,start.z+.2);
        var rearCover=frontCover.move(2.2,0,0);
        helper.assertTrue(frontCover.clip(start,end).orElseThrow().distanceToSqr(start)<nativeImpact,
                "A held shape before the victim must remain eligible to intercept");
        helper.assertTrue(rearCover.clip(start,end).orElseThrow().distanceToSqr(start)>nativeImpact,
                "A held shape behind the victim must be rejected before spending or discarding");
        helper.assertTrue(arrow.position().equals(start)&&!arrow.isRemoved()&&victim.getHealth()==health,
                "Finding the native collision must not itself apply or cancel an impact");
        arrow.tick();
        helper.assertTrue(victim.getHealth()<health,"The earlier impact must still inflict real native damage");
        helper.succeed();
    }

    @GameTest(template="empty",timeoutTicks=40)
    public static void nativeWallBeforeVictimWinsWithoutApplyingTheQuery(GameTestHelper helper) {
        helper.setBlock(new BlockPos(2,1,1),Blocks.STONE);
        var victim=helper.spawnWithNoFreeWill(EntityType.COW,3.7f,1,1.5f);
        var arrow=helper.spawn(EntityType.ARROW,1.1f,1.4f,1.5f);
        arrow.setNoGravity(true);arrow.setDeltaMovement(3.5,0,0);arrow.setBaseDamage(2);
        var start=arrow.position();var end=start.add(arrow.getDeltaMovement());
        float health=victim.getHealth();
        double distance=DebrisShieldController.firstNativeCollision(arrow,start,end);
        helper.assertTrue(distance>0&&distance<1,"The wall face must bound the segment before the cow");
        helper.assertTrue(!arrow.inGround&&victim.getHealth()==health,"The query must leave the arrow and victim untouched");
        arrow.tick();
        helper.assertTrue(arrow.inGround&&victim.getHealth()==health,"Native tick must embed in stone without hurting through it");
        helper.succeed();
    }

    @GameTest(template="empty",timeoutTicks=40)
    public static void nativeOwnerExclusionIsNotReimplementedAsAnAllEntityRay(GameTestHelper helper) {
        var owner=helper.spawnWithNoFreeWill(EntityType.COW,2.7f,1,1.5f);
        var arrow=helper.spawn(EntityType.ARROW,1.1f,1.4f,1.5f);
        arrow.setOwner(owner);arrow.setDeltaMovement(3.5,0,0);
        var start=arrow.position();var end=start.add(arrow.getDeltaMovement());
        helper.assertTrue(Double.isInfinite(DebrisShieldController.firstNativeCollision(arrow,start,end)),
                "The owner's root vehicle must be excluded until the native arrow has left it");
        // setOwner(null) is a native no-op; create a genuinely unowned comparison projectile.
        var unowned=helper.spawn(EntityType.ARROW,1.1f,1.4f,1.5f);unowned.setDeltaMovement(3.5,0,0);
        helper.assertTrue(unowned.getOwner()==null&&Double.isFinite(DebrisShieldController.firstNativeCollision(unowned,start,end)),
                "The same cow without the native ownership exclusion must bound the ray");
        helper.succeed();
    }
}
