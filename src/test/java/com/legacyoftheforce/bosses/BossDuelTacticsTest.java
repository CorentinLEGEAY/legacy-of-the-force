package com.legacyoftheforce.bosses;

import net.minecraft.world.phys.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BossDuelTacticsTest {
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
