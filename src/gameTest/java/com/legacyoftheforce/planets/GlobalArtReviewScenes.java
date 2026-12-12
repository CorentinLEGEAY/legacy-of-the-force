package com.legacyoftheforce.planets;

import com.google.gson.*;
import com.legacyoftheforce.bosses.BossKind;
import com.legacyoftheforce.quests.*;
import com.legacyoftheforce.speeder.GlobalSpeederArtFixture;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.nio.file.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** OP-only staged costume/bodywork review. No claims of combat or paid crafting. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class GlobalArtReviewScenes {
    private static boolean prepared;
    private static final BlockPos STAGE=new BlockPos(1000,120,1000);
    @SubscribeEvent public static void register(RegisterCommandsEvent event){
        event.getDispatcher().register(Commands.literal("lotf_global_check").requires(s->s.hasPermission(4)).executes(ctx->{
            var server=ctx.getSource().getServer();var directory=server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).toAbsolutePath().normalize();
            if(!Boolean.getBoolean("lotf.validation.globalArt")||!directory.getParent().getFileName().toString().matches("run-global-rg[a-z0-9]+"))throw new IllegalStateException("Isolated review world required");
            for(var size:List.of("starter","small","medium","large"))GlobalSpeederArtFixture.create(server.overworld(),new UUID(1,1),STAGE.above(),size);
            server.sendSystemMessage(Component.literal("LOTF_GLOBAL_PROTOTYPES_VALID 4"));return 1;
        }));
        event.getDispatcher().register(Commands.literal("lotf_global_art").requires(s->s.hasPermission(4))
                .then(Commands.argument("category",StringArgumentType.word()).then(Commands.argument("key",StringArgumentType.word())
                .then(Commands.argument("view",StringArgumentType.word()).executes(ctx->{
                    var server=ctx.getSource().getServer();
                    var directory=server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).toAbsolutePath().normalize();
                    if(!Boolean.getBoolean("lotf.validation.globalArt")||!directory.getParent().getFileName().toString().matches("run-global-rg[a-z0-9]+"))throw new IllegalStateException("Isolated global review world required");
                    var actor=server.getPlayerList().getPlayerByName("FinalOne");if(actor==null)throw new IllegalStateException("Native actor absent");
                    var level=server.overworld();String category=StringArgumentType.getString(ctx,"category"),key=StringArgumentType.getString(ctx,"key"),view=StringArgumentType.getString(ctx,"view");
                    if(!List.of("front","rear","quarter","side","scale2","scale3").contains(view))throw new IllegalArgumentException("Unknown camera");
                    if(!prepared){
                        for(int x=-9;x<=9;x++)for(int z=-9;z<=9;z++){
                            for(int y=1;y<=10;y++)level.setBlock(STAGE.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);
                            level.setBlock(STAGE.offset(x,0,z),(Math.floorMod(x+z,2)==0?Blocks.SMOOTH_STONE:Blocks.POLISHED_ANDESITE).defaultBlockState(),2);
                        }
                        prepared=true;
                    }
                    actor.stopRiding();actor.closeContainer();
                    for(var entity:level.getEntitiesOfClass(Entity.class,new AABB(STAGE).inflate(20),e->e.getTags().contains("lotf_global_art_actor")))entity.discard();
                    level.setBlock(STAGE.above(),Blocks.AIR.defaultBlockState(),2);level.setDayTime(6000);level.setWeatherParameters(12000,0,false,false);
                    Entity subject=null;
                    if(category.equals("boss")){
                        var kind=Arrays.stream(BossKind.values()).filter(k->k.path.equals(key)).findFirst().orElseThrow();
                        subject=BuiltInRegistries.ENTITY_TYPE.get(kind.id()).create(level);
                    }else if(category.equals("person")){
                        subject=QuestContent.people().get(AdventureRole.valueOf(key.toUpperCase(Locale.ROOT))).get().create(level);
                    }else if(category.equals("speeder")){
                        subject=GlobalSpeederArtFixture.create(level,actor.getUUID(),STAGE.above(),key);
                    }else if(category.equals("ui")){
                        if(key.equals("workshop"))level.setBlock(STAGE.above(),com.legacyoftheforce.lightsaber.SaberContent.WORKSHOP.get().defaultBlockState(),2);
                        else if(List.of("garage","models","garage_courier","garage_duo","garage_cargo").contains(key))level.setBlock(STAGE.above(),com.legacyoftheforce.speeder.SpeederContent.GARAGE.get().defaultBlockState(),2);
                        else if(!List.of("profile","journal").contains(key))throw new IllegalArgumentException("Unknown UI");
                    }else throw new IllegalArgumentException("Unknown category");
                    if(subject!=null){
                        subject.moveTo(STAGE.getX()+.5,STAGE.getY()+1,STAGE.getZ()+.5,180,0);subject.addTag("lotf_global_art_actor");subject.setInvulnerable(true);
                        if(subject instanceof Mob mob){mob.setNoAi(true);mob.setPersistenceRequired();mob.yBodyRot=180;mob.setYHeadRot(180);}
                        level.addFreshEntity(subject);
                    }
                    actor.setGameMode(category.equals("ui")?GameType.SURVIVAL:GameType.SPECTATOR);
                    double dx=view.equals("quarter")?3.5:view.equals("side")?5:0,dz=view.equals("rear")?5:view.equals("side")?0:-4.8;
                    if(category.equals("ui")){dx=0;dz=-3;actor.getAbilities().invulnerable=true;actor.onUpdateAbilities();}
                    // Quarter views must show the deck outline as well as the undercarriage.
                    double eyeBase=category.equals("ui")?STAGE.getY()+1.0:category.equals("speeder")?(view.equals("quarter")?121.4:120.3):120.8;
                    double cameraX=STAGE.getX()+.5+dx,cameraZ=STAGE.getZ()+.5+dz;
                    TravelLifecycle.permit(actor,()->actor.teleportTo(level,cameraX,eyeBase,cameraZ,0,0));
                    actor.setDeltaMovement(Vec3.ZERO);actor.fallDistance=0;
                    if(category.equals("ui"))actor.setOnGround(true);
                    actor.lookAt(EntityAnchorArgument.Anchor.EYES,new Vec3(STAGE.getX()+.5,category.equals("speeder")?121.4:122.05,STAGE.getZ()+.5));
                    String scene=category+"_"+key+"_"+view;
                    var proof=new JsonObject();proof.addProperty("scene",scene);proof.addProperty("scope","Staged native art review; frozen subjects and demo vehicles, not paid crafting or combat");
                    proof.addProperty("serverPid",ProcessHandle.current().pid());proof.addProperty("dimension",level.dimension().location().toString());
                    proof.addProperty("cameraX",actor.getX());proof.addProperty("cameraY",actor.getY());proof.addProperty("cameraZ",actor.getZ());
                    if(subject!=null){proof.addProperty("entityType",BuiltInRegistries.ENTITY_TYPE.getKey(subject.getType()).toString());proof.addProperty("subject",subject.getUUID().toString());}
                    try{var out=directory.resolve("validation/global-art/session-"+ProcessHandle.current().pid());Files.createDirectories(out);Files.writeString(out.resolve(scene+".json"),new GsonBuilder().setPrettyPrinting().create().toJson(proof),StandardOpenOption.CREATE_NEW);}catch(java.io.IOException error){throw new IllegalStateException(error);}
                    actor.sendSystemMessage(Component.literal("LOTF_GLOBAL_ART "+scene+" "+STAGE.getX()+" "+(STAGE.getY()+1)+" "+STAGE.getZ()));
                    return 1;
                })))));
    }
}
