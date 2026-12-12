package com.legacyoftheforce.client;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.bosses.*;
import com.legacyoftheforce.core.operation.AtomicNbtFile;
import com.legacyoftheforce.lightsaber.SaberContent;
import java.util.*;
import java.nio.file.Files;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Real client inputs/protocol only: never accesses the integrated server or changes health/position. */
@EventBusSubscriber(modid="legacyoftheforce",value=Dist.CLIENT)
public final class BossNetworkClientDriver {
    private static final long STARTED=System.nanoTime();
    private static final boolean CAMPAIGN=BossNetworkRoute.campaign();
    private static final Set<UUID> PHASE_TWO=new HashSet<>(),SIGNATURES=new HashSet<>();
    private static final Map<UUID,Seen> SEEN=new LinkedHashMap<>();
    private static final class Seen {
        final UUID id;final String kind;final Set<Integer> phases=new TreeSet<>();boolean ice,signature,defeated,iceInteracted;int observedPhase=-1,capturedPhase=-1;long phaseAt;long lastIcePush=-100;int guards,forceAttempts;BossAttack lastAttack=BossAttack.NONE;int lastWindup;
        Seen(IlumBossEntity boss) { id=boss.getUUID();kind=boss.kind().name(); }
        CompoundTag tag() { var tag=new CompoundTag();tag.putUUID("encounter",id);tag.putString("kind",kind);tag.putIntArray("phases",phases.stream().mapToInt(Integer::intValue).toArray());tag.putBoolean("ice",ice);tag.putBoolean("signature",signature);tag.putBoolean("defeated",defeated);tag.putBoolean("phaseTwoAcknowledged",PHASE_TWO.contains(id));tag.putBoolean("damagingSignatureAcknowledged",SIGNATURES.contains(id));return tag; }
    }
    private static long ticks,lastAction,lastUse,lastAttack,lastGuard,forceAt,lastFood;
    private static int attacks,guards,forces,menuClicks,itemUses;
    private static int edgeRecoveryTicks,jumpInputTicks,attackPhase,lineOfSightRecoveryTicks;
    private static double endurance=100;
    private static boolean connected,finished,failed,eating,backedUp;
    private static final boolean SOLO=Boolean.getBoolean("lotf.validation.bossSolo"), RECOVER=Boolean.getBoolean("lotf.validation.bossSoloRecover");
    private static int foodCount,fluidStage;private static long fluidAfter;private static CompoundTag fluidPrediction;
    private static BlockPos altar;
    private static final BossArenaWalkRecovery SIGHT_ROUTE=new BossArenaWalkRecovery();
    private static UUID joiningEncounter, joinedEncounter;
    private static IlumBossEntity previous;
    private static Seen pendingIcePush;private static long pendingIceAt;
    private static CompoundTag cached;
    private static void require(boolean condition,String message) { if(!condition) throw new IllegalStateException(message); }
    @SubscribeEvent public static void feedback(ClientChatReceivedEvent.System event) {
        if(!Boolean.getBoolean("lotf.validation.bossNetwork")) return;
        String message=event.getMessage().getString();
        if(event.getMessage().getContents() instanceof TranslatableContents joined
                && joined.getKey().equals("boss.legacyoftheforce.joined") && joiningEncounter!=null)
            joinedEncounter=joiningEncounter;
        if(CAMPAIGN&&message.startsWith("LOTF_BOSS_PHASE2 "))PHASE_TWO.add(UUID.fromString(message.substring(17)));
        if(CAMPAIGN&&message.startsWith("LOTF_BOSS_SIGNATURE "))SIGNATURES.add(UUID.fromString(message.substring(20)));
        if(event.getMessage().getContents() instanceof TranslatableContents feedback && feedback.getKey().equals("force.legacyoftheforce.mob_pushed") && pendingIcePush!=null && ticks-pendingIceAt<10) { pendingIcePush.iceInteracted=true;pendingIcePush=null; }
        if(event.getMessage().getContents() instanceof TranslatableContents text && text.getKey().startsWith("saber.legacyoftheforce.") && text.getArgs().length>0 && text.getArgs()[0] instanceof Number number) endurance=number.doubleValue();
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if(!Boolean.getBoolean("lotf.validation.bossNetwork")) return;var mc=Minecraft.getInstance();ticks++;
        if(finished || failed) { if(SOLO || mc.getConnection()==null) mc.stop();return; }
        try {
            require((System.nanoTime()-STARTED)/1_000_000_000L<(CAMPAIGN?1320:720),"Client boss scenario timed out");
            if(SOLO && !backedUp && mc.screen instanceof BackupConfirmScreen confirm
                && mc.gameDirectory.toPath().toAbsolutePath().normalize().getFileName().toString().startsWith("run-boss-client-solo-")
                && (confirm.getTitle().getString().equals(Component.translatable("selectWorld.backupQuestion.experimental").getString()) || confirm.getTitle().getString().equals(Component.translatable("selectWorld.backupQuestion.customized").getString()))) {
                var label=Component.translatable("selectWorld.backupJoinConfirmButton").getString();
                var button=confirm.children().stream().filter(w->w instanceof Button b && b.getMessage().getString().equals(label)).map(w->(Button)w).findFirst().orElseThrow();
                backedUp=true;button.onPress();LegacyOfTheForce.LOGGER.info("BOSS_SOLO_NATIVE_BACKUP_AND_LOAD");return;
            }
            if(SOLO && Files.exists(mc.gameDirectory.toPath().resolve("saves/BossValidation/validation/boss-network-failed.nbt"))) throw new IllegalStateException("Integrated validator failed; preserve proof");
            if(connected && mc.getConnection()==null) { finish(mc);return; }
            if(mc.player==null || mc.level==null || mc.gameMode==null || mc.getConnection()==null) return;
            connected=true;attackPhase=mc.player.getGameProfile().getName().equals("ForceTesterTwo")?20:0;cache(mc);
            if(SOLO && Files.exists(mc.gameDirectory.toPath().resolve("saves/BossValidation/validation/"+(RECOVER ? "boss-solo-recovered.nbt" : "boss-network-server.nbt")))) {
                controls(mc,false,false,false);
                if(RECOVER) {
                    var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putLong("pid",ProcessHandle.current().pid());proof.put("lastPlayer",cached);
                    AtomicNbtFile.write(mc.gameDirectory.toPath().resolve("validation/boss-solo-recovery-client.nbt"),proof,262144);finished=true;LegacyOfTheForce.LOGGER.info("BOSS_SOLO_RECOVERY_CLIENT_PASS");mc.stop();
                } else finish(mc);
                return;
            }
            if(RECOVER) { controls(mc,false,false,false);return; }
            require(mc.player.isAlive(),"Client died during the real duel");
            if(!mc.level.dimension().location().toString().equals("legacyoftheforce:"+BossNetworkRoute.planet()) || !mc.player.getInventory().getItem(0).is(SaberContent.SABER.get())) { controls(mc,false,false,false);return; }
            if(ticks-lastAction>20) endurance=Math.min(100,endurance+.25);
            if(altar==null || mc.player.distanceToSqr(Vec3.atCenterOf(altar))>150) { altar=findAltar(mc);previous=null;forceAt=0; }
            if(altar==null) { controls(mc,false,false,false);return; }
            IlumBossEntity boss=null;ArenaIceEntity ice=null;
            for(Entity entity:mc.level.entitiesForRendering()) {
                if(entity instanceof IlumBossEntity candidate && candidate.isAlive() && mc.player.distanceToSqr(candidate)<144) boss=candidate;
                if(entity instanceof ArenaIceEntity candidate && candidate.isAlive() && mc.player.distanceToSqr(candidate)<36 && (ice==null || mc.player.distanceToSqr(candidate)<mc.player.distanceToSqr(ice))) ice=candidate;
            }
            if(previous!=null && !previous.isAlive()) { var seen=SEEN.get(previous.getUUID());if(seen!=null) seen.defeated=true; }
            if(mc.player.containerMenu instanceof ChestMenu chest && chest.getRowCount()==1) {
                controls(mc,false,false,false);
                if(ticks-lastUse>=12) {
                    var menu=mc.player.containerMenu;
                    if(menu.slots.subList(0,9).stream().anyMatch(slot->slot.hasItem())) { mc.gameMode.handleInventoryMouseClick(menu.containerId,0,0,ClickType.PICKUP,mc.player);menuClicks++;lastUse=ticks; }
                    else { require(menu.getCarried().isEmpty(),"Collected loot cannot remain on cursor");mc.player.closeContainer();lastUse=ticks; }
                }
                cache(mc);return;
            }
            if(boss==null) {
                face(mc,Vec3.atCenterOf(altar));double distance=mc.player.position().subtract(Vec3.atBottomCenterOf(altar)).multiply(1,0,1).length();
                controls(mc,distance>1.8,false,false);mc.player.getInventory().selected=0;
                useAltar(mc);return;
            }
            previous=boss;var seen=SEEN.computeIfAbsent(boss.getUUID(),ignored->new Seen(previous));seen.phases.add(boss.phase());seen.ice|=ice!=null;if(ice!=null && ice.hurtTime>0) seen.iceInteracted=true;
            if(seen.observedPhase!=boss.phase()){seen.observedPhase=boss.phase();seen.phaseAt=ticks;}
            if(SOLO&&boss.phase()==2&&!seen.iceInteracted)
                require(ticks-seen.phaseAt<1800,"Solo ice counter not observed within ninety native seconds");
            // Seeing an encounter does not enroll this socket. Use the production altar
            // and wait for its server acknowledgement before attempting combat.
            if(!boss.getUUID().equals(joinedEncounter)) {
                joiningEncounter=boss.getUUID();
                double distance=mc.player.position().subtract(Vec3.atBottomCenterOf(altar)).multiply(1,0,1).length();
                controls(mc,distance>1.8,false,false);mc.player.getInventory().selected=0;
                useAltar(mc);return;
            }
            if(CAMPAIGN){
                if(boss.phase()==2&&!PHASE_TWO.contains(boss.getUUID())||boss.phase()==3&&!SIGNATURES.contains(boss.getUUID()))
                    require(ticks-seen.phaseAt<1800,"Specific phase effect not observed within ninety native seconds: "+boss.kind()+"/"+boss.attack());
                if(boss.phase()>0&&seen.capturedPhase!=boss.phase()&&ticks-seen.phaseAt>=10){
                    require(mc.getMainRenderTarget().width>=640&&mc.getMainRenderTarget().height>=360,
                            "Native combat framebuffer is too small; keep both test windows restored on display 3");
                    seen.capturedPhase=boss.phase();net.minecraft.client.Screenshot.grab(mc.gameDirectory,"boss-"+boss.kind().name().toLowerCase(java.util.Locale.ROOT)+"-phase"+boss.phase()+".png",mc.getMainRenderTarget(),ignored->{});
                }
            }
            var signature=BossNetworkRoute.signature(boss.kind());
            if(seen.lastAttack==signature && seen.lastWindup>0 && boss.windup()==0) seen.signature=true;
            if((seen.lastAttack==BossAttack.SLASH || seen.lastAttack==BossAttack.HEAVY) && seen.lastWindup>0 && boss.windup()==0 && seen.forceAttempts<3) forceAt=ticks+3;
            seen.lastAttack=boss.attack();seen.lastWindup=boss.windup();
            if(Boolean.getBoolean("lotf.validation.bossFluids") && boss.kind()==BossKind.GUARDIAN && fluidStage<2) {
                controls(mc,false,false,false);var target=altar.north(3).east(2);mc.player.getInventory().selected=2;
                if(fluidStage==0) {
                    require(mc.player.getInventory().getItem(2).is(Items.WATER_BUCKET),"Fixture water bucket must be synchronized before prediction");
                    face(mc,Vec3.atBottomCenterOf(target).add(0,-.01,0));mc.gameMode.useItem(mc.player,InteractionHand.MAIN_HAND);
                    require(mc.player.getInventory().getItem(2).is(Items.BUCKET) && mc.level.getFluidState(target).is(net.minecraft.tags.FluidTags.WATER),"Native client must actually predict water placement and empty the bucket");
                    fluidPrediction=new CompoundTag();fluidPrediction.putBoolean("predictedWater",true);fluidPrediction.putBoolean("predictedEmptyBucket",true);fluidPrediction.putLong("target",target.asLong());fluidStage=1;fluidAfter=ticks+20;
                } else if(ticks>=fluidAfter) {
                    require(mc.level.getFluidState(target).isEmpty(),"Server acknowledgment must roll back the predicted water");
                    require(mc.player.getInventory().getItem(2).is(Items.WATER_BUCKET),"Server must restore the client's predicted bucket contents");
                    fluidPrediction.putBoolean("waterRolledBack",true);fluidPrediction.putBoolean("bucketRestored",true);fluidStage=2;mc.player.getInventory().selected=0;
                    LegacyOfTheForce.LOGGER.info("BOSS_FLUID_PREDICTION_PASS");
                }
                cache(mc);return;
            }
            if(boss.phase()==0) { controls(mc,false,false,false);mc.player.getInventory().selected=0;useAltar(mc);return; }
            if(eating) {
                face(mc,boss.getEyePosition());mc.player.getInventory().selected=1;
                if(mc.player.getInventory().getItem(1).getCount()<foodCount || ticks-lastFood>40) {
                    controls(mc,false,false,false);if(mc.player.isUsingItem()) mc.gameMode.releaseUsingItem(mc.player);eating=false;mc.player.getInventory().selected=0;
                } else controls(mc,false,false,true);
                return;
            }
            if(mc.player.getHealth()<13 && ticks-lastFood>100 && mc.player.getInventory().getItem(1).is(Items.GOLDEN_APPLE)) {
                face(mc,boss.getEyePosition());controls(mc,false,false,true);mc.player.getInventory().selected=1;foodCount=mc.player.getInventory().getItem(1).getCount();eating=true;
                mc.gameMode.useItem(mc.player,InteractionHand.MAIN_HAND);itemUses++;lastFood=ticks;
                return;
            }
            mc.options.keyUse.setDown(false);mc.player.getInventory().selected=0;
            var center=Vec3.atBottomCenterOf(altar.north(3));
            var offset=mc.player.position().subtract(center);
            // The real arena is a nine-block square. A radius-3.4 circle kept these
            // clients away from a boss using its corners until their credit expired.
            double edge=Math.max(Math.abs(offset.x),Math.abs(offset.z));
            double safeEdge=4.5-mc.player.getBbWidth()/2-.1;
            if(edge>safeEdge) { edgeRecoveryTicks++;face(mc,center.add(0,1,0));controls(mc,true,false,false);return; }
            if(CAMPAIGN&&boss.kind()==BossKind.DESERT_EXILE&&boss.phase()==3&&!SIGNATURES.contains(boss.getUUID())){
                // Stock fixture: Sand Ring reaches six blocks but deliberately spares the inner 42%.
                // Walk into its visible ring for this damage probe; never alter position or health.
                face(mc,boss.getEyePosition());double gap=mc.player.position().subtract(boss.position()).multiply(1,0,1).length();
                controls(mc,gap>3.8,gap<3.2,false);return;
            }
            // The phase signal confirms the boss mechanic, not the player's ice interaction.
            // Leave the obstacles alone only after both observations are complete.
            Entity target=ice!=null && seen.ice && !(CAMPAIGN&&PHASE_TWO.contains(boss.getUUID())&&seen.iceInteracted) && mc.player.hasLineOfSight(ice) ? ice : boss;
            face(mc,target.getEyePosition());double distance=mc.player.position().subtract(target.position()).multiply(1,0,1).length();
            // Give fast shards room to become visible and counterable by this real client.
            boolean awaitShards=target==boss&&boss.kind()==BossKind.FROST_LORD&&boss.phase()==2&&!seen.iceInteracted;
            controls(mc,distance>(awaitShards?4.8:2.15),distance<(awaitShards?4.2:1.45),false);
            if(target==boss&&SIGHT_ROUTE.step(mc,target,altar,ticks)){lineOfSightRecoveryTicks++;cache(mc);return;}
            if(!mc.player.hasLineOfSight(target))sidestepOccluder(mc,target);
            if(target==ice && !seen.iceInteracted && ticks-seen.lastIcePush>=40) {
                // Native orientation precedes the command; a fast projectile cannot wait for next tick's movement packet.
                mc.getConnection().send(new ServerboundMovePlayerPacket.Rot(mc.player.getYRot(),mc.player.getXRot(),mc.player.onGround()));
                mc.getConnection().sendCommand("lotf force push");forces++;seen.lastIcePush=ticks;pendingIcePush=seen;pendingIceAt=ticks;
            }
            if(forceAt>0 && ticks>=forceAt && target==boss && seen.forceAttempts<3) {
                mc.getConnection().sendCommand("lotf force push");forces++;seen.forceAttempts++;forceAt=0;
            }
            if(target==boss && (boss.attack()==BossAttack.SLASH || boss.attack()==BossAttack.HEAVY) && boss.windup()>0 && boss.windup()<=5 && ticks-lastGuard>=24 && endurance>=15 && seen.guards<4) {
                mc.getConnection().sendCommand("lotf saber guard");guards++;seen.guards++;lastGuard=ticks;lastAction=ticks;endurance-=12;
            }
            boolean waitMechanic=CAMPAIGN
                    ?boss.phase()==2&&!PHASE_TWO.contains(boss.getUUID())||boss.phase()==3&&!SIGNATURES.contains(boss.getUUID())
                    :boss.phase()==2&&(!seen.ice||!seen.iceInteracted)||boss.phase()==3&&!seen.signature;
            // These clients often converged on the same tick after a shared phase signal.
            // Vanilla ignores an equal/weaker hit during its damage cooldown. Cooperate
            // through normal input timing; never bypass that immunity on the server.
            boolean attackTurn=!CAMPAIGN||target==ice||Math.floorMod(mc.level.getGameTime()-attackPhase,60)<3;
            if((target==ice || !waitMechanic) && attackTurn && ticks-lastAttack>=45 && endurance>=22 && mc.player.hasLineOfSight(target) && target.getBoundingBox().distanceToSqr(mc.player.getEyePosition())<=7) {
                mc.gameMode.attack(mc.player,target);mc.player.swing(InteractionHand.MAIN_HAND);attacks++;lastAttack=ticks;lastAction=ticks;endurance-=8;
            }
            cache(mc);
        } catch(Exception failure) {
            failed=true;controls(mc,false,false,false);if(mc.player!=null && mc.level!=null) cache(mc);
            try { var proof=new CompoundTag();attackTiming(proof);proof.putString("error",failure.toString());if(cached!=null) proof.put("lastPlayer",cached);proof.putInt("attacks",attacks);proof.putInt("guards",guards);proof.putInt("forces",forces);proof.putDouble("estimatedEndurance",endurance);var battles=new ListTag();SEEN.values().forEach(s->battles.add(s.tag()));proof.put("battles",battles);AtomicNbtFile.write(mc.gameDirectory.toPath().resolve("validation/boss-network-client-failed.nbt"),proof,262144); }
            catch(Exception snapshotFailure) { failure.addSuppressed(snapshotFailure); }
            LegacyOfTheForce.LOGGER.error("BOSS_NETWORK_CLIENT_FAILED",failure);
        }
    }
    private static BlockPos findAltar(Minecraft mc) {
        BlockPos selected=null;double distance=Double.MAX_VALUE;
        for(var pos:BlockPos.betweenClosed(mc.player.blockPosition().offset(-6,-2,-6),mc.player.blockPosition().offset(6,2,6))) {
            var state=mc.level.getBlockState(pos);if(BossNetworkRoute.kinds().stream().noneMatch(kind->state.is(BossContent.altar(kind)))) continue;
            double value=mc.player.distanceToSqr(Vec3.atCenterOf(pos));if(value<distance) { selected=pos.immutable();distance=value; }
        }
        return selected;
    }
    private static void useAltar(Minecraft mc) {
        face(mc,Vec3.atCenterOf(altar));if(ticks-lastUse<20 || mc.player.getEyePosition().distanceToSqr(Vec3.atCenterOf(altar))>16) return;
        mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(altar),Direction.NORTH,altar,false));lastUse=ticks;
    }
    private static void face(Minecraft mc,Vec3 target) {
        var delta=target.subtract(mc.player.getEyePosition());mc.player.setYRot((float)(Math.atan2(delta.z,delta.x)*180/Math.PI-90));mc.player.setXRot((float)(-Math.atan2(delta.y,Math.sqrt(delta.x*delta.x+delta.z*delta.z))*180/Math.PI));
    }
    private static void controls(Minecraft mc,boolean forward,boolean back,boolean use) {
        mc.options.keyUp.setDown(forward);mc.options.keyDown.setDown(back);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keyUse.setDown(use);
        boolean jump=forward&&mc.player!=null&&mc.player.horizontalCollision&&mc.player.onGround();
        mc.options.keyJump.setDown(jump);if(jump)jumpInputTicks++;
    }
    private static void sidestepOccluder(Minecraft mc,Entity target){
        // Distance alone parked a client behind an arena obstruction for over fifty
        // seconds. Seek another real view angle; do not waive the server's sight check.
        lineOfSightRecoveryTicks++;
        var forward=target.position().subtract(mc.player.position()).multiply(1,0,1).normalize();
        var right=new Vec3(-forward.z,0,forward.x);
        var toCenter=Vec3.atBottomCenterOf(altar.north(3)).subtract(mc.player.position());
        double edge=Math.max(Math.abs(toCenter.x),Math.abs(toCenter.z)),bias=right.dot(toCenter);
        boolean moveRight=edge>3&&Math.abs(bias)>.1?bias>0:Math.floorMod(ticks/40+(attackPhase==20?1:0),2)==0;
        mc.options.keyRight.setDown(moveRight);mc.options.keyLeft.setDown(!moveRight);
        boolean jump=mc.player.horizontalCollision&&mc.player.onGround();
        boolean alreadyJumping=mc.options.keyJump.isDown();mc.options.keyJump.setDown(jump);if(jump&&!alreadyJumping)jumpInputTicks++;
    }
    private static void cache(Minecraft mc) {
        var tag=new CompoundTag();tag.putUUID("owner",mc.player.getUUID());tag.putString("dimension",mc.level.dimension().location().toString());tag.put("Inventory",mc.player.getInventory().save(new ListTag()));tag.putFloat("health",mc.player.getHealth());
        var position=new ListTag();for(double axis:new double[]{mc.player.getX(),mc.player.getY(),mc.player.getZ()})position.add(DoubleTag.valueOf(axis));tag.put("Pos",position);cached=tag;
    }
    private static void finish(Minecraft mc) throws Exception {
        require(cached!=null && SEEN.size()==2 && SEEN.values().stream().allMatch(s->s.phases.containsAll(Set.of(1,2,3)) && (CAMPAIGN?PHASE_TWO.contains(s.id)&&SIGNATURES.contains(s.id):s.ice) && s.signature && s.defeated),"Both client-observed fights must finish all mechanics before disconnect");
        var proof=new CompoundTag();attackTiming(proof);proof.putInt("schemaVersion",1);proof.putLong("pid",ProcessHandle.current().pid());proof.putString("planet",BossNetworkRoute.planet());proof.putBoolean("campaign",CAMPAIGN);proof.put("lastPlayer",cached);var battles=new ListTag();SEEN.values().forEach(s->battles.add(s.tag()));proof.put("battles",battles);
        if(Boolean.getBoolean("lotf.validation.bossFluids")) { require(fluidStage==2,"Native fluid rollback scenario required");proof.put("fluidPrediction",fluidPrediction); }
        proof.putInt("attacks",attacks);proof.putInt("guards",guards);proof.putInt("forces",forces);proof.putInt("menuClicks",menuClicks);proof.putInt("itemUses",itemUses);
        proof.putInt("edgeRecoveryTicks",edgeRecoveryTicks);proof.putInt("jumpInputTicks",jumpInputTicks);proof.putInt("lineOfSightRecoveryTicks",lineOfSightRecoveryTicks);
        AtomicNbtFile.write(mc.gameDirectory.toPath().resolve("validation/boss-network-client.nbt"),proof,262144);finished=true;LegacyOfTheForce.LOGGER.info("BOSS_NETWORK_CLIENT_PASS");mc.stop();
    }
    private static void attackTiming(CompoundTag proof){proof.putInt("bossAttackPeriodTicks",CAMPAIGN?60:45);proof.putInt("bossAttackPhaseTicks",CAMPAIGN?attackPhase:0);proof.putInt("lineOfSightRecoveryTicks",lineOfSightRecoveryTicks);proof.putInt("sightRoutePlans",SIGHT_ROUTE.plans());proof.put("sightRoute",SIGHT_ROUTE.diagnostics());}
}
