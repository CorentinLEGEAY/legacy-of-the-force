package com.legacyoftheforce.bosses;

import java.util.Optional;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Bounded footwork goals; vanilla pathfinding and ArenaMovement still decide actual motion. */
final class BossDuelTactics {
    static double attackApproachSquared(BossAttack attack,double stanceSquared,double range){
        // Guard/reposition actions and ground-targeted heat zones use stance distance.
        // Direct strikes and caster-centred waves must enter their real effect reach.
        return attack.damage==0||attack==BossAttack.HEAT_POOL||attack==BossAttack.ERUPTION
                ?stanceSquared:Math.min(stanceSquared,range*range);
    }
    static boolean prefersRange(BossKind kind,int phase){
        // These duelists keep their middle-phase Force setup at range, then close
        // for the nova / mire wave rather than repeatedly casting beyond its reach.
        return kind==BossKind.FROST_LORD||kind==BossKind.FORCE_HERMIT?phase==2
                :kind==BossKind.DESERT_EXILE||kind==BossKind.FLAME_LORD||kind==BossKind.ILLUSION_MASTER||kind==BossKind.RELIC_LORD;
    }
    static Optional<Vec3> destination(BossKind kind,int phase,Vec3 boss,Vec3 target,AABB arena,double halfWidth,
            double closeRange,double rangedRange,double side,int beat){
        if(!Double.isFinite(boss.lengthSqr())||!Double.isFinite(target.lengthSqr())||!Double.isFinite(halfWidth)
                ||!Double.isFinite(closeRange)||!Double.isFinite(rangedRange)||!Double.isFinite(side)||side<0||halfWidth<0||closeRange<1||rangedRange<1)return Optional.empty();
        double margin=halfWidth+.1;
        if(arena.getXsize()<=margin*2||arena.getZsize()<=margin*2)return Optional.empty();
        var radial=boss.subtract(target).multiply(1,0,1);
        if(radial.lengthSqr()<.001)radial=new Vec3(0,0,1);
        radial=radial.normalize();var tangent=new Vec3(-radial.z,0,radial.x);
        double preferred=prefersRange(kind,phase)?rangedRange:closeRange;
        double sign=(beat&1)==0?1:-1;
        var direction=radial.add(tangent.scale(side*sign)).normalize();
        var desired=target.add(direction.scale(preferred));
        return Optional.of(new Vec3(Math.clamp(desired.x,arena.minX+margin,arena.maxX-margin),boss.y,
                Math.clamp(desired.z,arena.minZ+margin,arena.maxZ-margin)));
    }
    private BossDuelTactics(){}
}
