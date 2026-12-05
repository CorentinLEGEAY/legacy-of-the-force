package com.legacyoftheforce.content;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.operation.*;
import com.legacyoftheforce.planets.*;
import com.legacyoftheforce.speeder.SpeederContent;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.nio.file.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** Observes continuation of the paid adventure; no grants, health, teleports, recipes or world edits. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class AdventureContinuationValidation {
    private static final List<String> PHASES=List.of("VIEWED","CRAFTED","DECODED","ARRIVED","PLACED","RETURNED","FINISHED");
    private static final Map<MinecraftServer,Session> SESSIONS=new IdentityHashMap<>();
    private static boolean observation(){return Boolean.getBoolean("lotf.validation.adventureObservation");}
    private static String proofName(){return observation()?"adventure-observation-server.nbt":"adventure-continuation-server.nbt";}
    private static final class Session {
        final MinecraftServer server;final Path root;final ListTag before=new ListTag(),snapshots=new ListTag(),sockets=new ListTag();final int[] stages={0,0};
        final List<String> phases=observation()?List.of("VIEWED","FINISHED"):PHASES;
        final ListTag floors=new ListTag(),properties=new ListTag();
        Session(MinecraftServer server,Path root){this.server=server;this.root=root;}
    }
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    public static void prepare(MinecraftServer server)throws Exception{
        if(!Boolean.getBoolean("lotf.validation.adventureContinuation"))return;
        require(Boolean.getBoolean("lotf.validation.adventureRecovery")&&server.isDedicatedServer()&&server.getPort()==25586&&!SESSIONS.containsKey(server),"Paid isolated recovery required");
        var root=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();require(!Files.exists(root.resolve("validation/"+proofName())),"Preserve previous continuation proof");
        var s=new Session(server,root);for(var name:AdventureRoute.NAMES){var actor=server.getPlayerList().getPlayerByName(name);s.before.add(new VerifiedPlayerSaveBarrier().persist(actor));
            var socket=new CompoundTag();socket.putUUID("owner",actor.getUUID());socket.putString("name",name);socket.putString("remote",actor.connection.getConnection().getRemoteAddress().toString());socket.putBoolean("memory",actor.connection.getConnection().isMemoryConnection());socket.putBoolean("operator",actor.hasPermissions(2));s.sockets.add(socket);
        }
        if(observation())verifyFloorFaces(s);
        SESSIONS.put(server,s);
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){
        if(!Boolean.getBoolean("lotf.validation.adventureContinuation"))return;
        event.getDispatcher().register(Commands.literal("lotf_continuation")
            .then(Commands.literal("phase").then(Commands.argument("name",StringArgumentType.word()).executes(ctx->record(ctx.getSource().getPlayerOrException(),StringArgumentType.getString(ctx,"name"),null))))
            .then(Commands.literal("placed").then(Commands.argument("position",BlockPosArgument.blockPos()).executes(ctx->record(ctx.getSource().getPlayerOrException(),"PLACED",BlockPosArgument.getBlockPos(ctx,"position"))))));
    }
    private static void feedback(ServerPlayer actor,String text){actor.sendSystemMessage(Component.literal("LOTF_CONTINUATION_"+text));}
    private static void both(Session s,String text){for(var name:AdventureRoute.NAMES)feedback(s.server.getPlayerList().getPlayerByName(name),text);}
    private static int record(ServerPlayer actor,String phase,BlockPos placed){
        var s=SESSIONS.get(actor.server);int role=AdventureRoute.NAMES.indexOf(actor.getGameProfile().getName());
        try{
            require(s!=null&&role>=0&&actor.isAlive()&&!actor.isFakePlayer()&&!actor.hasPermissions(2)&&!actor.connection.getConnection().isMemoryConnection(),"Original non-OP native actor required");
            require(s.stages[role]<s.phases.size()&&s.phases.get(s.stages[role]).equals(phase),"Bounded continuation phase order required");
            var raw=new VerifiedPlayerSaveBarrier().persist(actor);var original=s.before.getCompound(role);var row=new CompoundTag();row.putInt("role",role);row.putString("phase",phase);row.put("player",raw);
            require(raw.getUUID("UUID").equals(original.getUUID("UUID")),"Original owner required");
            var old=original.getCompound("neoforge:attachments");var now=raw.getCompound("neoforge:attachments");
            for(var key:List.of("player_progress","speeder_assembly_receipt","speeder_recharge_receipt","boss_loot_receipt"))require(Objects.equals(old.get("legacyoftheforce:"+key),now.get("legacyoftheforce:"+key)),"Continuation cannot grant progression or replay receipts: "+key);
            if(phase.equals("VIEWED"))require(original.get("Inventory").equals(raw.get("Inventory"))&&original.get("Pos").equals(raw.get("Pos")),"Views and reversible saber use must restore every paid component/slot without moving actors");
            if(phase.equals("CRAFTED"))require(actor.getInventory().countItem(PlanetContent.TERMINAL_ITEM.get())==2&&actor.getInventory().countItem(PlanetContent.coordinates(PlanetId.TATOOINE))==1,"Native crafted portable terminals and one actual chart required");
            if(Set.of("DECODED","ARRIVED","RETURNED").contains(phase)){
                var journal=AtomicNbtFile.read(s.root.resolve("data/legacyoftheforce/travel/"+actor.getUUID()+".nbt"),262144);
                String kind=phase.equals("DECODED")?"DISCOVER":phase.equals("ARRIVED")?"OUTBOUND":"RETURN";
                require(journal.getUUID("owner").equals(actor.getUUID())&&journal.getString("phase").equals("DONE")&&journal.getString("kind").equals(kind)
                        &&journal.getString("planet").equals(PlanetId.TATOOINE.id().toString()),"Actual completed Tatooine transaction required");
                var active=journal.getCompound("after").getCompound("atlas").copy();active.remove("pending");
                require(journal.getCompound("after").get("Inventory").equals(raw.get("Inventory"))&&active.equals(actor.getData(PlanetContent.ATLAS.get()).tag()),"Native player must match durable active receipt");row.put("journal",journal);
            }
            if(phase.equals("ARRIVED")||phase.equals("PLACED"))require(actor.level().dimension().equals(PlanetId.TATOOINE.dimension()),"Actual Tatooine arrival required");
            else require(actor.level().dimension().equals(Level.OVERWORLD),"Actual home dimension required");
            if(phase.equals("PLACED")){
                require(placed!=null&&actor.canInteractWithBlock(placed,0)&&actor.serverLevel().getBlockState(placed).is(PlanetContent.TERMINAL.get())
                        &&actor.getInventory().countItem(PlanetContent.TERMINAL_ITEM.get())==1,"Paid portable terminal must be placed natively in reach");
                new VerifiedChunkSaveBarrier().persist(actor.serverLevel(),Set.of(placed));row.putIntArray("terminal",new int[]{placed.getX(),placed.getY(),placed.getZ()});
            }
            if(phase.equals("RETURNED")||phase.equals("FINISHED")){
                var atlas=actor.getData(PlanetContent.ATLAS.get()).view().orElseThrow();
                require(atlas.known(PlanetId.ILUM)&&atlas.known(PlanetId.TATOOINE)&&atlas.revision()==6&&!atlas.returnCredit()&&atlas.pending()==null,"Paid Ilum state must extend to Tatooine without reset");
                require(actor.getInventory().countItem(SpeederContent.ENERGY_CELL.get())==count(original,SpeederContent.ENERGY_CELL.get())-(observation()?0:2),"Native cell balance must match paid/observation scope");
            }
            if(observation())require(original.get("Inventory").equals(raw.get("Inventory"))&&original.get("Pos").equals(raw.get("Pos"))
                    &&Objects.equals(old.get("legacyoftheforce:travel_state"),now.get("legacyoftheforce:travel_state")),"Observation must retain exact items, position and paid atlas");
            s.snapshots.add(row);s.stages[role]++;write(s,false);feedback(actor,"ACK_"+phase);
            if(phase.equals("DECODED")&&s.stages[0]>=3&&s.stages[1]>=3)both(s,"TRAVEL_0");
            if(phase.equals("RETURNED")&&role==0)both(s,"TRAVEL_1");
            if(s.stages[0]==s.phases.size()&&s.stages[1]==s.phases.size()){write(s,true);both(s,"PASS");LegacyOfTheForce.LOGGER.info(observation()?"ADVENTURE_OBSERVATION_SERVER_PASS":"ADVENTURE_CONTINUATION_SERVER_PASS");}
            return 1;
        }catch(Exception failure){
            if(s!=null){try{write(s,false);}catch(Exception secondary){failure.addSuppressed(secondary);}both(s,"FAILED");}
            LegacyOfTheForce.LOGGER.error(observation()?"ADVENTURE_OBSERVATION_SERVER_FAILED":"ADVENTURE_CONTINUATION_SERVER_FAILED",failure);return 0;
        }
    }
    private static int count(CompoundTag raw,net.minecraft.world.item.Item item){int count=0;String id=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).toString();for(var entry:raw.getList("Inventory",Tag.TAG_COMPOUND)){var stack=(CompoundTag)entry;if(stack.getString("id").equals(id))count+=stack.getInt("count");}return count;}
    private static void write(Session s,boolean passed)throws Exception{
        var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putLong("pid",ProcessHandle.current().pid());proof.putString("scope",observation()?"paid_atlas_reload_real_equipment_observation_no_crafting":"paid_adventure_real_owned_equipment_native_crafting_tatooine_round_trip");
        proof.putLong("jvmStartedEpochMillis",java.lang.management.ManagementFactory.getRuntimeMXBean().getStartTime());
        proof.putString("source",System.getProperty("lotf.validation.source",""));proof.put("before",s.before);proof.put("snapshots",s.snapshots);proof.put("sockets",s.sockets);proof.putBoolean("passed",passed);
        proof.put("floorFaces",s.floors);proof.put("stationProperties",s.properties);
        AtomicNbtFile.write(s.root.resolve("validation/"+proofName()),proof,4*1024*1024);
    }
    private static void verifyFloorFaces(Session s){
        var world=s.server.overworld();
        for(var name:List.of("saber_workshop","speeder_garage","galactic_terminal","kinetic_receiver","crystal_inspector","speeder_charger","equipment_display")){
            var block=net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("legacyoftheforce",name));
            var state=block.defaultBlockState();require(!state.canOcclude(),"Open station must not occlude native neighbors: "+name);
            boolean touched=Set.of("saber_workshop","speeder_garage","galactic_terminal","kinetic_receiver").contains(name);
            boolean full=state.isCollisionShapeFullBlock(world,AdventureRoute.camp(0));if(touched)require(full,"Existing full collision must remain unchanged: "+name);
            var row=new CompoundTag();row.putString("station",name);row.putBoolean("canOcclude",state.canOcclude());row.putBoolean("fullCollision",full);s.properties.add(row);
            if(name.equals("kinetic_receiver")){boolean powered=state.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED,true).canOcclude();require(!powered,"Powered receiver must keep open occlusion");row.putBoolean("poweredCanOcclude",powered);}
        }
        for(int role=0;role<2;role++)for(var pos:List.of(AdventureRoute.workshop(role),AdventureRoute.garage(role),AdventureRoute.terminal(role))){
            var below=pos.below();var state=world.getBlockState(below);require(state.is(net.minecraft.world.level.block.Blocks.STONE),"Actual saved stone floor required");
            boolean visible=net.minecraft.world.level.block.Block.shouldRenderFace(state,world,below,net.minecraft.core.Direction.UP,pos);require(visible,"Native stone surface must render below open station");
            var row=new CompoundTag();row.putInt("role",role);row.putIntArray("position",new int[]{below.getX(),below.getY(),below.getZ()});row.putBoolean("visible",visible);s.floors.add(row);
        }
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){SESSIONS.remove(event.getServer());}
}
