package com.legacyoftheforce.force;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.content.WorldTransactionAnchors;
import com.legacyoftheforce.core.api.*;
import com.legacyoftheforce.core.operation.*;
import com.mojang.authlib.GameProfile;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

/** Native engine cases with an embedded actor and explicit durable-state fixtures, not socket tests. */
@GameTestHolder("legacyoftheforce")
@PrefixGameTestTemplate(false)
public final class BlockGroupGameTests {
    @FunctionalInterface private interface Work {void run(Fixture fixture)throws Exception;}
    private static final class Progress implements PlayerProgressService {
        int level=100;double energy=10000;
        @Override public Optional<PlayerProgressSnapshot> get(UUID actor){return Optional.of(new PlayerProgressSnapshot(level,0,0,0,0,energy,10000,false));}
        @Override public boolean trySpendForceEnergy(UUID actor,double amount){if(!Double.isFinite(amount)||amount<=0||amount>energy)return false;energy-=amount;return true;}
        @Override public void setChanneling(UUID actor,boolean value){}
        @Override public RewardResult awardBoss(UUID actor,BossReward reward){return RewardResult.REJECTED;}
    }
    private static final class Fixture {
        final GameTestHelper helper;final ServerLevel level;final ServerPlayer actor;final Progress progress=new Progress();
        final Path directory;final UUID operation=UUID.randomUUID();final WorldTransactionAnchors anchors=new WorldTransactionAnchors();
        final LinkedHashMap<BlockPos,BlockState> originals=new LinkedHashMap<>();final Set<BlockPos> watched=new LinkedHashSet<>();
        final ListTag checks=new ListTag();final CompoundTag details=new CompoundTag();
        final VerifiedChunkSaveBarrier barrier=new VerifiedChunkSaveBarrier();final DurableOperationStore store;
        final ProtectedWorldService entityPermissions=new com.legacyoftheforce.core.security.VanillaProtectedWorldService();
        BlockGroupCoordinator group;BlockPos denied;ModificationKind deniedKind;boolean deny;
        Fixture(GameTestHelper helper)throws Exception{
            this.helper=helper;level=helper.getLevel();var profile=new GameProfile(UUID.randomUUID(),"GroupCase");actor=new ServerPlayer(level.getServer(),level,profile,ClientInformation.createDefault());actor.connection=new FakePlayer(level,profile).connection;
            directory=level.getServer().getWorldPath(LevelResource.ROOT).resolve("block-group-tests/"+operation);store=new DurableOperationStore(directory,128);group=coordinator();assertTrue(group.recoverAll(),"Fresh group journal ready");
        }
        BlockGroupCoordinator coordinator()throws Exception{return new BlockGroupCoordinator(level.getServer(),directory,progress,new ProtectedWorldService(){
            @Override public boolean mayModify(ServerPlayer a,ServerLevel l,BlockPos p,ModificationKind k){return !(deny&&p.equals(denied)&&k==deniedKind);}
            @Override public boolean mayMoveEntity(ServerPlayer a,Entity target,BlockPos p){return entityPermissions.mayMoveEntity(a,target,p);}
        },anchors,barrier);}
        BlockPos at(int x,int y,int z){return helper.absolutePos(new BlockPos(x,y,z));}
        void assertTrue(boolean value,String message){helper.assertTrue(value,message);}
        void watch(BlockPos p){watched.add(p.immutable());}
        void put(BlockPos p,BlockState state){level.getChunkAt(p);level.setBlockAndUpdate(p,state);watch(p);}
        void source(BlockPos p,BlockState state){put(p,state);originals.put(p.immutable(),state);}
        void pose(BlockPos pivot){var p=at(4,2,1);actor.setPos(p.getX()+.5,p.getY(),p.getZ()+.5);actor.lookAt(EntityAnchorArgument.Anchor.EYES,pivot.getCenter());}
        void shape(){source(at(4,4,5),Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,net.minecraft.core.Direction.Axis.X));source(at(5,4,5),Blocks.DIRT.defaultBlockState());source(at(5,4,6),Blocks.DIRT.defaultBlockState());pose(at(4,4,5));}
        void dirt(int count){
            for(int x=3;x<7;x++)for(int y=4;y<7;y++)for(int z=5;z<9;z++)put(at(x,y,z),Blocks.AIR.defaultBlockState());originals.clear();
            for(int i=0;i<count;i++)source(at(3+i%4,4+i/16,5+(i/4)%4),Blocks.DIRT.defaultBlockState());pose(at(3,4,5));
        }
        List<Display.BlockDisplay> displays(){return level.getEntitiesOfClass(Display.BlockDisplay.class,new AABB(at(4,4,5)).inflate(24),e->!e.isRemoved()&&e.getPersistentData().getInt(BlockMoveCoordinator.DISPLAY_MARKER)==1);}
        void original(){assertTrue(originals.entrySet().stream().allMatch(e->level.getBlockState(e.getKey()).equals(e.getValue())),"Original states conserved");}
        void grab(){assertTrue(group.grab(actor,0).accepted(),"Production group selection accepted");assertTrue(displays().size()==originals.size(),"One native display per member");}
        void cancel(){assertTrue(group.cancel(actor.getUUID()).accepted(),"Production cancellation accepted");original();assertTrue(displays().isEmpty(),"No projection after cancellation");}
        void moveTo(BlockPos destination){
            var target=destination.getCenter();actor.setPos(target.x,target.y-actor.getEyeHeight(),target.z-3);actor.setYRot(0);actor.setXRot(0);
            for(int i=0;i<100;i++){group.tick(actor);assertTrue(group.holding(actor.getUUID()),"Group remains held during movement");}
        }
        BlockGroupRecord record(int turns,BlockPos destination){
            var members=originals.entrySet().stream().map(e->new BlockGroupRecord.Member(e.getKey(),e.getValue(),ForceRules.mass(e.getValue()).orElseThrow().mass())).toList();
            return new BlockGroupRecord(operation,actor.getUUID(),level.dimension(),originals.keySet().iterator().next(),members,destination,turns);
        }
        void held(BlockGroupRecord raw)throws Exception{
            store.prepare(raw.id(),raw.payload());for(var p:raw.sources())assertTrue(anchors.place(level,p,raw.id()),"Source anchor installed");barrier.persist(level,raw.sources());store.transition(raw.id(),OperationPhase.PREPARED,OperationPhase.HELD,raw.payload());
        }
        void check(String label,boolean value){assertTrue(value,label);var row=new CompoundTag();row.putString("label",label);row.putBoolean("passed",value);checks.add(row);}
    }
    private static void run(GameTestHelper helper,String id,Work work){
        Fixture f=null;
        try{f=new Fixture(helper);work.run(f);f.assertTrue(!f.group.holding(f.actor.getUUID()),"Case closes its active group");write(f,id,true,"");helper.succeed();LegacyOfTheForce.LOGGER.info("GROUP_CASE_PASS name={}",id);}
        catch(Exception|AssertionError failure){if(f!=null)try{write(f,id,false,failure.toString());}catch(Exception extra){failure.addSuppressed(extra);}LegacyOfTheForce.LOGGER.error("GROUP_CASE_FAILED name="+id,failure);throw new RuntimeException(failure);}
        finally{if(f!=null&&f.group.holding(f.actor.getUUID()))f.group.cancel(f.actor.getUUID());}
    }
    private static void prepared(Fixture f,String id,Work work){
        try{work.run(f);f.assertTrue(!f.group.holding(f.actor.getUUID()),"Case closes its active group");write(f,id,true,"");f.helper.succeed();LegacyOfTheForce.LOGGER.info("GROUP_CASE_PASS name={}",id);}
        catch(Exception|AssertionError failure){throw failed(f,id,failure);}
        finally{if(f.group.holding(f.actor.getUUID()))f.group.cancel(f.actor.getUUID());}
    }
    private static RuntimeException failed(Fixture f,String id,Throwable failure){try{write(f,id,false,failure.toString());}catch(Exception extra){failure.addSuppressed(extra);}LegacyOfTheForce.LOGGER.error("GROUP_CASE_FAILED name="+id,failure);return new RuntimeException(failure);}
    private static ListTag states(ServerLevel level,Collection<BlockPos> positions){var rows=new ListTag();for(var p:positions){var row=new CompoundTag();row.putIntArray("pos",new int[]{p.getX(),p.getY(),p.getZ()});row.put("state",NbtUtils.writeBlockState(level.getBlockState(p)));rows.add(row);}return rows;}
    private static void write(Fixture f,String id,boolean passed,String error)throws Exception{
        f.barrier.persist(f.level,f.watched);var raw=new CompoundTag();raw.putInt("schemaVersion",1);raw.putString("case",id);raw.putBoolean("passed",passed);raw.putString("error",error);raw.putString("scope","native_embedded_actor_progress_stub_no_socket_no_process_kill");raw.putLong("pid",ProcessHandle.current().pid());raw.putString("source",System.getProperty("lotf.validation.source",""));raw.putUUID("actor",f.actor.getUUID());raw.putInt("level",f.progress.level);raw.putDouble("energy",f.progress.energy);raw.put("worldStates",states(f.level,f.watched));raw.put("checks",f.checks);raw.put("details",f.details);raw.putInt("displays",f.displays().size());
        var originals=new ListTag();for(var entry:f.originals.entrySet()){var row=new CompoundTag();var p=entry.getKey();row.putIntArray("pos",new int[]{p.getX(),p.getY(),p.getZ()});row.put("state",NbtUtils.writeBlockState(entry.getValue()));originals.add(row);}raw.put("originals",originals);raw.putString("journalDirectory","block-group-tests/"+f.operation);
        var journals=new ListTag();for(var entry:f.store.list()){var row=new CompoundTag();row.putUUID("id",entry.id());row.putString("phase",entry.phase());row.put("payload",entry.payload());var file=f.directory.resolve(entry.id()+".nbt");row.putString("sha256",digest(Files.readAllBytes(file)));journals.add(row);}raw.put("journals",journals);
        var file=f.level.getServer().getWorldPath(LevelResource.ROOT).resolve("validation/groups/"+id+".nbt");if(Files.exists(file))throw new IllegalStateException("Preserve prior group evidence: "+id);AtomicNbtFile.write(file,raw,4*1024*1024);
    }
    private static String digest(byte[] raw)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw));}

    @GameTest(template="empty_large",timeoutTicks=300) public static void groupTierBudgets(GameTestHelper h){run(h,"grouptierbudgets",f->{
        var results=new ListTag();for(int[] tier:new int[][]{{15,1},{35,3},{60,8},{85,16},{100,32}}){
            f.dirt(tier[1]);f.progress.level=tier[0];f.progress.energy=10000;f.grab();f.cancel();
            f.dirt(tier[1]+1);double before=f.progress.energy;var result=f.group.grab(f.actor,0);f.check("Over-capacity group rejected at level"+tier[0],!result.accepted()&&result.reason().equals("group_budget")&&f.progress.energy==before&&f.displays().isEmpty());f.original();
            var row=new CompoundTag();row.putInt("level",tier[0]);row.putInt("acceptedCount",tier[1]);row.putInt("rejectedCount",tier[1]+1);row.putDouble("energyBeforeRefusal",before);row.putDouble("energyAfterRefusal",f.progress.energy);results.add(row);
        }f.details.put("tiers",results);f.check("No pending selection journals",f.store.list().isEmpty());
    });}
    @GameTest(template="empty_large",timeoutTicks=300) public static void groupRotationDeposit(GameTestHelper h){run(h,"grouprotationdeposit",f->{
        f.shape();f.grab();f.check("Quarter turn accepted",f.group.rotate(f.actor).accepted());
        var log=f.displays().stream().filter(d->{var raw=d.saveWithoutId(new CompoundTag());return raw.getCompound("block_state").getString("Name").equals("minecraft:oak_log");}).findFirst().orElseThrow();
        f.check("Native log visual axis rotated toZ",log.saveWithoutId(new CompoundTag()).getCompound("block_state").getCompound("Properties").getString("axis").equals("z"));
        var destination=f.at(4,4,9);f.moveTo(destination);var expected=f.record(1,destination);f.watch(destination);for(var m:expected.members())f.watch(destination.offset(expected.offset(m)));
        f.check("Rotated deposit accepted",f.group.drop(f.actor).accepted());for(var m:expected.members())f.check("Rotated member deposited at"+m.source(),f.level.getBlockState(m.source()).isAir()&&f.level.getBlockState(destination.offset(expected.offset(m))).equals(expected.state(m)));
        f.check("Deposit journal and displays closed",f.store.list().isEmpty()&&f.displays().isEmpty());f.details.put("decision",expected.payload());
    });}
    @GameTest(template="empty_large",timeoutTicks=300) public static void groupProtectedSweep(GameTestHelper h){run(h,"groupprotectedsweep",f->{
        f.shape();f.grab();f.denied=f.at(3,4,6);f.deniedKind=ModificationKind.MOVE_THROUGH;f.deny=true;double before=f.progress.energy;
        f.check("Denied interior rotation cell blocks whole turn",!f.group.rotate(f.actor).accepted()&&f.group.holding(f.actor.getUUID())&&f.progress.energy==before);
        f.check("Original log orientation remains",f.displays().stream().anyMatch(d->d.saveWithoutId(new CompoundTag()).getCompound("block_state").getCompound("Properties").getString("axis").equals("x")));f.deny=false;f.cancel();
    });}
    @GameTest(template="empty_large",timeoutTicks=300) public static void groupOccupiedDeposit(GameTestHelper h){run(h,"groupoccupieddeposit",f->{
        f.shape();f.grab();var destination=f.at(4,4,9);f.moveTo(destination);f.put(destination,Blocks.STONE.defaultBlockState());double before=f.progress.energy;
        f.check("Occupied destination keeps lease and charge",!f.group.drop(f.actor).accepted()&&f.group.holding(f.actor.getUUID())&&f.progress.energy==before&&f.level.getBlockState(destination).is(Blocks.STONE));f.cancel();
    });}
    @GameTest(template="empty_large",timeoutTicks=300) public static void groupEnergyRefusal(GameTestHelper h){run(h,"groupenergyrefusal",f->{
        f.shape();f.progress.energy=1;var result=f.group.grab(f.actor,0);f.check("Insufficient reserve rejected before mutation",!result.accepted()&&result.reason().equals("not_enough_force")&&f.progress.energy==1&&f.displays().isEmpty()&&f.store.list().isEmpty());f.original();
    });}
    @GameTest(template="empty_large",timeoutTicks=300) public static void groupPermissionRevocation(GameTestHelper h){run(h,"grouppermissionrevocation",f->{
        f.shape();f.grab();f.denied=f.at(5,4,6);f.deniedKind=ModificationKind.GRAB;f.deny=true;f.group.tick(f.actor);
        f.check("Revoked source permission restores complete group",!f.group.holding(f.actor.getUUID())&&f.displays().isEmpty()&&f.store.list().isEmpty());f.original();
    });}
    @GameTest(template="empty_large",timeoutTicks=300) public static void groupThrow(GameTestHelper h){
        final Fixture f;try{f=new Fixture(h);}catch(Exception failure){LegacyOfTheForce.LOGGER.error("GROUP_CASE_FAILED name=groupthrow",failure);throw new RuntimeException(failure);}
        try{
        // The native test placement may start at minBuildHeight; clear the entire flight lane,
        // including the target beyond the empty_large structure, rather than bury it in flat terrain.
        for(int x=0;x<11;x++)for(int z=0;z<25;z++){f.put(f.at(x,0,z),Blocks.BEDROCK.defaultBlockState());for(int y=1;y<9;y++)f.put(f.at(x,y,z),Blocks.AIR.defaultBlockState());}f.shape();
        var target=new net.minecraft.world.entity.animal.IronGolem(EntityType.IRON_GOLEM,f.level);var p=f.at(4,1,10);target.setPos(p.getX()+.5,p.getY(),p.getZ()+.5);target.setNoAi(true);f.assertTrue(f.level.addFreshEntity(target),"Native impact target enters the world");float health=target.getHealth();
        f.details.putBoolean("targetIndexedInitially",f.level.getEntitiesOfClass(Mob.class,target.getBoundingBox().inflate(.01)).contains(target));
        h.runAfterDelay(1,()->awaitTarget(f,target,100));
        }catch(Exception|AssertionError failure){throw failed(f,"groupthrow",failure);}
    }
    private static void awaitTarget(Fixture f,net.minecraft.world.entity.animal.IronGolem target,int remaining){
        if(!f.level.getEntitiesOfClass(Mob.class,target.getBoundingBox().inflate(.01)).contains(target)){
            if(remaining<=0){prepared(f,"groupthrow",ff->ff.assertTrue(false,"Native impact target must be indexed before flight"));return;}
            f.helper.runAfterDelay(1,()->awaitTarget(f,target,remaining-1));return;
        }
        f.details.putInt("targetReadyWaitTicks",101-remaining);f.details.putInt("targetAgeAtFlight",target.tickCount);
        prepared(f,"groupthrow",ff->throwReady(ff,target));
    }
    private static void throwReady(Fixture f,net.minecraft.world.entity.animal.IronGolem target)throws Exception{
        float health=target.getHealth();f.details.put("targetBefore",target.saveWithoutId(new CompoundTag()));f.details.putInt("fixtureFloorY",f.at(0,0,0).getY());
        f.check("Native entity permission granted before impact",f.entityPermissions.mayMoveEntity(f.actor,target,target.blockPosition()));
        var damageEvents=new ListTag();f.details.put("damageEvents",damageEvents);
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post> listener=event->{
            if(event.getEntity()==target){var row=new CompoundTag();row.putFloat("damage",event.getNewDamage());row.putString("type",event.getSource().getMsgId());if(event.getSource().getEntity()!=null)row.putUUID("actor",event.getSource().getEntity().getUUID());damageEvents.add(row);}
        };
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(listener);
        try {
        f.grab();f.actor.setYRot(0);f.actor.setXRot(0);double before=f.progress.energy;f.check("Native throw pays energy",f.group.throwGroup(f.actor).accepted()&&f.progress.energy<before);
        var flight=new ListTag();f.details.put("flight",flight);
        for(int tick=0;tick<ForceConfig.GROUP_FLIGHT_TICKS.get()+2&&f.group.holding(f.actor.getUUID());tick++){
            var row=new CompoundTag();row.putInt("tick",tick);row.putBoolean("lineOfSight",f.actor.hasLineOfSight(target));row.putBoolean("targetIndexed",f.level.getEntitiesOfClass(Mob.class,target.getBoundingBox().inflate(.01)).contains(target));var views=new ListTag();for(var display:f.displays())views.add(display.saveWithoutId(new CompoundTag()));row.put("displays",views);f.group.tick(f.actor);row.putFloat("targetHealth",target.getHealth());flight.add(row);
        }
        float damage=health-target.getHealth();f.details.putFloat("impactDamage",damage);f.details.putFloat("targetHealthBefore",health);f.details.putFloat("targetHealthAfter",target.getHealth());f.details.putUUID("target",target.getUUID());
        if(target.getLastHurtByMob()!=null)f.details.putUUID("lastHurtBy",target.getLastHurtByMob().getUUID());
        f.check("Physical impact bounded and attributed",damage>0&&damage<=ForceConfig.GROUP_DAMAGE_CAP.get()+.001&&damageEvents.size()==1&&damageEvents.getCompound(0).getUUID("actor").equals(f.actor.getUUID()));
        f.check("Flight terminates without an orphan",!f.group.holding(f.actor.getUUID())&&f.displays().isEmpty()&&f.store.list().isEmpty());
        int logs=0,dirt=0;for(int x=2;x<8;x++)for(int y=1;y<7;y++)for(int z=3;z<25;z++){var at=f.at(x,y,z);var state=f.level.getBlockState(at);if(state.is(Blocks.OAK_LOG)){logs++;f.watch(at);}else if(state.is(Blocks.DIRT)){dirt++;f.watch(at);}}
        f.check("Flight conserves exactly one log and two dirt blocks",logs==1&&dirt==2);
        } finally {net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(listener);}
    }

    @GameTest(template="empty_large",timeoutTicks=300) public static void groupPreparedRecovery(GameTestHelper h){run(h,"grouppreparedrecovery",f->{
        f.shape();var record=f.record(0,null);f.store.prepare(record.id(),record.payload());f.check("PREPARED recovers idempotently",f.coordinator().recoverAll()&&f.coordinator().recoverAll()&&f.store.list().isEmpty());f.original();
    });}
    @GameTest(template="empty_large",timeoutTicks=300) public static void groupHeldRecovery(GameTestHelper h){run(h,"groupheldrecovery",f->{
        f.shape();var record=f.record(0,null);f.held(record);f.check("HELD restores without a live session",f.coordinator().recoverAll()&&f.coordinator().recoverAll()&&f.store.list().isEmpty());f.original();
    });}
    private static BlockGroupRecord staged(Fixture f)throws Exception{
        f.shape();var original=f.record(0,null);f.held(original);var record=f.record(1,f.at(8,4,8));for(var member:record.members())f.watch(record.destination().offset(record.offset(member)));f.barrier.persist(f.level,record.positions());f.store.transition(record.id(),OperationPhase.HELD,OperationPhase.DESTINATION_STAGED,record.payload());return record;
    }
    @GameTest(template="empty_large",timeoutTicks=300) public static void groupStagedRecovery(GameTestHelper h){run(h,"groupstagedrecovery",f->{
        var record=staged(f);var first=record.members().getFirst();f.assertTrue(f.anchors.place(f.level,record.destination().offset(record.offset(first)),record.id()),"Partial destination anchor installed");f.barrier.persist(f.level,record.positions());
        f.check("Partial staged destination compensates",f.coordinator().recoverAll()&&f.store.list().isEmpty());f.original();for(var member:record.members())f.check("Uncommitted endpoint cleared",f.level.getBlockState(record.destination().offset(record.offset(member))).isAir());f.details.put("decision",record.payload());
    });}
    private static BlockGroupRecord committed(Fixture f)throws Exception{
        var record=staged(f);for(var member:record.members())f.assertTrue(f.anchors.place(f.level,record.destination().offset(record.offset(member)),record.id()),"Durable destination anchor installed");f.barrier.persist(f.level,record.positions());f.store.transition(record.id(),OperationPhase.DESTINATION_STAGED,OperationPhase.COMMITTED,record.payload());return record;
    }
    @GameTest(template="empty_large",timeoutTicks=300) public static void groupCommittedRecovery(GameTestHelper h){run(h,"groupcommittedrecovery",f->{
        var record=committed(f);var first=record.members().getFirst();f.put(first.source(),Blocks.AIR.defaultBlockState());f.put(record.destination().offset(record.offset(first)),record.state(first));f.barrier.persist(f.level,record.positions());
        f.check("Partial committed decision completes once",f.coordinator().recoverAll()&&f.coordinator().recoverAll()&&f.store.list().isEmpty());for(var member:record.members())f.check("Committed endpoint orientation conserved",f.level.getBlockState(member.source()).isAir()&&f.level.getBlockState(record.destination().offset(record.offset(member))).equals(record.state(member)));f.details.put("decision",record.payload());
    });}
    @GameTest(template="empty_large",timeoutTicks=300) public static void groupLateEdit(GameTestHelper h){run(h,"grouplateedit",f->{
        var record=committed(f);for(var member:record.members()){f.put(member.source(),Blocks.AIR.defaultBlockState());f.put(record.destination().offset(record.offset(member)),record.state(member));}
        var edited=record.destination().offset(record.offset(record.members().getLast()));f.put(edited,Blocks.GOLD_BLOCK.defaultBlockState());f.barrier.persist(f.level,record.positions());
        f.check("Durable commit never resurrects over a later edit",f.coordinator().recoverAll()&&f.level.getBlockState(edited).is(Blocks.GOLD_BLOCK)&&record.sources().stream().allMatch(p->f.level.getBlockState(p).isAir())&&f.store.list().isEmpty());f.details.putIntArray("edited",new int[]{edited.getX(),edited.getY(),edited.getZ()});
    });}
    @GameTest(template="empty_large",timeoutTicks=300) public static void groupOpaqueRecovery(GameTestHelper h){run(h,"groupopaquerecovery",f->{
        f.shape();var payload=f.record(0,null).payload();payload.putInt("schemaVersion",99);payload.putString("futureCanary","preserve");f.store.prepare(f.operation,payload);var path=f.directory.resolve(f.operation+".nbt");byte[] before=Files.readAllBytes(path);f.details.putString("journalBeforeSha256",digest(before));
        var recovery=f.coordinator();f.check("Unknown schema preserved and selections blocked",!recovery.recoverAll()&&recovery.grab(f.actor,0).reason().equals("recovery_pending")&&Arrays.equals(before,Files.readAllBytes(path))&&f.progress.energy==10000);f.original();
    });}
    @GameTest(template="empty_large",timeoutTicks=300) public static void groupForeignSource(GameTestHelper h){run(h,"groupforeignsource",f->{
        f.shape();var record=f.record(0,null);f.held(record);var changed=record.members().getLast().source();f.put(changed,Blocks.BEDROCK.defaultBlockState());f.barrier.persist(f.level,record.positions());var path=f.directory.resolve(f.operation+".nbt");byte[] before=Files.readAllBytes(path);f.details.putString("journalBeforeSha256",digest(before));
        f.check("Foreign edit retains the whole decision before compensation",!f.coordinator().recoverAll()&&Arrays.equals(before,Files.readAllBytes(path))&&f.level.getBlockState(changed).is(Blocks.BEDROCK));
        f.check("Earlier member not partially restored",f.anchors.matches(f.level,record.members().getFirst().source(),record.id()));
    });}
    private BlockGroupGameTests(){}
}
