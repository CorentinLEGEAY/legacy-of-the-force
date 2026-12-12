package com.legacyoftheforce.speeder;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.api.*;
import com.legacyoftheforce.core.operation.*;
import com.legacyoftheforce.rpg.*;
import com.mojang.brigadier.arguments.*;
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
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.*;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** One declared vehicle fixture, real client commands, paid maintenance and a separate recovery JVM. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class FinalVehicleValidation {
    private static final Map<MinecraftServer,Session> SESSIONS=new IdentityHashMap<>();
    private static final BlockPos GARAGE=new BlockPos(198,65,201);
    private static final String POWER="legacyoftheforce:vehicle_control";
    @FunctionalInterface private interface Work {void run()throws Exception;}
    private record Step(String name,Work enter,BooleanSupplier ready,Work verify){}
    private static final class Session {
        final MinecraftServer server;final Path root;final boolean recovery;final long started;
        final List<ServerPlayer> actors=new ArrayList<>();final List<Step> steps=new ArrayList<>();
        final Map<Long,UUID> pending=new LinkedHashMap<>();final CompoundTag proof=new CompoundTag();
        final ListTag observations=new ListTag(),states=new ListTag(),lift=new ListTag(),fleetMotion=new ListTag();
        SpeederEntity vehicle;CompoundTag old,operation;String expectedCommand,maintenance;
        int commandRole,index;long sequence,entered;boolean begun,finished,denied,seeded,expectAccepted;
        Session(MinecraftServer server,Path root,boolean recovery){this.server=server;this.root=root;this.recovery=recovery;started=now();}
        long now(){return server.overworld().getGameTime();}
        ServerPlayer owner(){return actors.getFirst();}
        void action(int role,String kind,String value){long id=++sequence;pending.put(id,actors.get(role).getUUID());actors.get(role).sendSystemMessage(Component.literal("LOTF_FINAL_ACTION "+id+" "+kind+" "+value));}
        void both(String kind,String value){for(int role=0;role<2;role++)action(role,kind,value);}
    }
    private static boolean enabled(){return Boolean.getBoolean("lotf.validation.finalVehicle");}
    private static void require(boolean value,String reason){if(!value)throw new IllegalStateException(reason);}
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){
        if(!enabled())return;
        event.getDispatcher().register(Commands.literal("lotf_final_ack").then(Commands.argument("sequence",LongArgumentType.longArg(1,10000)).executes(ctx->{
            var actor=ctx.getSource().getPlayerOrException();var s=SESSIONS.get(actor.server);long id=LongArgumentType.getLong(ctx,"sequence");
            if(s==null||!actor.getUUID().equals(s.pending.get(id)))return 0;s.pending.remove(id);return 1;
        })));
        event.getDispatcher().register(Commands.literal("lotf_vehicle_maintain").then(Commands.argument("action",StringArgumentType.word()).executes(ctx->{
            var actor=ctx.getSource().getPlayerOrException();var s=SESSIONS.get(actor.server);String action=StringArgumentType.getString(ctx,"action");
            if(s==null||s.finished||s.recovery||actor!=s.owner()||!action.equals(s.maintenance)||actor.containerMenu!=actor.inventoryMenu)return 0;
            try{
                var before=NativeOwnedItems.capture(actor);var state=s.vehicle.savedState().tag();
                SpeederRechargeService.Result result;
                if(action.startsWith("paint")){
                    int zone=Integer.parseInt(action.substring(5));require(zone>=0&&zone<=4,"Bounded paint zone");
                    result=SpeederAssemblyLifecycle.paint(actor,GARAGE,s.vehicle.getUUID(),zone,zone==4?3:0,dye(zone));
                    require(result==SpeederRechargeService.Result.PAINTED,"Paid paint required: "+result);
                }else if(action.equals("repair")){
                    result=SpeederAssemblyLifecycle.repair(actor,GARAGE,s.vehicle.getUUID());require(result==SpeederRechargeService.Result.REPAIRED,"Paid repair required: "+result);
                }else if(action.equals("recharge")){
                    result=SpeederAssemblyLifecycle.recharge(actor,GARAGE,s.vehicle.getUUID());require(result==SpeederRechargeService.Result.CHARGED,"Paid recharge required: "+result);
                }else throw new IllegalStateException("Unknown bounded maintenance");
                var row=new CompoundTag();row.putString("kind",action);row.put("beforeItems",before);row.put("afterItems",NativeOwnedItems.capture(actor));
                row.put("beforeVehicle",state);row.put("afterVehicle",s.vehicle.savedState().tag());s.observations.add(row);s.maintenance=null;return 1;
            }catch(Exception failure){fail(s,failure);return 0;}
        })));
    }
    private static DyeColor dye(int zone){return new DyeColor[]{DyeColor.BLUE,DyeColor.ORANGE,DyeColor.CYAN,DyeColor.LIME,DyeColor.RED}[zone];}
    @SubscribeEvent public static void start(ServerStartedEvent event)throws Exception{
        if(!enabled())return;var server=event.getServer();var root=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        require(server.isDedicatedServer()&&server.getPort()==25589&&root.getParent().getFileName().toString().startsWith("run-final-")
                &&!Boolean.getBoolean("lotf.validation.finalCampaign"),"Exclusive isolated vehicle scope required");
        boolean recovery=!System.getProperty("lotf.validation.vehicleRecoveryFrom","").isEmpty();var s=new Session(server,root,recovery);
        if(recovery){s.old=AtomicNbtFile.read(root.resolve("validation/final-vehicle-server.nbt"),4*1024*1024);require(s.old.getBoolean("passed"),"Completed original scope required");}
        require(!Files.exists(root.resolve("validation/"+(recovery?"final-vehicle-recovery.nbt":"final-vehicle-server.nbt"))),"Preserve previous proof");
        s.proof.putInt("schemaVersion",1);s.proof.putBoolean("recovery",recovery);s.proof.putLong("pid",ProcessHandle.current().pid());s.proof.putString("source",System.getProperty("lotf.validation.source",""));
        s.proof.putString("scope","two_native_sockets_declared_vehicle_and_motion_fixtures_real_force_commands_paid_maintenance_renderer_cache");
        server.overworld().getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
        server.overworld().setDayTime(6000);
        SESSIONS.put(server,s);
        WorldProtectionHooks.register(new ProtectionPolicy(){
            public boolean allows(ServerPlayer a,net.minecraft.server.level.ServerLevel l,BlockPos p,ModificationKind k){return true;}
            public boolean allowsEntity(ServerPlayer a,net.minecraft.world.entity.Entity target,BlockPos p){return !s.denied||s.finished||target!=s.vehicle;}
        });
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){var s=SESSIONS.remove(event.getServer());if(s!=null){s.finished=true;s.denied=false;}}
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        var s=SESSIONS.get(event.getServer());if(s==null||s.finished)return;
        try{
            require(s.now()-s.started<12000,"Finite vehicle campaign deadline exceeded");
            if(s.actors.isEmpty()){
                if(!PlayerInventoryHooks.ready(s.server.getPlayerList().getPlayerByName("FinalOne"))||!PlayerInventoryHooks.ready(s.server.getPlayerList().getPlayerByName("FinalTwo")))return;
                if(s.recovery&&s.server.overworld().getEntity(s.old.getUUID("vehicle"))==null)return;
                bind(s);if(s.recovery)recover(s);else initialize(s);return;
            }
            require(s.actors.stream().allMatch(PlayerInventoryHooks::ready),"Original sockets must stay ready");
            if(s.vehicle.forceControlled()){
                var row=new CompoundTag();row.putLong("tick",s.now());row.putDouble("y",s.vehicle.getY());s.lift.add(row);
            }
            if(s.index==s.steps.size()){finish(s);return;}
            var step=s.steps.get(s.index);
            if(s.begun&&step.name().equals("native-two-rider-drive")){
                require(s.vehicle.getPassengers().size()==2&&s.vehicle.isPilotPassenger(s.owner()),"Both native riders must remain aboard each driving tick");
                var row=new CompoundTag();row.putLong("tick",s.now());row.putDouble("x",s.vehicle.getX());row.putDouble("y",s.vehicle.getY());row.putDouble("z",s.vehicle.getZ());row.putFloat("yaw",s.vehicle.getYRot());
                var riders=new ListTag();for(var actor:s.actors){var rider=new CompoundTag();rider.putUUID("owner",actor.getUUID());rider.putDouble("x",actor.getX());rider.putDouble("y",actor.getY());rider.putDouble("z",actor.getZ());riders.add(rider);}row.put("riders",riders);s.fleetMotion.add(row);
            }
            if(!s.begun){s.begun=true;s.entered=s.now();LegacyOfTheForce.LOGGER.info("FINAL_VEHICLE_STEP {}",step.name());step.enter().run();return;}
            require(s.now()-s.entered<1600,"Vehicle step timeout: "+step.name());
            if(!s.pending.isEmpty()||!step.ready().getAsBoolean())return;step.verify().run();s.index++;s.begun=false;
        }catch(Exception failure){fail(s,failure);}
    }
    private static void bind(Session s){
        require(s.server.getPlayerCount()==2,"Exactly two native clients required");var sockets=new ListTag();
        for(var name:List.of("FinalOne","FinalTwo")){
            var actor=s.server.getPlayerList().getPlayerByName(name);var connection=actor.connection.getConnection();
            require(!connection.isMemoryConnection()&&connection.getRemoteAddress() instanceof InetSocketAddress a&&a.getAddress().isLoopbackAddress()
                    &&!s.server.getPlayerList().isOp(actor.getGameProfile())&&actor.gameMode.getGameModeForPlayer()==GameType.SURVIVAL,"Native non-OP survival socket required");
            s.actors.add(actor);var row=new CompoundTag();row.putUUID("owner",actor.getUUID());row.putString("remote",connection.getRemoteAddress().toString());row.putBoolean("operator",false);row.putBoolean("memory",false);sockets.add(row);
        }
        require(!sockets.getCompound(0).getString("remote").equals(sockets.getCompound(1).getString("remote")),"Distinct sockets required");s.proof.put("sockets",sockets);
    }
    private static void initialize(Session s)throws Exception{
        var world=s.server.overworld();world.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,s.server);
        String variant=System.getProperty("lotf.validation.vehicleDesign","base");require(Set.of("base","duo","cargo").contains(variant),"Bounded native vehicle design required");
        boolean fleet=!variant.equals("base");s.proof.putString("vehicleDesign",variant);
        for(int x=fleet?176:192;x<=(fleet?240:211);x++)for(int z=fleet?176:194;z<=(fleet?240:214);z++){
            var at=new BlockPos(x,64,z);world.getChunkAt(at);world.setBlockAndUpdate(at,Blocks.BEDROCK.defaultBlockState());
            for(int y=1;y<=8;y++)world.setBlockAndUpdate(at.above(y),Blocks.AIR.defaultBlockState());
        }
        world.setBlockAndUpdate(GARAGE,SpeederContent.GARAGE.get().defaultBlockState());
        for(int role=0;role<2;role++){
            var actor=s.actors.get(role);require(actor.getInventory().isEmpty(),"Fresh fixture inventory required");
            actor.teleportTo(world,200.5+3*role,65,201.5,Set.of(),0,0);
            var progress=actor.getData(ProgressAttachments.PLAYER_PROGRESS);var tag=progress.serializeNBT(actor.registryAccess());
            tag.putInt("level",70);tag.putInt("skillPoints",69);tag.putDouble("maxForceEnergy",100);tag.putDouble("forceEnergy",100);progress.deserializeNBT(actor.registryAccess(),tag);ProgressEvents.sync(actor);
        }
        for(int zone=0;zone<5;zone++)s.owner().getInventory().setItem(zone,new ItemStack(DyeItem.byColor(dye(zone)),SpeederConfig.PAINT_DYE_COST.get()+1));
        s.owner().getInventory().setItem(5,new ItemStack(SpeederContent.REPAIR_KIT.get(),2));s.owner().getInventory().setItem(6,new ItemStack(SpeederContent.ENERGY_CELL.get(),2));
        s.actors.get(1).getInventory().setItem(0,new ItemStack(Items.QUARTZ,32));
        var design=SpeederBlueprint.blank(UUID.randomUUID(),s.owner().getUUID()).withModules(SpeederContent.starterModules());
        if(fleet)design=variant.equals("duo")?SpeederDesigns.duo(design):SpeederDesigns.cargo(design);
        var state=VehicleState.create(UUID.randomUUID(),s.owner().getUUID(),design,new VehicleState.Pose(world.dimension().location(),200.5,65,204.5),375);
        s.vehicle=new SpeederEntity(SpeederContent.VEHICLE.get(),world);s.vehicle.initialize(state);require(world.addFreshEntity(s.vehicle),"Native fixture vehicle publication required");
        s.proof.putUUID("vehicle",s.vehicle.getUUID());s.proof.put("initialVehicle",state.tag());var initial=new ListTag();
        for(var actor:s.actors){actor.getInventory().setChanged();initial.add(new VerifiedPlayerSaveBarrier().persist(actor));actor.inventoryMenu.broadcastChanges();}s.proof.put("initialPlayers",initial);
        if(fleet){fleetDriving(s);return;}
        snapshot(s,"warm");force(s,"foreign",1,"brake",false);force(s,"claim",0,"stabilize",false);force(s,"stabilize",0,"stabilize",true);
        force(s,"cooldown",0,"stabilize",false);waitStep(s,"cooldown-before-brake",100);force(s,"brake",0,"brake",true);
        waitStep(s,"cooldown-before-lift",100);force(s,"lift",0,"lift_vehicle",true);
        s.steps.add(new Step("observe-finite-lift",()->s.both("vehicle_watch",s.vehicle.getUUID().toString()),()->!s.vehicle.forceControlled()&&s.now()-s.entered>=80,()->{
            require(s.lift.size()>=10,"Actual native lift samples required");double start=s.operation.getCompound("beforeVehicle").getDouble("y");
            require(s.lift.stream().map(t->(CompoundTag)t).mapToDouble(t->t.getDouble("y")).max().orElseThrow()-start>=1,"Real bounded lift must rise at least one block");
        }));
        waitStep(s,"park-before-maintenance",60);snapshot(s,"before-paint");
        for(int zone=0;zone<5;zone++){maintenance(s,"paint"+zone);snapshot(s,"paint"+zone);}
        s.steps.add(new Step("damage-real-native-attack",()->{frameActors(s);s.action(0,"vehicle_attack",s.vehicle.getUUID().toString());},()->s.vehicle.damagedModules()>0,()->{}));
        snapshot(s,"damaged");maintenance(s,"repair");snapshot(s,"repaired");
        s.steps.add(new Step("declare-empty-battery-fixture",()->{
            require(!s.vehicle.forceControlled()&&s.vehicle.getPassengers().isEmpty(),"Parked battery fixture only");
            var current=s.vehicle.savedState().snapshot().orElseThrow();s.vehicle.applyRechargeState(s.vehicle.savedState().withMotion(current.pose(),new SpeederMotion.State(0,0,current.motion().yaw(),0)));s.vehicle.setDeltaMovement(Vec3.ZERO);
            s.proof.putBoolean("batteryDrainedAsFixture",true);
        },()->true,()->{}));
        snapshot(s,"empty");maintenance(s,"recharge");snapshot(s,"recharged");
        s.steps.add(new Step("native-resource-reload",()->s.both("vehicle_reload",s.vehicle.getUUID().toString()),()->true,()->{}));
        snapshot(s,"reloaded");
        for(var profile:List.of("vanilla","cinematic"))s.steps.add(new Step("profile-"+profile,()->s.both("vehicle_profile",profile+" "+s.vehicle.getUUID()),()->true,()->{}));
    }
    private static void fleetDriving(Session s){
        s.proof.putString("scope","native_two_socket_fleet_drive_free_vehicle_fixture");s.proof.putBoolean("paidCraftingCertified",false);
        require(s.vehicle.seatCapacity()==2,"Production fleet design must contain two working seats");
        snapshot(s,"warm");
        s.steps.add(new Step("unauthorized-native-boarding",()->{frameActors(s);s.action(1,"vehicle_board",s.vehicle.getUUID()+" deny");},()->true,()->{require(s.vehicle.getPassengers().isEmpty(),"Uninvited native passenger must be refused");s.proof.putBoolean("uninvitedBoardingRefused",true);}));
        s.steps.add(new Step("native-owner-invitation",()->{frameActors(s);s.action(0,"vehicle_guest",s.vehicle.getUUID()+" "+s.actors.get(1).getUUID());},()->s.vehicle.savedState().guests().contains(s.actors.get(1).getUUID()),()->s.proof.putBoolean("nativeInvitationSaved",true)));
        for(int role=0;role<2;role++){
            int rider=role;
            s.steps.add(new Step("native-board-"+role,()->{frameActors(s);s.action(rider,"vehicle_board",s.vehicle.getUUID()+" allow");},()->s.actors.get(rider).getVehicle()==s.vehicle,()->{}));
        }
        s.steps.add(new Step("native-two-rider-drive",()->{
            require(s.vehicle.getPassengers().size()==2&&s.vehicle.isPilotPassenger(s.owner()),"Two native riders and original pilot required");
            s.proof.put("beforeDrive",s.vehicle.savedState().tag());s.both("vehicle_drive",s.vehicle.getUUID().toString());
        },()->true,()->{
            var before=new VehicleState(s.proof.getCompound("beforeDrive")).snapshot().orElseThrow();var after=s.vehicle.savedState().snapshot().orElseThrow();
            require(s.vehicle.getPassengers().size()==2,"Both riders must remain aboard throughout the drive");
            require(Math.hypot(after.pose().x()-before.pose().x(),after.pose().z()-before.pose().z())>1,"Actual native input must move the vehicle over one block");
            require(Math.abs(net.minecraft.util.Mth.wrapDegrees(after.motion().yaw()-before.motion().yaw()))>5,"Actual pilot steering must change native yaw");
            require(after.motion().energy()<before.motion().energy(),"Real driving must consume native battery energy");s.proof.put("afterDrive",s.vehicle.savedState().tag());
        }));
        s.steps.add(new Step("native-dismount",()->s.both("vehicle_dismount",s.vehicle.getUUID().toString()),()->s.vehicle.getPassengers().isEmpty(),()->{}));
        waitStep(s,"coast-to-park",100);snapshot(s,"parked");
    }
    private static void waitStep(Session s,String name,int ticks){s.steps.add(new Step(name,()->{},()->s.now()-s.entered>=ticks,()->{}));}
    private static void frameActors(Session s){
        var point=s.vehicle.position();boolean fleet=Set.of("duo","cargo").contains(s.proof.getString("vehicleDesign"));
        for(int role=0;role<2;role++)if(!s.actors.get(role).isPassenger())s.actors.get(role).teleportTo(s.server.overworld(),point.x+role*(fleet?1.2:2.5),65,point.z-(fleet?1.6:2.7),Set.of(),0,0);
    }
    private static void snapshot(Session s,String label){s.steps.add(new Step("snapshot-"+label,()->{
        frameActors(s);var row=new CompoundTag();row.putString("label",label);row.put("vehicleState",s.vehicle.savedState().tag());s.states.add(row);s.both("vehicle_snapshot",label+" "+s.vehicle.getUUID());
    },()->true,()->{}));}
    private static void maintenance(Session s,String action){s.steps.add(new Step("paid-"+action,()->{frameActors(s);s.maintenance=action;s.action(0,"command","lotf_vehicle_maintain "+action);},()->s.maintenance==null,()->{}));}
    private static void force(Session s,String kind,int role,String command,boolean accepted){
        s.steps.add(new Step("force-"+kind,()->{
            frameActors(s);s.denied=kind.equals("claim");s.expectedCommand="lotf force "+command;s.commandRole=role;s.seeded=false;s.expectAccepted=accepted;
            s.operation=new CompoundTag();s.operation.putString("kind",kind);s.operation.putString("command",s.expectedCommand);s.operation.putBoolean("expectedAccepted",accepted);
            s.action(role,"vehicle_force",s.vehicle.getUUID()+" "+command);
        },()->s.seeded,()->{
            require(s.operation.getBoolean("accepted")==accepted,"Actual paid Force result differs for "+kind);
            var actor=s.actors.get(role);double energy=actor.getData(ProgressAttachments.PLAYER_PROGRESS).snapshot().forceEnergy();
            if(!accepted)require(energy==s.operation.getDouble("energyBefore"),"Refused vehicle command must not spend energy");
            else require(energy<s.operation.getDouble("energyBefore"),"Accepted vehicle command must spend actual Force");
            s.operation.putDouble("energyAfterObservation",energy);s.observations.add(s.operation);s.denied=false;s.expectedCommand=null;
        }));
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void seedAtRealCommand(CommandEvent event){
        if(!enabled()||!(event.getParseResults().getContext().getSource().getEntity() instanceof ServerPlayer actor))return;
        var s=SESSIONS.get(actor.server);if(s==null||s.finished||s.expectedCommand==null||actor!=s.actors.get(s.commandRole)
                ||!event.getParseResults().getReader().getString().equals(s.expectedCommand))return;
        try{
            require(!s.seeded,"Exactly one actual native command required");
            if(!s.operation.getString("kind").equals("cooldown")){
                var current=s.vehicle.savedState().snapshot().orElseThrow();boolean lifting=s.expectedCommand.endsWith("lift_vehicle");
                var motion=new SpeederMotion.State(lifting?0:.2,lifting?0:-.3,current.motion().yaw(),current.motion().energy());
                s.vehicle.applyRechargeState(s.vehicle.savedState().withMotion(current.pose(),motion));s.vehicle.setDeltaMovement(0,motion.verticalSpeed(),motion.speed());
            }
            s.operation.put("beforeVehicle",s.vehicle.savedState().tag());s.operation.putDouble("energyBefore",actor.getData(ProgressAttachments.PLAYER_PROGRESS).snapshot().forceEnergy());s.operation.putLong("commandTick",s.now());s.operation.putUUID("actor",actor.getUUID());s.seeded=true;
        }catch(Exception failure){fail(s,failure);}
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void paid(PowerUseCommitted event){
        if(!enabled())return;var server=net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();var s=SESSIONS.get(server);
        if(s==null||s.finished||s.operation==null||!POWER.equals(event.power)||!event.context.equals(s.vehicle.getUUID()))return;
        try{
            require(s.seeded&&s.expectAccepted&&event.actor.equals(s.actors.get(s.commandRole).getUUID())&&!s.operation.getBoolean("accepted"),"Unexpected or duplicate vehicle use");
            s.operation.putBoolean("accepted",true);s.operation.put("afterVehicle",s.vehicle.savedState().tag());
            s.operation.putDouble("energyAfter",s.actors.get(s.commandRole).getData(ProgressAttachments.PLAYER_PROGRESS).snapshot().forceEnergy());
            var before=new VehicleState(s.operation.getCompound("beforeVehicle")).snapshot().orElseThrow();var after=s.vehicle.savedState().snapshot().orElseThrow();
            require(before.blueprint().equals(after.blueprint())&&before.health().equals(after.health())&&before.motion().energy()==after.motion().energy(),"Force must preserve design, HP and battery");
            if(s.expectedCommand.endsWith("stabilize"))require(Math.abs(after.motion().verticalSpeed()-before.motion().verticalSpeed()*.25)<1e-8&&after.motion().speed()==before.motion().speed(),"Actual vertical damping must match default retention");
            if(s.expectedCommand.endsWith("brake"))require(Math.abs(after.motion().speed()-before.motion().speed()*.25)<1e-8&&after.motion().verticalSpeed()==before.motion().verticalSpeed(),"Actual horizontal damping must match default retention");
        }catch(Exception failure){fail(s,failure);}
    }
    private static CompoundTag stable(CompoundTag raw){
        var result=NativeOwnedItems.read(raw);var attachments=raw.getCompound("neoforge:attachments");
        for(var key:List.of("player_progress","learned_powers","power_mastery","speeder_recharge_receipt")){String id="legacyoftheforce:"+key;if(attachments.contains(id))result.put(id,attachments.get(id).copy());}return result;
    }
    private static void recover(Session s)throws Exception{
        require(s.old.getLong("pid")!=ProcessHandle.current().pid(),"Separate recovery JVM required");var oldSockets=s.old.getList("sockets",Tag.TAG_COMPOUND);var players=s.old.getList("players",Tag.TAG_COMPOUND);
        for(int role=0;role<2;role++)require(s.actors.get(role).getUUID().equals(oldSockets.getCompound(role).getUUID("owner"))&&stable(players.getCompound(role)).equals(stable(new VerifiedPlayerSaveBarrier().persist(s.actors.get(role)))),"Original native player aggregate required");
        var id=s.old.getUUID("vehicle");var target=s.server.overworld().getEntity(id);if(!(target instanceof SpeederEntity))throw new IllegalStateException("Original loaded native vehicle required");s.vehicle=(SpeederEntity)target;
        require(s.vehicle.savedState().tag().equals(s.old.getCompound("finalVehicle")),"Recovered vehicle must retain native state exactly");s.proof.putUUID("vehicle",id);s.proof.putLong("originalPid",s.old.getLong("pid"));s.proof.putString("sourceRun",System.getProperty("lotf.validation.vehicleRecoveryFrom",""));
        s.proof.putString("vehicleDesign",s.old.getString("vehicleDesign"));snapshot(s,"recovered");
    }
    private static void finish(Session s)throws Exception{
        var players=new ListTag();for(var actor:s.actors)players.add(new VerifiedPlayerSaveBarrier().persist(actor));
        new VerifiedEntitySaveBarrier().persist(s.vehicle);s.server.saveEverything(true,true,true);
        s.proof.put("players",players);s.proof.put("finalVehicle",s.vehicle.savedState().tag());s.proof.put("observations",s.observations);s.proof.put("states",s.states);s.proof.put("liftSamples",s.lift);s.proof.put("fleetMotion",s.fleetMotion);s.proof.putBoolean("passed",true);
        AtomicNbtFile.write(s.root.resolve("validation/"+(s.recovery?"final-vehicle-recovery.nbt":"final-vehicle-server.nbt")),s.proof,4*1024*1024);
        s.finished=true;s.denied=false;LegacyOfTheForce.LOGGER.info("FINAL_VEHICLE_SERVER_PASS");for(var actor:s.actors)actor.sendSystemMessage(Component.literal("LOTF_FINAL_PASS"));s.both("finish","");
    }
    private static void fail(Session s,Exception failure){
        s.finished=true;s.denied=false;s.proof.putBoolean("passed",false);s.proof.putString("error",failure.toString());
        try{AtomicNbtFile.write(s.root.resolve("validation/final-vehicle-failed.nbt"),s.proof,4*1024*1024);}catch(Exception extra){failure.addSuppressed(extra);}
        LegacyOfTheForce.LOGGER.error("FINAL_VEHICLE_SERVER_FAILED",failure);for(var actor:s.actors)actor.sendSystemMessage(Component.literal("LOTF_FINAL_ABORT"));
    }
    private FinalVehicleValidation(){}
}
