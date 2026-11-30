package com.legacyoftheforce.speeder;

import com.legacyoftheforce.core.operation.*;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.*;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Observations only: all edits must arrive through production menus and packets. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class GaragePresentationValidation {
    private static final Map<UUID,CompoundTag> BEFORE=new HashMap<>();
    @SubscribeEvent public static void commands(RegisterCommandsEvent event) {
        if(!Boolean.getBoolean("lotf.validation.adventureSaberWorkshop"))return;
        event.getDispatcher().register(Commands.literal("lotf_garage_presentation_test").then(Commands.argument("phase",StringArgumentType.word()).executes(ctx->{
            var actor=ctx.getSource().getPlayerOrException();
            try {
            if(!com.legacyoftheforce.content.AdventureRoute.NAMES.contains(actor.getGameProfile().getName())||actor.hasPermissions(2)||actor.connection.getConnection().isMemoryConnection()
                    ||!(actor.containerMenu instanceof SpeederGarageMenu menu)||!menu.stillValid(actor))throw new IllegalStateException("Native non-OP garage actor required");
            var root=actor.server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
            if(!root.getParent().getFileName().toString().startsWith("run-adventure-")||!java.nio.file.Files.exists(root.resolve("validation/adventure-saberrecover-server.nbt")))throw new IllegalStateException("Completed recovery copy required");
            var phase=StringArgumentType.getString(ctx,"phase");var barrier=new VerifiedPlayerSaveBarrier();
            if(phase.equals("before")){
                if(BEFORE.putIfAbsent(actor.getUUID(),barrier.persist(actor))!=null)throw new IllegalStateException("Duplicate garage baseline");
            }else if(phase.equals("after")){
                var before=BEFORE.remove(actor.getUUID());if(before==null)throw new IllegalStateException("Missing garage baseline");
                // Read before persisting again: the menu save itself must already be durable.
                var saved=barrier.read(actor);var live=actor.saveWithoutId(new CompoundTag());
                if(!saved.getList("Inventory",Tag.TAG_COMPOUND).equals(live.getList("Inventory",Tag.TAG_COMPOUND)))throw new IllegalStateException("Production menu did not durably save the edited plan");
                var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putLong("pid",ProcessHandle.current().pid());proof.putUUID("owner",actor.getUUID());
                proof.put("before",before);proof.put("after",saved);proof.put("live",live);proof.putString("draftName",menu.draftName());
                actor.server.saveEverything(true,true,true);
                AtomicNbtFile.write(root.resolve("validation/garage-"+actor.getUUID()+".nbt"),proof,4194304);
            }else throw new IllegalStateException("Unknown garage observation");
            actor.sendSystemMessage(net.minecraft.network.chat.Component.literal("LOTF_GARAGE_"+phase.toUpperCase(Locale.ROOT)));return 1;
            }catch(Exception failure){
                com.legacyoftheforce.LegacyOfTheForce.LOGGER.error("GARAGE_PRESENTATION_FAILED",failure);
                actor.sendSystemMessage(net.minecraft.network.chat.Component.literal("LOTF_GARAGE_FAILED"));return 0;
            }
        })));
    }
}
