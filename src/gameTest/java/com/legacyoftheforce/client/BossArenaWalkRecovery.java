package com.legacyoftheforce.client;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Test-only, bounded collision/sight search. Executes real walking keys, never movement writes. */
final class BossArenaWalkRecovery {
    private List<BlockPos> path=List.of();
    private int cursor,plans;
    private long nextPlan,blockedSince=-1,lastTick=-2;
    private UUID targetId;
    int plans(){return plans;}
    boolean step(Minecraft mc,Entity target,BlockPos altar,long tick){
        if(tick!=lastTick+1||!target.getUUID().equals(targetId)){blockedSince=-1;nextPlan=0;}
        lastTick=tick;
        if(mc.player.hasLineOfSight(target)){path=List.of();blockedSince=-1;targetId=null;return false;}
        if(blockedSince<0)blockedSince=tick;
        if(tick-blockedSince>200)throw new IllegalStateException("No native sight route within ten seconds: "+mc.player.position()+" target="+target.position());
        if(!target.getUUID().equals(targetId)||tick>=nextPlan){
            targetId=target.getUUID();path=find(mc,target,altar);cursor=0;plans++;nextPlan=tick+20;
        }
        while(cursor<path.size()){
            var delta=mc.player.position().subtract(Vec3.atBottomCenterOf(path.get(cursor)));
            if(delta.x*delta.x+delta.z*delta.z<.3*.3&&Math.abs(delta.y)<.8)cursor++;else break;
        }
        if(cursor==path.size())return false;
        var goal=Vec3.atBottomCenterOf(path.get(cursor));NativeWalkingDriver.face(mc,goal.add(0,mc.player.getEyeHeight(),0));
        mc.options.keyUp.setDown(true);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);
        mc.options.keyJump.setDown(mc.player.horizontalCollision&&mc.player.onGround());return true;
    }
    net.minecraft.nbt.CompoundTag diagnostics(){
        var tag=new net.minecraft.nbt.CompoundTag();tag.putInt("plans",plans);tag.putInt("cursor",cursor);tag.putLong("blockedSince",blockedSince);
        tag.putIntArray("route",path.stream().flatMapToInt(p->java.util.stream.IntStream.of(p.getX(),p.getY(),p.getZ())).toArray());return tag;
    }
    private static List<BlockPos> find(Minecraft mc,Entity target,BlockPos altar){
        var center=altar.north(3);int y=altar.getY();
        var start=BlockPos.containing(mc.player.getX(),y,mc.player.getZ());
        var queue=new ArrayDeque<BlockPos>();var parents=new HashMap<BlockPos,BlockPos>();
        queue.add(start);parents.put(start,null);BlockPos best=null;double score=Double.POSITIVE_INFINITY;
        while(!queue.isEmpty()){
            var node=queue.removeFirst();var point=Vec3.atBottomCenterOf(node);double gap=point.subtract(target.position()).multiply(1,0,1).length();
            if(!node.equals(start)&&gap>=1.8&&gap<=4.5&&clearSight(mc,point,target)){
                double candidate=point.distanceToSqr(mc.player.position())+Math.pow(gap-2.2,2)*4;
                if(candidate<score){score=candidate;best=node;}
            }
            for(var direction:Direction.Plane.HORIZONTAL){
                var next=node.relative(direction);
                if(Math.abs(next.getX()-center.getX())>4||Math.abs(next.getZ()-center.getZ())>4||parents.containsKey(next))continue;
                if(!walkable(mc,next))continue;
                parents.put(next,node);queue.addLast(next);
            }
            if(parents.size()>82)throw new IllegalStateException("Bounded arena route exceeded its cell budget");
        }
        if(best==null)return List.of();
        var result=new ArrayList<BlockPos>();for(var node=best;!node.equals(start);node=parents.get(node))result.add(node);
        Collections.reverse(result);return List.copyOf(result);
    }
    private static boolean walkable(Minecraft mc,BlockPos feet){
        if(!mc.level.hasChunkAt(feet)||!mc.level.getBlockState(feet.below()).isFaceSturdy(mc.level,feet.below(),Direction.UP))return false;
        var at=Vec3.atBottomCenterOf(feet);var box=mc.player.getBoundingBox().move(at.subtract(mc.player.position()));
        return mc.level.noCollision(mc.player,box);
    }
    private static boolean clearSight(Minecraft mc,Vec3 feet,Entity target){
        var hit=mc.level.clip(new ClipContext(feet.add(0,mc.player.getEyeHeight(),0),target.getEyePosition(),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,mc.player));
        return hit.getType()==HitResult.Type.MISS;
    }
}
