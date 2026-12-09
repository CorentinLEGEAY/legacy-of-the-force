package com.legacyoftheforce.planets;

import com.google.gson.*;
import com.mojang.brigadier.arguments.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Explicit OP-only photography fixture, present only in gameTest; no items/progression granted. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class PlanetLandscapeValidation {
    @SubscribeEvent public static void register(RegisterCommandsEvent event){
        event.getDispatcher().register(Commands.literal("lotf_planet_art").requires(s->s.hasPermission(4))
            .then(Commands.argument("planet",StringArgumentType.word()).then(Commands.argument("site",IntegerArgumentType.integer(0,1))
            .executes(ctx->review(ctx.getSource().getServer(),StringArgumentType.getString(ctx,"planet"),IntegerArgumentType.getInteger(ctx,"site"))))));
    }
    private static int review(net.minecraft.server.MinecraftServer server,String key,int site){
        var planet=Arrays.stream(PlanetId.values()).filter(p->p.key().equals(key)).findFirst().orElseThrow();
        var level=Objects.requireNonNull(server.getLevel(planet.dimension()));
        int cx=site==0?8:40,cz=site==0?8:32,x=cx*16+8,z=cz*16+8;
        long start=System.nanoTime();for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)level.getChunk(cx+dx,cz+dz);
        double ms=(System.nanoTime()-start)/1e6;
        int y=level.getHeight(Heightmap.Types.WORLD_SURFACE,x,z);
        var counts=new TreeMap<String,Integer>();int low=999,high=-999;
        var pos=new net.minecraft.core.BlockPos.MutableBlockPos();
        for(int dx=0;dx<16;dx+=2)for(int dz=0;dz<16;dz+=2){
            int height=level.getHeight(Heightmap.Types.WORLD_SURFACE,cx*16+dx,cz*16+dz);low=Math.min(low,height);high=Math.max(high,height);
            for(int dy=Math.max(level.getMinBuildHeight(),height-64);dy<height;dy++){
                pos.set(cx*16+dx,dy,cz*16+dz);var id=BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock());
                if(id.getNamespace().equals("legacyoftheforce"))counts.merge(id.toString(),1,Integer::sum);
            }
        }
        if(counts.isEmpty())throw new IllegalStateException("No native planet materials generated: "+key);
        var proof=new JsonObject();proof.addProperty("planet",key);proof.addProperty("site",site);proof.addProperty("serverPid",ProcessHandle.current().pid());
        proof.addProperty("seed",level.getSeed());proof.addProperty("requestedChunks",25);proof.addProperty("generationWallMs",ms);
        proof.addProperty("minimumSampleHeight",low);proof.addProperty("maximumSampleHeight",high);
        proof.add("nativeMaterialSamples",new Gson().toJsonTree(counts));var actors=new JsonArray();
        for(var actor:server.getPlayerList().getPlayers()){
            if(!(actor.getGameProfile().getName().startsWith("Final")||actor.getGameProfile().getName().startsWith("Planet")))continue;
            actor.setGameMode(GameType.SPECTATOR);
            TravelLifecycle.permit(actor,()->actor.teleportTo(level,x+40,Math.min(y+22,level.getMaxBuildHeight()-6),z+40,135,20));
            if(actor.serverLevel()!=level)throw new IllegalStateException("Photographic transfer refused");
            actor.lookAt(EntityAnchorArgument.Anchor.EYES,new Vec3(x,y+(site==1?26:2),z));
            actor.sendSystemMessage(Component.literal("LOTF_PLANET_ART_"+key+"_"+site));actors.add(actor.getUUID().toString());
        }
        proof.add("actors",actors);proof.addProperty("scope","Fresh native terrain; OP spectator camera fixture, not paid travel");
        try {var root=server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve(server.isSingleplayer()?"validation/planet-art-solo":"validation/planet-art");Files.createDirectories(root);
            Files.writeString(root.resolve(key+"_"+site+".json"),new GsonBuilder().setPrettyPrinting().create().toJson(proof),StandardOpenOption.CREATE_NEW);
        }catch(java.io.IOException error){throw new IllegalStateException(error);}
        return actors.size();
    }
    private PlanetLandscapeValidation(){}
}
