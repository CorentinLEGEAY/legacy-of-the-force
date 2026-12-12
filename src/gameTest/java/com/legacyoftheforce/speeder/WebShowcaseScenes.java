package com.legacyoftheforce.speeder;

import com.legacyoftheforce.bosses.*;
import com.legacyoftheforce.planets.PlanetId;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Staged native photography, isolated copied world only. Never packaged with the mod. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class WebShowcaseScenes {
    private static BlockPos center;private static ServerLevel sceneLevel;
    @SubscribeEvent public static void register(RegisterCommandsEvent event){
        event.getDispatcher().register(Commands.literal("lotf_web_scene").requires(s->s.hasPermission(4))
            .then(Commands.argument("scene",StringArgumentType.word()).executes(ctx->{
                var server=ctx.getSource().getServer();var actor=server.getPlayerList().getPlayerByName("FinalOne");
                if(actor==null)throw new IllegalStateException("Photo actor absent");
                String key=StringArgumentType.getString(ctx,"scene");
                if(!server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).toAbsolutePath().toString().contains("run-design-web01"))throw new IllegalStateException("Isolated photo copy required");
                if(key.equals("setup")||key.equals("boss-stage")){
                    sceneLevel=server.getLevel((key.equals("setup")?PlanetId.ENDOR:PlanetId.MUSTAFAR).dimension());
                    int x=280,z=280;
                    sceneLevel.getChunk(x>>4,z>>4);
                    int y=sceneLevel.getChunkSource().getGenerator().getFirstOccupiedHeight(x,z,Heightmap.Types.WORLD_SURFACE_WG,sceneLevel,sceneLevel.getChunkSource().randomState())+2;
                    center=new BlockPos(x,y,z);
                    for(int dx=-8;dx<=8;dx++)for(int dz=-8;dz<=8;dz++){
                        for(int dy=-5;dy<=0;dy++)sceneLevel.setBlock(center.offset(dx,dy,dz),(dy==0?key.equals("setup")?Blocks.MOSS_BLOCK:Blocks.POLISHED_BLACKSTONE:Blocks.STONE).defaultBlockState(),2);
                        for(int dy=1;dy<=10;dy++)sceneLevel.setBlock(center.offset(dx,dy,dz),Blocks.AIR.defaultBlockState(),2);
                    }
                    actor.setGameMode(GameType.SURVIVAL);actor.teleportTo(sceneLevel,x+.5,y+1,z+6.5,180,0);
                    actor.getAbilities().invulnerable=true;actor.onUpdateAbilities();actor.setHealth(20);
                    if(key.equals("boss-stage")){
                        sceneLevel.setBlock(center.above(),BossContent.altar(BossKind.FLAME_LORD).defaultBlockState(),2);
                        actor.teleportTo(sceneLevel,x+1.5,y+1,z+.5,165,0);
                    }
                    return 1;
                }
                if(center==null)throw new IllegalStateException("Prepare scene first");
                actor.stopRiding();actor.closeContainer();
                if(key.equals("sabers")){
                    actor.setGameMode(GameType.SURVIVAL);actor.teleportTo(sceneLevel,center.getX()+.5,center.getY()+1,center.getZ()+6.5,150,0);
                }else if(key.equals("force")){
                    var target=center.above(2);
                    for(int dx=-1;dx<=1;dx++)for(int dy=0;dy<=1;dy++)sceneLevel.setBlock(target.offset(dx,dy,0),Blocks.COBBLESTONE.defaultBlockState(),2);
                    actor.teleportTo(sceneLevel,center.getX()+.5,center.getY()+1,center.getZ()+6.5,180,0);
                    actor.lookAt(EntityAnchorArgument.Anchor.EYES,Vec3.atCenterOf(target));
                }else if(key.equals("speeder")){
                    server.getCommands().performPrefixedCommand(actor.createCommandSourceStack(),"lotf force cancel");
                    // Clear only the photo props restored by the previous Force scene.
                    for(int dx=-8;dx<=8;dx++)for(int dz=-8;dz<=8;dz++)for(int dy=1;dy<=10;dy++){
                        var prop=center.offset(dx,dy,dz);
                        if(sceneLevel.getBlockState(prop).is(Blocks.COBBLESTONE))sceneLevel.setBlock(prop,Blocks.AIR.defaultBlockState(),2);
                    }
                    var modules=new ArrayList<SpeederBlueprint.PlacedModule>();
                    for(int x=0;x<5;x++)add(modules,"chassis_light",x,0,1);
                    for(int z:new int[]{0,2}){add(modules,"thruster_vector",0,0,z);add(modules,"armor_plate",2,0,z);add(modules,"lamp_module",4,0,z);}
                    add(modules,"engine_standard",0,1,1);add(modules,"battery_small",1,1,1);add(modules,"seat_pilot",2,1,1);add(modules,"body_cowling",4,1,1);
                    var design=SpeederBlueprint.blank(UUID.randomUUID(),actor.getUUID()).withModules(modules).withColors(0xb9bebc,0x9a3f2b).withColorZone(2,0xd4ad68);
                    var at=Vec3.atCenterOf(center.above());var vehicle=new SpeederEntity(SpeederContent.VEHICLE.get(),sceneLevel);
                    vehicle.initialize(VehicleState.create(UUID.randomUUID(),actor.getUUID(),design,new VehicleState.Pose(sceneLevel.dimension().location(),at.x,at.y,at.z),100));
                    sceneLevel.addFreshEntity(vehicle);actor.setGameMode(GameType.SPECTATOR);
                    actor.teleportTo(sceneLevel,center.getX()+2.4,center.getY()+1.4,center.getZ()+2.4,135,28);
                }else if(key.equals("workshop")){
                    server.getCommands().performPrefixedCommand(actor.createCommandSourceStack(),"lotf force cancel");actor.setGameMode(GameType.SURVIVAL);
                    sceneLevel.setBlock(center.above(),com.legacyoftheforce.lightsaber.SaberContent.WORKSHOP.get().defaultBlockState(),2);
                    actor.teleportTo(sceneLevel,center.getX()+.5,center.getY()+1,center.getZ()+3,180,8);
                }else if(key.equals("boss")){
                    actor.setGameMode(GameType.SURVIVAL);
                    if(!BossArenaService.forServer(server).challenge(actor,center.above(),BossKind.FLAME_LORD))throw new IllegalStateException("Native boss challenge refused");
                    actor.lookAt(EntityAnchorArgument.Anchor.EYES,Vec3.atCenterOf(center.north(3).above(2)));
                    for(var boss:sceneLevel.getEntitiesOfClass(IlumBossEntity.class,actor.getBoundingBox().inflate(15)))boss.setNoAi(true);
                }else if(!key.equals("progression"))throw new IllegalArgumentException("Unknown photo scene");
                actor.sendSystemMessage(Component.literal("LOTF_WEB_CAPTURE_"+key+" "+center.getX()+" "+(center.getY()+1)+" "+center.getZ()));
                return 1;
            })));
    }
    private static void add(List<SpeederBlueprint.PlacedModule> modules,String name,int x,int y,int z){modules.add(new SpeederBlueprint.PlacedModule(ResourceLocation.fromNamespaceAndPath("legacyoftheforce",name),new SpeederBlueprint.Cell(x,y,z),0));}
    private WebShowcaseScenes(){}
}
