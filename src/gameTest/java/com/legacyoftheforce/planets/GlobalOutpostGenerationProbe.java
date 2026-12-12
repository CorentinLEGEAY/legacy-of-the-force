package com.legacyoftheforce.planets;

import com.google.gson.*;
import com.mojang.brigadier.arguments.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Read-only recognition of real worldgen. Never pastes the expected outpost into the world. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class GlobalOutpostGenerationProbe {
    private record Layout(int variant,int rotation,List<PlanetOutpostGeometry.Cell> cells,PlanetOutpostGeometry.Cell anchor){}
    private record Job(ServerLevel level,String planet,int limit,List<Layout> layouts){}
    private static Job job;private static int scanned;private static long started;private static double generationMs;
    @SubscribeEvent public static void register(RegisterCommandsEvent event){
        event.getDispatcher().register(Commands.literal("lotf_global_visit").requires(s->s.hasPermission(4))
                .then(Commands.argument("planet",StringArgumentType.word()).executes(ctx->{
                    var server=ctx.getSource().getServer();var root=server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).toAbsolutePath().normalize();
                    if(!Boolean.getBoolean("lotf.validation.globalArt")||!root.getParent().getFileName().toString().matches("run-global-rg[a-z0-9]+"))throw new IllegalStateException("Isolated review world required");
                    String planet=StringArgumentType.getString(ctx,"planet");
                    var id=Arrays.stream(PlanetId.values()).filter(p->p.key().equals(planet)).findFirst().orElseThrow();
                    var actor=server.getPlayerList().getPlayerByName("FinalOne");if(actor==null)throw new IllegalStateException("Photographer absent");
                    try{
                        var proof=JsonParser.parseString(Files.readString(root.resolve("validation/global-generation/"+planet+".json"))).getAsJsonObject();
                        if(!proof.get("found").getAsBoolean())throw new IllegalStateException("No real generated outpost found");
                        var level=Objects.requireNonNull(server.getLevel(id.dimension()));int cx=proof.get("chunkX").getAsInt(),cz=proof.get("chunkZ").getAsInt(),base=proof.get("baseY").getAsInt();
                        for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)level.getChunk(cx+dx,cz+dz);
                        if(proof.get("layoutVersion").getAsInt()!=PlanetOutpostGeometry.VERSION)throw new IllegalStateException("Obsolete layout proof");
                        var cells=PlanetOutpostGeometry.build(planet,proof.get("variant").getAsInt(),proof.get("rotation").getAsInt());
                        for(var cell:cells)if(!level.getBlockState(new BlockPos(cx*16+cell.x(),base+cell.y(),cz*16+cell.z())).equals(PlanetTerrainBlocks.state(cell.material())))
                            throw new IllegalStateException("Saved outpost block differs: "+cell);
                        var route=PlanetOutpostGeometry.route(planet,proof.get("rotation").getAsInt());
                        for(var step:route)for(int up=1;up<=2;up++){
                            var pos=new BlockPos(cx*16+step.x(),base+step.y()+up,cz*16+step.z());
                            if(!level.getBlockState(pos).getCollisionShape(level,pos).isEmpty())throw new IllegalStateException("Saved route obstructed at "+pos);
                        }
                        var check=new JsonObject();check.addProperty("planet",planet);check.addProperty("serverPid",ProcessHandle.current().pid());
                        check.addProperty("layoutVersion",PlanetOutpostGeometry.VERSION);check.addProperty("verifiedNativeBlocks",cells.size());
                        check.addProperty("verifiedRouteSteps",route.size());check.addProperty("scope","Read-only live server block/headroom comparison after opening the saved review world; not a player walking test");
                        var checks=root.resolve("validation/global-reload/session-"+ProcessHandle.current().pid());Files.createDirectories(checks);
                        Files.writeString(checks.resolve(planet+".json"),new GsonBuilder().setPrettyPrinting().create().toJson(check),StandardOpenOption.CREATE_NEW);
                        var focus=new net.minecraft.world.phys.Vec3(cx*16+7.5,base+3,cz*16+7.5);
                        var camera=clearCamera(level,cx,cz,base,proof.get("rotation").getAsInt(),focus);
                        actor.closeContainer();actor.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
                        TravelLifecycle.permit(actor,()->actor.teleportTo(level,camera.x,camera.y-actor.getEyeHeight(),camera.z,0,0));
                        actor.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,focus);
                        actor.sendSystemMessage(net.minecraft.network.chat.Component.literal("LOTF_GLOBAL_ART site_"+planet+"_quarter "+(cx*16+7)+" "+base+" "+(cz*16+7)));return 1;
                    }catch(java.io.IOException error){throw new IllegalStateException(error);}
                })));
        event.getDispatcher().register(Commands.literal("lotf_global_probe").requires(s->s.hasPermission(4))
                .then(Commands.argument("planet",StringArgumentType.word()).then(Commands.argument("chunks",IntegerArgumentType.integer(1,256)).executes(ctx->{
                    var server=ctx.getSource().getServer();var path=server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).toAbsolutePath().normalize();
                    if(!Boolean.getBoolean("lotf.validation.globalArt")||!path.getParent().getFileName().toString().matches("run-global-rg[a-z0-9]+"))throw new IllegalStateException("Isolated review world required");
                    if(job!=null)throw new IllegalStateException("Generation probe already active");
                    org.apache.logging.log4j.core.config.Configurator.setLevel("com.legacyoftheforce.planets.AlienLandscapeFeature",org.apache.logging.log4j.Level.DEBUG);
                    String planet=StringArgumentType.getString(ctx,"planet");var id=Arrays.stream(PlanetId.values()).filter(p->p.key().equals(planet)).findFirst().orElseThrow();
                    var layouts=new ArrayList<Layout>();
                    for(int variant=0;variant<3;variant++)for(int rotation=0;rotation<4;rotation++){
                        var cells=PlanetOutpostGeometry.build(planet,variant,rotation);var anchor=cells.stream().filter(c->c.y()==0).findFirst().orElseThrow();
                        layouts.add(new Layout(variant,rotation,cells,anchor));
                    }
                    job=new Job(Objects.requireNonNull(server.getLevel(id.dimension())),planet,IntegerArgumentType.getInteger(ctx,"chunks"),List.copyOf(layouts));scanned=0;generationMs=0;started=System.nanoTime();
                    server.sendSystemMessage(net.minecraft.network.chat.Component.literal("LOTF_GLOBAL_PROBE_BEGIN "+planet));return 1;
                }))));
    }
    private static net.minecraft.world.phys.Vec3 clearCamera(ServerLevel level,int cx,int cz,int base,int rotation,net.minecraft.world.phys.Vec3 focus){
        // Prefer the entrance, then alternate sides/heights without deleting any foliage.
        for(int turn:new int[]{0,1,3,2}){
            int r=Math.floorMod(rotation+turn,4);double fx=0,fz=-1;
            for(int i=0;i<r;i++){double next=-fz;fz=fx;fx=next;}
            for(int height:new int[]{9,13,17})for(int side:new int[]{9,-9,0})for(int distance:new int[]{18,22,15}){
                var eye=new net.minecraft.world.phys.Vec3(focus.x+fx*distance-fz*side,base+height,focus.z+fz*distance+fx*side);
                if(!level.getBlockState(BlockPos.containing(eye)).isAir())continue;
                boolean clear=true;int samples=(int)Math.ceil(eye.distanceTo(focus)*2);
                for(int s=0;s<samples;s++){
                    var point=eye.lerp(focus,s/(double)samples);
                    if(point.x>=cx*16&&point.x<cx*16+16&&point.z>=cz*16&&point.z<cz*16+16&&point.y<=base+12)break;
                    if(!level.getBlockState(BlockPos.containing(point)).isAir()){clear=false;break;}
                }
                if(clear)return eye;
            }
        }
        throw new IllegalStateException("No unobstructed review camera; preserve this failed site");
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        if(job==null)return;var current=job;
        // Contiguous fresh region, one chunk per native server tick. Neighbor generation remains vanilla.
        int offset=Integer.getInteger("lotf.validation.generationOffset",0);
        int cx=96+(scanned+offset)%16,cz=96+(scanned+offset)/16;long start=System.nanoTime();var chunk=current.level.getChunk(cx,cz);generationMs+=(System.nanoTime()-start)/1e6;scanned++;
        var pos=new BlockPos.MutableBlockPos();
        for(var layout:current.layouts){
            int ax=cx*16+layout.anchor.x(),az=cz*16+layout.anchor.z();
            int top=current.level.getHeight(Heightmap.Types.WORLD_SURFACE,ax,az);
            for(int base=top;base>=Math.max(current.level.getMinBuildHeight()+7,top-20);base--){
                if(!matches(current.level,pos.set(ax,base,az),layout.anchor.material()))continue;
                boolean exact=true;
                for(var cell:layout.cells)if(!matches(current.level,pos.set(cx*16+cell.x(),base+cell.y(),cz*16+cell.z()),cell.material())){exact=false;break;}
                if(!exact)continue;
                var proof=baseProof(current,true);proof.addProperty("chunkX",cx);proof.addProperty("chunkZ",cz);proof.addProperty("baseY",base);
                proof.addProperty("variant",layout.variant);proof.addProperty("rotation",layout.rotation);proof.addProperty("exactNativeBlocks",layout.cells.size());
                proof.addProperty("structureReferences",chunk.getAllReferences().size());proof.addProperty("generatedRatherThanPasted",true);
                write(current,proof);job=null;return;
            }
        }
        if(scanned==current.limit){write(current,baseProof(current,false));job=null;}
    }
    private static boolean matches(ServerLevel level,BlockPos pos,String material){return level.getBlockState(pos).is(PlanetTerrainBlocks.state(material).getBlock());}
    private static JsonObject baseProof(Job current,boolean found){
        var proof=new JsonObject();proof.addProperty("scope","Native generation and exact prefab recognition; no artificial structure placement");proof.addProperty("found",found);
        proof.addProperty("layoutVersion",PlanetOutpostGeometry.VERSION);
        proof.addProperty("startChunkIndex",Integer.getInteger("lotf.validation.generationOffset",0));
        proof.addProperty("planet",current.planet);proof.addProperty("serverPid",ProcessHandle.current().pid());proof.addProperty("seed",current.level.getSeed());proof.addProperty("scannedChunks",scanned);
        proof.addProperty("generationWallMs",generationMs);proof.addProperty("totalWallMs",(System.nanoTime()-started)/1e6);return proof;
    }
    private static void write(Job current,JsonObject proof){
        try{var out=current.level.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("validation/global-generation");Files.createDirectories(out);
            Files.writeString(out.resolve(current.planet+".json"),new GsonBuilder().setPrettyPrinting().create().toJson(proof),StandardOpenOption.CREATE_NEW);
        }catch(java.io.IOException error){throw new IllegalStateException(error);}
        current.level.getServer().sendSystemMessage(net.minecraft.network.chat.Component.literal("LOTF_GLOBAL_PROBE_END "+current.planet+" "+proof.get("found")));
    }
}
