package com.legacyoftheforce.client;
import java.util.*;
import com.legacyoftheforce.speeder.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.client.event.ClientTickEvent;
/** Bounded local sounds follow projected state; they never send input or alter a vehicle. */
public final class SpeederAudio {
    private final Map<UUID,Engine> loops=new HashMap<>();private ClientLevel level;private long ticks;
    private static boolean running(SpeederEntity vehicle){
        if(!vehicle.isAlive()||!Float.isFinite(vehicle.charge())||!Float.isFinite(vehicle.speed())||vehicle.charge()<=0||vehicle.integrity()<=0||!vehicle.isVehicle()&&Math.abs(vehicle.speed())<.005)return false;
        var plan=vehicle.visualPlan();if(plan.isEmpty())return false;for(int i=0;i<plan.get().modules().size();i++)if(plan.get().modules().get(i).kind().getPath().startsWith("engine_")&&vehicle.moduleHealth(i)>0)return true;return false;
    }
    public void tick(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();if(mc.level!=level){loops.values().forEach(Engine::retire);loops.clear();level=mc.level;ticks=0;}
        if(level==null||mc.player==null||mc.isPaused())return;ticks++;
        if(ticks%10!=0)return;var camera=mc.gameRenderer.getMainCamera().getPosition();var candidates=new ArrayList<SpeederEntity>();
        if(ClientConfig.ENGINE_VOLUME.get()>0)for(var entity:level.entitiesForRendering())if(entity instanceof SpeederEntity vehicle&&running(vehicle)&&vehicle.position().distanceToSqr(camera)<=1024)candidates.add(vehicle);
        candidates.sort(Comparator.comparingDouble(v->v.position().distanceToSqr(camera)));if(candidates.size()>8)candidates.subList(8,candidates.size()).clear();var wanted=new HashSet<UUID>();for(var vehicle:candidates)wanted.add(vehicle.getUUID());
        loops.entrySet().removeIf(entry->{var sound=entry.getValue();if(!wanted.contains(entry.getKey())||sound.isStopped()||ticks-sound.born>40&&!mc.getSoundManager().isActive(sound)){sound.retire();return true;}return false;});
        for(var vehicle:candidates)if(!loops.containsKey(vehicle.getUUID())){var sound=new Engine(vehicle,level,ticks);loops.put(vehicle.getUUID(),sound);mc.getSoundManager().play(sound);}
    }
    private static final class Engine extends AbstractTickableSoundInstance {
        final SpeederEntity vehicle;final ClientLevel world;final long born;
        Engine(SpeederEntity vehicle,ClientLevel world,long born){super(SpeederContent.ENGINE_SOUND.get(),SoundSource.BLOCKS,RandomSource.create());this.vehicle=vehicle;this.world=world;this.born=born;looping=true;delay=0;volume=0;pitch=.7f;relative=false;x=vehicle.getX();y=vehicle.getY();z=vehicle.getZ();}
        @Override public boolean canStartSilent(){return true;}
        @Override public boolean canPlaySound(){return Minecraft.getInstance().level==world&&vehicle.isAlive();}
        @Override public void tick(){
            if(Minecraft.getInstance().level!=world||!running(vehicle)||ClientConfig.ENGINE_VOLUME.get()<=0){retire();return;}
            x=vehicle.getX();y=vehicle.getY();z=vehicle.getZ();float drive=(float)Math.clamp(Math.abs(vehicle.speed())/1.5,0,1);
            float target=ClientConfig.ENGINE_VOLUME.get().floatValue()*(.22f+.5f*drive);volume+=(target-volume)*.15f;pitch+=(.7f+.65f*drive-pitch)*.1f;
        }
        void retire(){stop();Minecraft.getInstance().getSoundManager().stop(this);}
    }
}
