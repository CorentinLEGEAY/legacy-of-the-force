package com.legacyoftheforce.force;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.api.*;
import com.legacyoftheforce.core.config.ServerConfig;
import com.legacyoftheforce.core.operation.*;
import com.legacyoftheforce.rpg.*;
import com.legacyoftheforce.speeder.*;
import com.mojang.brigadier.arguments.LongArgumentType;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.*;
import java.util.function.BooleanSupplier;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.*;

/** Finite two-socket fixture campaign. All actions after the declared initial fixture use the product. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class FinalRuntimeValidation {
    private static final Map<MinecraftServer,Session> SESSIONS=new IdentityHashMap<>();
    private static final List<String> NAMES=List.of("FinalOne","FinalTwo");
    private static final String SHIELD="legacyoftheforce:debris_shield";
    private static final List<String> LEARNING_PATH=List.of("sense","leap","speed","reflexes","debris_shield");
    @FunctionalInterface private interface Work {void run() throws Exception;}
    private record Step(String name,Work enter,BooleanSupplier ready,Work check) {}
    private record CasePlan(String name,List<Step> steps) {}
    private static final class Session {
        final MinecraftServer server;final Path root;final long started;final List<ServerPlayer> actors=new ArrayList<>();
        final Map<Long,UUID> pending=new LinkedHashMap<>();final ListTag initial=new ListTag(),cases=new ListTag(),shots=new ListTag(),sockets=new ListTag();
        final List<CasePlan> plans=new ArrayList<>();final SpeederBlueprint[][] designs=new SpeederBlueprint[2][3];
        long sequence,entered,earliest;int caseIndex,stepIndex,interceptions;boolean initialized,stepEntered,finished,anyFailure;CompoundTag currentCase,unchanged;Probe probe;Mob shooter;
        Session(MinecraftServer server,Path root){this.server=server;this.root=root;started=now();}
        long now(){return server.overworld().getGameTime();}
        ServerPlayer actor(int role){return actors.get(role);}
        void action(int role,String kind,String value){long id=++sequence;pending.put(id,actor(role).getUUID());actor(role).sendSystemMessage(Component.literal("LOTF_FINAL_ACTION "+id+" "+kind+" "+value));}
        void both(String kind,String value){for(int i=0;i<2;i++)action(i,kind,value);}
    }
    private static final class Probe {
        final AbstractArrow arrow;final String expected;final LivingEntity victim;final CompoundTag proof=new CompoundTag();
        double before,cost=Double.NaN;boolean sampled,blocked,damaged,coverInCurrentSegment,coverInAnySegment;String error;
        Probe(AbstractArrow arrow,String expected,LivingEntity victim){this.arrow=arrow;this.expected=expected;this.victim=victim;}
        boolean done(){return error!=null||(expected.equals("blocked")?blocked:damaged);}
    }
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){
        if(!Boolean.getBoolean("lotf.validation.finalCampaign"))return;
        event.getDispatcher().register(Commands.literal("lotf_final_ack").then(Commands.argument("sequence",LongArgumentType.longArg(1,10000)).executes(ctx->{
            var actor=ctx.getSource().getPlayerOrException();var s=SESSIONS.get(actor.server);long id=LongArgumentType.getLong(ctx,"sequence");
            if(s==null||!actor.getUUID().equals(s.pending.get(id)))return 0;s.pending.remove(id);return 1;
        })));
    }
    @SubscribeEvent public static void start(ServerStartedEvent event){
        if(!Boolean.getBoolean("lotf.validation.finalCampaign"))return;var server=event.getServer();
        var root=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        require(server.isDedicatedServer()&&server.getPort()==25589&&root.getParent().getFileName().toString().startsWith("run-final-"),"Isolated final dedicated world required");
        require(!Files.exists(root.resolve("validation/final-runtime-server.nbt")),"Preserve existing final proof");
        require(SpeederConfig.SAVED_BLUEPRINTS.get()==2&&ServerConfig.ENERGY_REGEN_PER_SECOND.get()==0,"Declared capacity2/no-regeneration fixture profile required");
        // Establish declared world rules before the first client can wait at the flat-world spawn.
        server.overworld().getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
        server.overworld().getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(false,server);
        SESSIONS.put(server,new Session(server,root));
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){SESSIONS.remove(event.getServer());}
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        var s=SESSIONS.get(event.getServer());if(s==null||s.finished)return;
        try {
            require(s.now()-s.started<12000,"Final grouped campaign exceeded600server seconds");
            if(!s.initialized){for(var name:NAMES)if(s.server.getPlayerList().getPlayerByName(name)==null)return;initialize(s);return;}
            for(var actor:s.actors)require(actor.isAlive()&&!actor.hasDisconnected()&&s.server.getPlayerList().getPlayer(actor.getUUID())==actor,"Original socket actor must remain alive and connected");
            if(s.caseIndex>=s.plans.size()){finish(s);return;}
            var plan=s.plans.get(s.caseIndex);
            if(s.currentCase==null){s.currentCase=new CompoundTag();s.currentCase.putString("name",plan.name());s.currentCase.put("before",players(s));}
            var step=plan.steps().get(s.stepIndex);
            if(!s.stepEntered){s.entered=s.now();s.earliest=s.now()+2;s.stepEntered=true;LegacyOfTheForce.LOGGER.info("FINAL_NATIVE_STEP {} {}",plan.name(),step.name());step.enter().run();return;}
            require(s.now()-s.entered<400,"Step timed out: "+step.name());
            if(!s.pending.isEmpty()||s.now()<s.earliest||!step.ready().getAsBoolean())return;
            step.check().run();s.stepEntered=false;s.stepIndex++;
            if(s.stepIndex==plan.steps().size())completeCase(s,true,"");
        }catch(Exception failure){
            LegacyOfTheForce.LOGGER.error("FINAL_NATIVE_CASE_FAILED",failure);
            try {
                if(s.currentCase!=null&&s.pending.isEmpty()){completeCase(s,false,failure.toString());}
                else {s.anyFailure=true;write(s);s.finished=true;LegacyOfTheForce.LOGGER.error("FINAL_NATIVE_SERVER_FAILED: no safe continuation with incomplete client actions");}
            }catch(Exception evidenceFailure){s.finished=true;LegacyOfTheForce.LOGGER.error("FINAL_NATIVE_SERVER_FAILED: proof unavailable",evidenceFailure);}
        }
    }
    private static void initialize(Session s)throws Exception{
        require(s.server.getPlayerList().getPlayerCount()==2,"Exactly two native clients required");
        for(var name:NAMES){var actor=s.server.getPlayerList().getPlayerByName(name);require(actor!=null&&actor.isAlive()&&!actor.hasDisconnected(),"Both original actors must be alive before any fixture grant");}
        var world=s.server.overworld();world.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,s.server);
        world.getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(false,s.server);
        for(int role=0;role<2;role++){
            var actor=s.server.getPlayerList().getPlayerByName(NAMES.get(role));var connection=actor.connection.getConnection();
            require(connection.getRemoteAddress() instanceof InetSocketAddress address&&address.getAddress().isLoopbackAddress()&&!connection.isMemoryConnection(),"Genuine loopback socket required");
            require(!s.server.getPlayerList().isOp(actor.getGameProfile())&&actor.gameMode.getGameModeForPlayer()==GameType.SURVIVAL&&actor.getInventory().isEmpty(),"Fresh non-OP survival fixture required");
            var socket=new CompoundTag();socket.putUUID("owner",actor.getUUID());socket.putString("name",NAMES.get(role));socket.putString("remote",connection.getRemoteAddress().toString());socket.putBoolean("memory",connection.isMemoryConnection());socket.putBoolean("operator",s.server.getPlayerList().isOp(actor.getGameProfile()));s.sockets.add(socket);
            var center=camp(role);for(int x=-8;x<=8;x++)for(int z=-8;z<=8;z++){world.getChunkAt(center.offset(x,0,z));world.setBlockAndUpdate(center.offset(x,-1,z),Blocks.STONE.defaultBlockState());for(int y=0;y<5;y++)world.setBlockAndUpdate(center.offset(x,y,z),Blocks.AIR.defaultBlockState());}
            world.setBlockAndUpdate(center.offset(2,0,0),SpeederContent.GARAGE.get().defaultBlockState());
            if(role==0)world.setBlockAndUpdate(source(),Blocks.STONE.defaultBlockState());
            actor.teleportTo(world,center.getX()+.5,center.getY(),center.getZ()+.5,Set.of(),0,0);actor.setDeltaMovement(Vec3.ZERO);actor.resetFallDistance();
            var progress=actor.getData(ProgressAttachments.PLAYER_PROGRESS);var tag=progress.serializeNBT(actor.registryAccess());
            tag.putInt("level",35);tag.putInt("skillPoints",34);tag.putDouble("maxForceEnergy",100);tag.putDouble("forceEnergy",100);progress.deserializeNBT(actor.registryAccess(),tag);
            for(int slot=0;slot<3;slot++){
                var design=SpeederBlueprint.blank(UUID.randomUUID(),actor.getUUID()).withModules(SpeederContent.starterModules()).withName(NAMES.get(role)+"-"+(char)('A'+slot));
                require(BlueprintValidator.inspect(design,SpeederCatalog.definitions(),SpeederConfig.limits()).valid(),"Fixture blueprint must pass the real catalog validator");
                s.designs[role][slot]=design;var item=new ItemStack(SpeederContent.BLUEPRINT_ITEM.get());item.set(SpeederContent.BLUEPRINT.get(),design);actor.getInventory().setItem(slot,item);
            }
            actor.getInventory().setChanged();actor.inventoryMenu.broadcastChanges();ProgressEvents.sync(actor);s.actors.add(actor);s.initial.add(new VerifiedPlayerSaveBarrier().persist(actor));
        }
        require(!s.actor(0).connection.getConnection().getRemoteAddress().equals(s.actor(1).connection.getConnection().getRemoteAddress()),"Distinct native sockets required");
        buildCases(s);s.initialized=true;
    }
    private static BlockPos camp(int role){return new BlockPos(200+32*role,65,200);}
    private static BlockPos source(){return camp(0).offset(0,1,3);}
    private static UUID id(Session s,int role,int slot){return s.designs[role][slot].plan().orElseThrow().id();}
    private static BlueprintLibraryData library(Session s,int role){return s.actor(role).getData(SpeederContent.BLUEPRINT_LIBRARY.get());}
    private static SpeederBlueprint held(Session s,int role){return s.actor(role).getMainHandItem().get(SpeederContent.BLUEPRINT.get());}
    private static long metric(Session s,String id){var snapshot=RuntimeDiagnostics.snapshot(s.server);require(snapshot.unavailable().isEmpty(),"Diagnostic source unavailable");var value=snapshot.values().get(id);require(value!=null,"Missing diagnostic: "+id);return value;}
    private static Step action(Session s,String name,int role,String kind,String value,Work check){return new Step(name,()->s.action(role,kind,value),()->true,check);}
    private static Step both(Session s,String name,String kind,String value,Work check){return new Step(name,()->s.both(kind,value),()->true,check);}
    private static CompoundTag stableState(Session s){var result=new CompoundTag();for(int i=0;i<2;i++){var actor=s.actor(i);var tag=NativeOwnedItems.capture(actor);tag.put("progress",actor.getData(ProgressAttachments.PLAYER_PROGRESS).serializeNBT(actor.registryAccess()));tag.put("learned",actor.getData(ProgressAttachments.LEARNED_POWERS).serializeNBT(actor.registryAccess()));result.put(Integer.toString(i),tag);}return result;}
    private static void buildCases(Session s){
        var archive=new ArrayList<Step>();
        archive.add(both(s,"selectA","slot","0",()->{}));
        archive.add(both(s,"saveA","command","lotf speeder plans save",()->{for(int i=0;i<2;i++)require(library(s,i).size()==1&&library(s,i).find(id(s,i,0)).isPresent(),"A must be saved privately");}));
        archive.add(both(s,"selectB","slot","1",()->{}));
        archive.add(both(s,"saveB","command","lotf speeder plans save",()->{for(int i=0;i<2;i++)require(library(s,i).size()==2,"B must fill the configured archive");}));
        archive.add(both(s,"selectC","slot","2",()->{}));
        archive.add(both(s,"fullRefusal","command","lotf speeder plans save",()->{for(int i=0;i<2;i++)require(library(s,i).size()==2&&library(s,i).find(id(s,i,2)).isEmpty()&&held(s,i).equals(s.designs[i][2]),"Full archive must reject C without touching its physical item");}));
        archive.add(action(s,"peerCannotLoadPrivateId",1,"command","lotf speeder plans load "+id(s,0,0),()->require(held(s,1).equals(s.designs[1][2])&&library(s,1).size()==2,"Peer must not load another player's private ID")));
        archive.add(both(s,"privateLists","command","lotf speeder plans list",()->{}));
        archive.add(action(s,"selectDestinationB",0,"slot","1",()->{}));
        archive.add(action(s,"loadIntoExistingB",0,"command","lotf speeder plans load "+id(s,0,0),()->{var tag=s.designs[0][0].tag();tag.putUUID("blueprintId",id(s,0,1));require(held(s,0).equals(new SpeederBlueprint(tag)),"Load must preserve the physical destination ID");}));
        archive.add(action(s,"updateAtCapacity",0,"command","lotf speeder plans save",()->require(library(s,0).size()==2&&library(s,0).find(id(s,0,1)).orElseThrow().equals(held(s,0)),"Existing ID must update at the archive cap")));
        archive.add(action(s,"forgetRequest",0,"command","lotf speeder plans forget "+id(s,0,0),()->require(library(s,0).size()==2,"Forget requires confirmation")));
        archive.add(action(s,"forgetConfirmed",0,"command","lotf speeder plans forget "+id(s,0,0)+" confirm",()->require(library(s,0).size()==1&&library(s,0).find(id(s,0,0)).isEmpty()&&s.actor(0).getInventory().getItem(0).get(SpeederContent.BLUEPRINT.get()).equals(s.designs[0][0]),"Forget removes knowledge only; physical A remains")));
        archive.add(both(s,"captureArchives","capture","archive-finished",()->{}));
        archive.add(new Step("garageMouseControls",()->{
            s.unchanged=stableState(s);for(int role=0;role<2;role++){var at=camp(role).offset(2,0,0);s.action(role,"garage",at.getX()+" "+at.getY()+" "+at.getZ());}
        },()->true,()->require(stableState(s).equals(s.unchanged),"Preview and Plans mouse controls must not mutate the archive or physical plans")));
        s.plans.add(new CasePlan("archive",archive));
        var diagnostics=new ArrayList<Step>();
        diagnostics.add(new Step("captureUnchanged",()->s.unchanged=stableState(s),()->true,()->{}));
        diagnostics.add(both(s,"nonOpDiagnosticRefusal","command","lotf diagnostics",()->require(stableState(s).equals(s.unchanged),"Non-OP command must leave player state untouched")));
        diagnostics.add(new Step("consoleAndRateGate",()->{
            var dispatcher=s.server.getCommands().getDispatcher();var console=s.server.createCommandSourceStack();
            require(dispatcher.execute("lotf diagnostics",console)==1,"Console diagnostics must succeed");
            require(dispatcher.execute("lotf diagnostics",console)==0,"Immediate console repetition must be rate limited");
            require(metric(s,"server.players")==2&&metric(s,"force.debris_leases")==0,"Real idle diagnostic counts must match");
        },()->true,()->require(stableState(s).equals(s.unchanged),"Read-only console diagnostics must not mutate player data")));
        s.plans.add(new CasePlan("diagnostics",diagnostics));
        var shield=new ArrayList<Step>();
        shield.add(both(s,"emptyHands","slot","3",()->{}));
        for(var power:LEARNING_PATH.subList(0,4))shield.add(both(s,"learn-"+power,"command","lotf skill learn "+power,()->{for(var actor:s.actors)require(new ProgressService().hasLearnedPower(actor.getUUID(),"legacyoftheforce:"+power),"Prerequisite must really be learned: "+power);}));
        shield.add(both(s,"learnShieldThroughTree","learn_shield","",()->{
            int cost=LEARNING_PATH.stream().mapToInt(power->new ProgressService().power("legacyoftheforce:"+power).orElseThrow().points()).sum();
            for(int role=0;role<2;role++){
                int initial=((CompoundTag)s.initial.get(role)).getCompound("neoforge:attachments").getCompound("legacyoftheforce:player_progress").getInt("skillPoints");
                var actor=s.actor(role);require(new ProgressService().hasLearnedPower(actor.getUUID(),SHIELD)&&actor.getData(ProgressAttachments.PLAYER_PROGRESS).snapshot().skillPoints()==initial-cost,"Real tree learning must debit the exact catalog cost, including free perception");
            }
        }));
        shield.add(new Step("noCoverBefore",()->s.unchanged=stableState(s),()->true,()->{}));
        shield.add(action(s,"noCoverRefusal",0,"command","lotf force power debris_shield",()->require(stableState(s).equals(s.unchanged)&&metric(s,"force.debris_leases")==0,"No-cover refusal must not debit or start a shield")));
        var point=Vec3.atCenterOf(source());
        shield.add(action(s,"faceRealSource",0,"face",point.x+" "+point.y+" "+point.z,()->{}));
        shield.add(action(s,"grabRealBlock",0,"command","lotf force grab",()->require(projection(s)!=null&&metric(s,"force.moving_blocks")==1,"A real held block must back the shield")));
        shield.add(new Step("moveCoverAwayFromSolidSourceAnchor",()->{
            var aim=s.actor(0).getEyePosition().add(3,0,0);s.action(0,"face",aim.x+" "+aim.y+" "+aim.z);
        },()->projection(s).position().add(.5,.5,.5).distanceToSqr(s.actor(0).getEyePosition().add(s.actor(0).getLookAngle().scale(ForceConfig.HOLD_DISTANCE.get())))<.0001,
                ()->require(!new AABB(source()).intersects(new AABB(projection(s).position(),projection(s).position().add(1,1,1))),"The real source anchor must remain intact outside the arrow path")));
        shield.add(action(s,"armRealShield",0,"command","lotf force power debris_shield",()->require(metric(s,"force.debris_leases")==1,"One paid shield lease required")));
        shield.add(shot(s,"firstArrow","blocked",false));
        shield.add(shot(s,"victimBeforeCover","victim",false));
        shield.add(shot(s,"playerArrowPasses","player",false));
        shield.add(shot(s,"spectralArrow","blocked",true));
        shield.add(shot(s,"lastCharge","blocked",false));
        shield.add(action(s,"cancelHeldBlock",0,"command","lotf force cancel",()->require(metric(s,"force.moving_blocks")==0&&metric(s,"force.debris_leases")==0&&s.server.overworld().getBlockState(source()).is(Blocks.STONE),"Cancellation must restore the one real block and release all leases")));
        shield.add(both(s,"captureFinished","capture","shield-finished",()->{}));
        s.plans.add(new CasePlan("shield",shield));
    }
    private static Display.BlockDisplay projection(Session s){var found=s.server.overworld().getEntitiesOfClass(Display.BlockDisplay.class,new AABB(camp(0)).inflate(9),entity->entity.getPersistentData().getInt(BlockMoveCoordinator.DISPLAY_MARKER)==1);require(found.size()==1,"Exactly one genuine block projection required");return found.getFirst();}
    private static Step shot(Session s,String name,String expected,boolean spectral){return new Step(name,()->{
        var actor=s.actor(0);var world=actor.serverLevel();var display=projection(s);var center=display.position().add(.5,.5,.5);var towards=actor.getEyePosition().subtract(center).normalize();
        if(s.shooter==null){s.shooter=EntityType.SKELETON.create(world);s.shooter.setNoAi(true);s.shooter.setPos(Vec3.atCenterOf(camp(0).offset(5,0,5)));require(world.addFreshEntity(s.shooter),"Native fixture shooter must enter the world");}
        AbstractArrow arrow=spectral?EntityType.SPECTRAL_ARROW.create(world):EntityType.ARROW.create(world);require(arrow!=null,"Native arrow factory required");
        // From2.5blocks in front to0.5behind the cover in one tick: the nearer cow and cover must compete.
        arrow.setPos(center.subtract(towards.scale(2.5)));arrow.setDeltaMovement(towards.scale(3));arrow.setNoGravity(true);arrow.setBaseDamage(2);
        arrow.setOwner(expected.equals("player")?s.actor(1):s.shooter);arrow.pickup=expected.equals("player")?AbstractArrow.Pickup.ALLOWED:AbstractArrow.Pickup.DISALLOWED;
        LivingEntity victim=actor;
        if(expected.equals("victim")){var cow=EntityType.COW.create(world);cow.setNoAi(true);cow.setPos(center.subtract(towards.scale(1.3)).add(0,-.5,0));require(world.addFreshEntity(cow),"Native intermediary victim fixture required");victim=cow;}
        s.probe=new Probe(arrow,expected,victim);s.probe.proof.putString("case",name);s.probe.proof.putUUID("arrow",arrow.getUUID());s.probe.proof.putUUID("victim",victim.getUUID());s.probe.proof.putString("expected",expected);s.probe.proof.putBoolean("spectral",spectral);s.probe.proof.putLong("startTick",s.now());
        require(world.addFreshEntity(arrow),"Native moving arrow must enter the world");
    },()->s.probe!=null&&s.probe.done(),()->{
        var p=s.probe;require(p.error==null,"Probe event failure: "+p.error);require(p.sampled&&p.arrow.isRemoved(),"Probe must be sampled before native tick and finish without fixture removal");
        require(p.coverInAnySegment,"The native flight segment must really intersect the held shape");
        require(p.expected.equals("blocked")==p.blocked,"Only eligible arrows before a victim may be blocked");
        require(metric(s,"force.debris_leases")==((s.interceptions<3)?1:0),"Three and only three charges must end the lease before its expiry");
        p.proof.putBoolean("flightSegmentIntersectsCover",p.coverInAnySegment);p.proof.putBoolean("nativeRemoved",true);p.proof.putBoolean("blocked",p.blocked);p.proof.putBoolean("damaged",p.damaged);p.proof.putLong("finishTick",s.now());s.shots.add(p.proof);
        if(p.expected.equals("victim"))p.victim.discard();s.probe=null;
    });}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void beforeArrow(EntityTickEvent.Pre event){
        if(!(event.getEntity() instanceof AbstractArrow arrow)||!(arrow.level() instanceof net.minecraft.server.level.ServerLevel level))return;
        var s=SESSIONS.get(level.getServer());if(s==null||s.probe==null||s.probe.arrow!=arrow)return;var p=s.probe;try {p.sampled=true;
        p.before=s.actor(0).getData(ProgressAttachments.PLAYER_PROGRESS).snapshot().forceEnergy();
        var display=projection(s);var start=arrow.position();var end=start.add(arrow.getDeltaMovement());var shape=new AABB(display.position(),display.position().add(1,1,1));
        var hit=shape.contains(start)?Optional.of(start):shape.clip(start,end);
        p.coverInCurrentSegment=hit.isPresent();p.coverInAnySegment|=p.coverInCurrentSegment;
        if(hit.isPresent())p.cost=ForceConfig.DEBRIS_HIT_COST.get()*ForceRules.distanceCost(s.actor(0),hit.get())*new ProgressService().mastery(s.actor(0).getUUID(),SHIELD).energyMultiplier()*CrystalAffinityAccess.get(s.actor(0)).advancedCost();
        }catch(Exception failure){p.error=failure.toString();p.proof.putString("eventError",p.error);}
    }
    @SubscribeEvent public static void power(PowerUseCommitted event){
        var server=net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();var s=SESSIONS.get(server);
        if(s==null||s.probe==null||!SHIELD.equals(event.power)||!s.actor(0).getUUID().equals(event.actor))return;
        var p=s.probe;try {require(p.expected.equals("blocked")&&p.arrow.isRemoved()&&event.context.equals(s.shooter.getUUID()),"Interception must name the actual hostile shooter");
        double after=s.actor(0).getData(ProgressAttachments.PLAYER_PROGRESS).snapshot().forceEnergy();
        require(Double.isFinite(p.cost)&&Math.abs(p.before-after-p.cost)<1e-7,"Real interception must pay the expected cost once");
        require(!p.blocked,"One arrow must commit once");p.blocked=true;s.interceptions++;
        p.proof.putDouble("energyBefore",p.before);p.proof.putDouble("energyAfter",after);p.proof.putDouble("expectedCost",p.cost);
        }catch(Exception failure){p.error=failure.toString();p.proof.putString("eventError",p.error);}
    }
    @SubscribeEvent public static void damage(LivingDamageEvent.Post event){
        if(!(event.getEntity().level() instanceof net.minecraft.server.level.ServerLevel level))return;var s=SESSIONS.get(level.getServer());
        if(s==null||s.probe==null||event.getSource().getDirectEntity()!=s.probe.arrow)return;var p=s.probe;
        try {require(!p.expected.equals("blocked")&&event.getEntity()==p.victim&&event.getNewDamage()>0,"Only the intended unblocked native victim may be damaged");
        if(p.expected.equals("victim")){require(p.coverInCurrentSegment,"Victim and held cover must compete within the same native flight segment");p.proof.putBoolean("victimBeforeCoverInSameSegment",true);}
        require(Math.abs(s.actor(0).getData(ProgressAttachments.PLAYER_PROGRESS).snapshot().forceEnergy()-p.before)<1e-7,"A rejected interception must not charge energy");
        p.damaged=true;p.proof.putFloat("nativeDamage",event.getNewDamage());
        }catch(Exception failure){p.error=failure.toString();p.proof.putString("eventError",p.error);}
    }
    private static ListTag players(Session s)throws Exception{var list=new ListTag();for(var actor:s.actors)list.add(new VerifiedPlayerSaveBarrier().persist(actor));return list;}
    private static void completeCase(Session s,boolean success,String error)throws Exception{
        s.currentCase.putBoolean("passed",success);s.currentCase.putString("error",error);s.currentCase.put("after",players(s));s.cases.add(s.currentCase);s.currentCase=null;
        s.anyFailure|=!success;s.caseIndex++;s.stepIndex=0;s.stepEntered=false;write(s);
    }
    private static void write(Session s)throws Exception{
        var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putString("scope","two_native_sockets_declared_level35_blueprints_and_projectile_fixtures");proof.putLong("pid",ProcessHandle.current().pid());
        proof.putString("source",System.getProperty("lotf.validation.source",""));proof.put("initial",s.initial);proof.put("cases",s.cases);proof.put("shots",s.shots);proof.put("sockets",s.sockets);proof.putBoolean("passed",!s.anyFailure&&s.caseIndex==s.plans.size());
        if(s.currentCase!=null)proof.put("incompleteCase",s.currentCase.copy());
        if(s.probe!=null)proof.put("pendingShot",s.probe.proof.copy());
        AtomicNbtFile.write(s.root.resolve("validation/final-runtime-server.nbt"),proof,4*1024*1024);
    }
    private static void finish(Session s)throws Exception{
        if(s.shooter!=null)s.shooter.discard();new VerifiedChunkSaveBarrier().persist(s.server.overworld(),Set.of(source()));write(s);s.finished=true;
        LegacyOfTheForce.LOGGER.info(s.anyFailure?"FINAL_NATIVE_SERVER_FAILED":"FINAL_NATIVE_SERVER_PASS");
        for(int i=0;i<2;i++){if(!s.anyFailure)s.actor(i).sendSystemMessage(Component.literal("LOTF_FINAL_PASS"));s.action(i,"finish","");}
    }
}
