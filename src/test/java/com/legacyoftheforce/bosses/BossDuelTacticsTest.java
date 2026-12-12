package com.legacyoftheforce.bosses;

import net.minecraft.world.phys.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BossDuelTacticsTest {
    @Test void shardsFaceThePlayerInsteadOfStartingInsideBothWallsAtTheSavedSoloCorner(){
        var source=new Vec3(123.34999999403954,122.8,-187.10636819399824);
        var target=new Vec3(121.46150348621683,122,-184.56859497069445);
        var pillar=new AABB(122,122,-188,123,126,-187);
        var wall=new AABB(124,122,-190,125,126,-180);
        assertTrue(pillar.contains(source.add(-.8,0,0)));
        assertTrue(wall.contains(source.add(.8,0,0)));
        var starts=BossDuelTactics.shardOrigins(source,target,.7,.95);assertEquals(2,starts.size());
        for(var start:starts){
            var bounds=new AABB(start.x-.475,start.y,start.z-.475,start.x+.475,start.y+.95,start.z+.475);
            assertFalse(bounds.intersects(pillar));assertFalse(bounds.intersects(wall));
            assertTrue(start.subtract(source).dot(target.subtract(source).multiply(1,0,1))>0);
            assertEquals(source.y,start.y);
        }
        assertEquals(2,BossDuelTactics.shardOrigins(source,source,.7,.95).size());
        assertTrue(BossDuelTactics.shardOrigins(new Vec3(Double.NaN,0,0),target,.7,.95).isEmpty());
    }
    @Test void simultaneousShardBoxesNeverOverlapAtAnyHeading(){
        for(int angle=0;angle<360;angle++){
            double radians=Math.toRadians(angle);
            var origins=BossDuelTactics.shardOrigins(Vec3.ZERO,new Vec3(Math.cos(radians)*5,0,Math.sin(radians)*5),.7,.95);
            var a=origins.get(0);var b=origins.get(1);
            var left=new AABB(a.x-.475,a.y,a.z-.475,a.x+.475,a.y+.95,a.z+.475);
            var right=new AABB(b.x-.475,b.y,b.z-.475,b.x+.475,b.y+.95,b.z+.475);
            assertFalse(left.intersects(right),"Overlapping native shard bounds at heading "+angle);
        }
    }
    @Test void approachRespectsDirectEffectReachWithoutConfusingImpactRadiusAndCastDistance(){
        assertEquals(25,BossDuelTactics.attackApproachSquared(BossAttack.RELIC_DRAIN,36,5));
        assertEquals(20.25,BossDuelTactics.attackApproachSquared(BossAttack.MIRE_WAVE,36,4.5));
        assertEquals(7.84,BossDuelTactics.attackApproachSquared(BossAttack.SLASH,36,2.8),1e-12);
        assertEquals(36,BossDuelTactics.attackApproachSquared(BossAttack.SHARDS,36,9));
        assertEquals(36,BossDuelTactics.attackApproachSquared(BossAttack.HEAT_POOL,36,1.35));
        assertEquals(36,BossDuelTactics.attackApproachSquared(BossAttack.ERUPTION,36,1.4));
        assertEquals(36,BossDuelTactics.attackApproachSquared(BossAttack.RELIC_SHIELD,36,4));
    }
    @Test void allTwelveGoalsKeepTheWholeBodyInsideAtEdges(){
        var arena=new AABB(-8,0,-8,8,12,8);
        for(var kind:BossKind.values())for(int beat=0;beat<8;beat++)for(double x:new double[]{-7.5,0,7.5}){
            var boss=new Vec3(x,1,7.5);var target=new Vec3(-x,1,-7.5);
            var result=BossDuelTactics.destination(kind,2,boss,target,arena,.35,2.65,6,.65,beat).orElseThrow();
            assertTrue(result.x>=-7.55&&result.x<=7.55);assertTrue(result.z>=-7.55&&result.z<=7.55);
            assertEquals(1,result.y);assertTrue(Double.isFinite(result.lengthSqr()));
        }
    }
    @Test void rangedCombatantsKeepDistanceWhileDuelistsCloseAndOrbitBothWays(){
        var arena=new AABB(-20,0,-20,20,10,20);var boss=new Vec3(0,1,4);var target=new Vec3(0,1,0);
        var melee=BossDuelTactics.destination(BossKind.GUARDIAN,2,boss,target,arena,.35,2.65,6,.32,0).orElseThrow();
        var ranged=BossDuelTactics.destination(BossKind.FROST_LORD,2,boss,target,arena,.35,2.65,6,.32,0).orElseThrow();
        var reverse=BossDuelTactics.destination(BossKind.GUARDIAN,2,boss,target,arena,.35,2.65,6,.32,1).orElseThrow();
        assertEquals(2.65,melee.distanceTo(target),1e-8);assertEquals(6,ranged.distanceTo(target),1e-8);
        assertTrue(melee.x*reverse.x<0);
    }
    @Test void duelistsCloseForFinalAreaAttackButKeepMiddlePhaseRanged(){
        var arena=new AABB(-20,0,-20,20,10,20);var boss=new Vec3(0,1,4);var target=new Vec3(0,1,0);
        for(var kind:new BossKind[]{BossKind.FROST_LORD,BossKind.FORCE_HERMIT})for(int phase=1;phase<=3;phase++){
            var goal=BossDuelTactics.destination(kind,phase,boss,target,arena,.35,2.65,6,.32,0).orElseThrow();
            assertEquals(phase==2?6:2.65,goal.distanceTo(target),1e-8);
        }
    }
    @Test void coincidentPlayersStayFiniteAndInvalidInputsAreRejected(){
        var arena=new AABB(-2,0,-2,2,5,2);var same=new Vec3(0,1,0);
        assertTrue(Double.isFinite(BossDuelTactics.destination(BossKind.FLAME_LORD,2,same,same,arena,.35,2,6,.32,0).orElseThrow().lengthSqr()));
        assertTrue(BossDuelTactics.destination(BossKind.GUARDIAN,2,new Vec3(Double.NaN,0,0),same,arena,.35,2,6,.32,0).isEmpty());
        assertTrue(BossDuelTactics.destination(BossKind.GUARDIAN,2,same,same,arena,3,2,6,.32,0).isEmpty());
    }
}
