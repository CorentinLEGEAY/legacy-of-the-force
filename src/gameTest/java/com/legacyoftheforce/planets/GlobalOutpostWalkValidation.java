package com.legacyoftheforce.planets;

import com.google.gson.*;
import com.legacyoftheforce.LegacyOfTheForce;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Observes actual survival movement through saved worldgen; never clears/pastes a route. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class GlobalOutpostWalkValidation {
    private static final Map<MinecraftServer,Session> SESSIONS=new IdentityHashMap<>();
    private static final class Session {
        final Path root;final Set<String> completed=new HashSet<>();Walk active;
        Session(Path root){this.root=root;}
    }
    private static final class Walk {
        final String planet;final UUID actor;final ServerLevel level;final List<BlockPos> path;
        final List<PlanetOutpostGeometry.Cell> cells;final int chunkX,chunkZ,base;final long started;final BlockPos origin;
        final JsonArray visited=new JsonArray(),samples=new JsonArray();Vec3 previous;int cursor;
        Walk(String planet,ServerPlayer actor,ServerLevel level,List<BlockPos> path,List<PlanetOutpostGeometry.Cell> cells,int chunkX,int chunkZ,int base){
            this.planet=planet;this.actor=actor.getUUID();this.level=level;this.path=List.copyOf(path);this.cells=cells;this.chunkX=chunkX;this.chunkZ=chunkZ;this.base=base;
            started=level.getServer().overworld().getGameTime();previous=actor.position();origin=actor.blockPosition().immutable();
        }
    }
    private static boolean enabled(){return Boolean.getBoolean("lotf.validation.globalWalk");}
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    @SubscribeEvent public static void start(ServerStartedEvent event){
        if(!enabled())return;var server=event.getServer();var root=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        require(server.isDedicatedServer()&&server.getPort()==25589&&root.getParent().getFileName().toString().matches("run-global-rg[a-z0-9]+"),"Exclusive saved-world walking fixture required");
        server.overworld().getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
        SESSIONS.put(server,new Session(root));
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){SESSIONS.remove(event.getServer());}
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){
        if(!enabled())return;
        event.getDispatcher().register(Commands.literal("lotf_global_walk").requires(s->s.hasPermission(4))
                .then(Commands.argument("planet",StringArgumentType.word()).executes(ctx->{
                    var actor=ctx.getSource().getPlayerOrException();var server=actor.server;var session=SESSIONS.get(server);
                    try{
                        require(session!=null&&session.active==null&&server.getPlayerCount()==1&&actor.getGameProfile().getName().equals("FinalOne"),"One original native walker required");
                        var connection=actor.connection.getConnection();require(!actor.isFakePlayer()&&!connection.isMemoryConnection()&&connection.getRemoteAddress() instanceof InetSocketAddress socket&&socket.getAddress().isLoopbackAddress(),"Real loopback socket required");
                        String planet=StringArgumentType.getString(ctx,"planet");var id=Arrays.stream(PlanetId.values()).filter(p->p.key().equals(planet)).findFirst().orElseThrow();
                        require(!session.completed.contains(planet),"Preserve completed walk");
                        var recorded=JsonParser.parseString(Files.readString(session.root.resolve("validation/global-generation/"+planet+".json"))).getAsJsonObject();
                        require(recorded.get("found").getAsBoolean()&&recorded.get("layoutVersion").getAsInt()==PlanetOutpostGeometry.VERSION,"Saved current worldgen proof required");
                        var level=Objects.requireNonNull(server.getLevel(id.dimension()));int cx=recorded.get("chunkX").getAsInt(),cz=recorded.get("chunkZ").getAsInt(),base=recorded.get("baseY").getAsInt(),rotation=recorded.get("rotation").getAsInt();
                        for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)level.getChunk(cx+x,cz+z);
                        var cells=PlanetOutpostGeometry.build(planet,recorded.get("variant").getAsInt(),rotation);
                        verifyCells(level,cx,cz,base,cells);
                        var floors=PlanetOutpostGeometry.route(planet,rotation);var route=floors.stream().map(p->new BlockPos(cx*16+p.x(),base+p.y()+1,cz*16+p.z())).toList();
                        require(route.size()>=2&&route.size()<=16,"Bounded saved route required");
                        for(var point:route)for(int y=0;y<2;y++)require(level.getBlockState(point.above(y)).getCollisionShape(level,point.above(y)).isEmpty(),"Saved route is obstructed at "+point);
                        actor.closeContainer();actor.setGameMode(GameType.SURVIVAL);actor.removeAllEffects();actor.getFoodData().setFoodLevel(20);actor.setHealth(actor.getMaxHealth());
                        var first=Vec3.atBottomCenterOf(route.getFirst());
                        TravelLifecycle.permit(actor,()->actor.teleportTo(level,first.x,first.y,first.z,0,0));actor.setDeltaMovement(Vec3.ZERO);
                        var path=new ArrayList<>(route.subList(1,route.size()));for(int i=route.size()-2;i>=0;i--)path.add(route.get(i));
                        session.active=new Walk(planet,actor,level,path,cells,cx,cz,base);
                        var message=new StringJoiner(";");for(var point:path)message.add(point.getX()+","+point.getY()+","+point.getZ());
                        actor.sendSystemMessage(Component.literal("LOTF_OUTPOST_ROUTE "+planet+" "+message));
                        LegacyOfTheForce.LOGGER.info("OUTPOST_WALK_STARTED planet={} owner={} checkpoints={}",planet,actor.getUUID(),path.size());return 1;
                    }catch(Exception failure){abort(server,session,actor,failure);return 0;}
                })));
    }
    private static void verifyCells(ServerLevel level,int cx,int cz,int base,List<PlanetOutpostGeometry.Cell> cells){
        for(var cell:cells){var at=new BlockPos(cx*16+cell.x(),base+cell.y(),cz*16+cell.z());require(level.getBlockState(at).equals(PlanetTerrainBlocks.state(cell.material())),"Original saved block differs at "+at);}
    }
    private static JsonObject position(ServerPlayer actor,long tick){
        var row=new JsonObject();row.addProperty("tick",tick);row.addProperty("x",actor.getX());row.addProperty("y",actor.getY());row.addProperty("z",actor.getZ());row.addProperty("onGround",actor.onGround());return row;
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        var server=event.getServer();var session=SESSIONS.get(server);if(session==null||session.active==null)return;var walk=session.active;var actor=server.getPlayerList().getPlayer(walk.actor);
        try{
            long now=server.overworld().getGameTime();require(now-walk.started<2400,"Native outpost walk exceeded120server seconds");
            require(actor!=null&&actor.isAlive()&&actor.serverLevel()==walk.level&&actor.gameMode.getGameModeForPlayer()==GameType.SURVIVAL&&!actor.getAbilities().flying&&!actor.isPassenger(),"Original survival walker must remain in the dimension");
            require(Double.isFinite(actor.position().lengthSqr()),"Finite native position required");
            if(now-walk.started>20)require(actor.position().distanceToSqr(walk.previous)<4,"Unexpected teleport during the actual walk");walk.previous=actor.position();
            if(now%5==0){require(walk.samples.size()<500,"Bounded native motion trace required");walk.samples.add(position(actor,now));}
            if(walk.cursor<walk.path.size()){
                var target=Vec3.atBottomCenterOf(walk.path.get(walk.cursor));var delta=actor.position().subtract(target);
                if(delta.x*delta.x+delta.z*delta.z<.35*.35&&Math.abs(delta.y)<.65){var row=position(actor,now);row.addProperty("index",walk.cursor);walk.visited.add(row);walk.cursor++;}
            }
            if(walk.cursor<walk.path.size()||!actor.onGround())return;
            verifyCells(walk.level,walk.chunkX,walk.chunkZ,walk.base,walk.cells);
            for(var point:walk.path)for(int y=0;y<2;y++)require(walk.level.getBlockState(point.above(y)).getCollisionShape(walk.level,point.above(y)).isEmpty(),"Walked route became obstructed at "+point);
            var proof=new JsonObject();proof.addProperty("schemaVersion",1);proof.addProperty("planet",walk.planet);proof.addProperty("serverPid",ProcessHandle.current().pid());proof.addProperty("owner",actor.getUUID().toString());
            proof.addProperty("layoutVersion",PlanetOutpostGeometry.VERSION);proof.addProperty("dimension",walk.level.dimension().location().toString());proof.addProperty("initialPlacementFixture",true);proof.addProperty("paidTravelCertified",false);
            proof.addProperty("memoryConnection",actor.connection.getConnection().isMemoryConnection());proof.addProperty("endpoint",actor.connection.getConnection().getRemoteAddress().toString());
            proof.addProperty("initialHealthFoodFixture",true);proof.addProperty("inheritedEffectsCleared",true);proof.addProperty("operator",server.getPlayerList().isOp(actor.getGameProfile()));proof.addProperty("verifiedHeadroomBeforeAndAfter",true);
            proof.add("origin",point(walk.origin));var waypoints=new JsonArray();walk.path.forEach(p->waypoints.add(point(p)));proof.add("waypoints",waypoints);
            proof.addProperty("verifiedBlocksBeforeAndAfter",walk.cells.size());proof.addProperty("checkpoints",walk.path.size());proof.addProperty("nativeTicks",now-walk.started);proof.add("visited",walk.visited);proof.add("samples",walk.samples);proof.addProperty("passed",true);
            var folder=session.root.resolve("validation/global-walk/session-"+ProcessHandle.current().pid());Files.createDirectories(folder);Files.writeString(folder.resolve(walk.planet+".json"),new GsonBuilder().setPrettyPrinting().create().toJson(proof),StandardOpenOption.CREATE_NEW);
            session.completed.add(walk.planet);session.active=null;actor.sendSystemMessage(Component.literal("LOTF_OUTPOST_DONE "+walk.planet));
            LegacyOfTheForce.LOGGER.info("OUTPOST_WALK_PASS planet={} visited={} nativeTicks={}",walk.planet,walk.visited.size(),now-walk.started);
        }catch(Exception failure){abort(server,session,actor,failure);}
    }
    private static void abort(MinecraftServer server,Session session,ServerPlayer actor,Exception failure){
        LegacyOfTheForce.LOGGER.error("OUTPOST_WALK_FAILED",failure);
        if(session!=null){try{var proof=new JsonObject();proof.addProperty("passed",false);proof.addProperty("error",failure.toString());if(session.active!=null){proof.addProperty("planet",session.active.planet);proof.add("visited",session.active.visited);proof.add("samples",session.active.samples);}var folder=session.root.resolve("validation/global-walk/session-"+ProcessHandle.current().pid());Files.createDirectories(folder);Files.writeString(folder.resolve("failed.json"),new GsonBuilder().setPrettyPrinting().create().toJson(proof),StandardOpenOption.CREATE_NEW);}catch(Exception extra){failure.addSuppressed(extra);}session.active=null;}
        if(actor!=null)actor.sendSystemMessage(Component.literal("LOTF_OUTPOST_ABORT"));
    }
    private static JsonArray point(BlockPos pos){var point=new JsonArray();point.add(pos.getX());point.add(pos.getY());point.add(pos.getZ());return point;}
    private GlobalOutpostWalkValidation(){}
}
