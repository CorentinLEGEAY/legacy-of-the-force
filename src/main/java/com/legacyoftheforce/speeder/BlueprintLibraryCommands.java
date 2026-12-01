package com.legacyoftheforce.speeder;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** Chat is the library view; mutations always resolve the owner's current server data. */
public final class BlueprintLibraryCommands {
    private final Map<UUID, Long> next = new HashMap<>();
    private final Map<UUID, Confirmation> confirmations = new HashMap<>();
    private record Confirmation(UUID id, SpeederBlueprint expected, long until) {}

    @SubscribeEvent public void commands(RegisterCommandsEvent event) {
        var plans = Commands.literal("plans").executes(context -> show(context.getSource().getPlayerOrException(), 1))
                .then(Commands.literal("list").executes(context -> show(context.getSource().getPlayerOrException(), 1))
                        .then(Commands.argument("page", IntegerArgumentType.integer(1, 8)).executes(context -> show(context.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(context, "page")))))
                .then(Commands.literal("save").executes(context -> {
                    var actor = context.getSource().getPlayerOrException();
                    return rate(actor) ? result(actor, BlueprintLibraryService.archive(actor)) : 0;
                }))
                .then(Commands.literal("load").then(Commands.argument("id", UuidArgument.uuid()).executes(context -> {
                    var actor = context.getSource().getPlayerOrException();
                    return rate(actor) ? result(actor, BlueprintLibraryService.load(actor, UuidArgument.getUuid(context, "id"))) : 0;
                })))
                .then(Commands.literal("forget").then(Commands.argument("id", UuidArgument.uuid())
                        .executes(context -> forget(context.getSource().getPlayerOrException(), UuidArgument.getUuid(context, "id"), false))
                        .then(Commands.literal("confirm").executes(context -> forget(context.getSource().getPlayerOrException(), UuidArgument.getUuid(context, "id"), true)))));
        event.getDispatcher().register(Commands.literal("lotf").then(Commands.literal("speeder").then(plans)));
    }
    private boolean rate(ServerPlayer actor) {
        if (!BlueprintLibraryService.ready(actor)) { result(actor, BlueprintLibraryService.Result.UNAVAILABLE); return false; }
        long now = actor.server.overworld().getGameTime();
        if (now < next.getOrDefault(actor.getUUID(), Long.MIN_VALUE)) {
            actor.sendSystemMessage(Component.translatable("library.legacyoftheforce.cooldown")); return false;
        }
        next.put(actor.getUUID(), now + SpeederConfig.LIBRARY_INTERVAL.get());
        confirmations.entrySet().removeIf(entry -> now > entry.getValue().until());
        return true;
    }
    private int show(ServerPlayer actor, int page) { return rate(actor) ? list(actor, page) : 0; }
    static int list(ServerPlayer actor, int page) {
        if (!BlueprintLibraryService.ready(actor)) return result(actor, BlueprintLibraryService.Result.UNAVAILABLE);
        var data = BlueprintLibraryService.data(actor);
        if (!data.supported()) return result(actor, BlueprintLibraryService.Result.UNAVAILABLE);
        var plans = data.plans(); int pages = Math.max(1, (plans.size() + 7) / 8); page = Math.clamp(page, 1, pages);
        actor.sendSystemMessage(Component.translatable("library.legacyoftheforce.header", data.size(), SpeederConfig.SAVED_BLUEPRINTS.get(), page, pages));
        if (plans.isEmpty()) actor.sendSystemMessage(Component.translatable("library.legacyoftheforce.empty"));
        for (int index = (page - 1) * 8; index < Math.min(page * 8, plans.size()); index++) {
            var plan = plans.get(index).plan().orElseThrow();
            actor.sendSystemMessage(Component.translatable("library.legacyoftheforce.entry", plan.name(), plan.modules().size())
                    .append(" ").append(link("load_link", "/lotf speeder plans load " + plan.id()))
                    .append(" ").append(link("forget_link", "/lotf speeder plans forget " + plan.id())));
        }
        actor.sendSystemMessage(Component.translatable("library.legacyoftheforce.help"));
        if (page > 1) actor.sendSystemMessage(link("previous", "/lotf speeder plans list " + (page - 1)));
        if (page < pages) actor.sendSystemMessage(link("next", "/lotf speeder plans list " + (page + 1)));
        return 1;
    }
    private int forget(ServerPlayer actor, UUID id, boolean confirmed) {
        if (!rate(actor)) return 0;
        var data = BlueprintLibraryService.data(actor); var plan = data.find(id);
        if (!data.supported()) return result(actor, BlueprintLibraryService.Result.UNAVAILABLE);
        if (plan.isEmpty()) return result(actor, BlueprintLibraryService.Result.CHANGED);
        long now = actor.server.overworld().getGameTime();
        if (!confirmed) {
            long window = Math.max(SpeederConfig.LIBRARY_CONFIRMATION.get(), 2L * SpeederConfig.LIBRARY_INTERVAL.get());
            confirmations.put(actor.getUUID(), new Confirmation(id, plan.get(), now + window));
            actor.sendSystemMessage(Component.translatable("library.legacyoftheforce.confirm", plan.get().plan().orElseThrow().name())
                    .append(" ").append(link("confirm_link", "/lotf speeder plans forget " + id + " confirm")));
            return 1;
        }
        var pending = confirmations.remove(actor.getUUID());
        if (pending == null || !pending.id().equals(id) || now > pending.until() || !pending.expected().equals(plan.get()))
            return result(actor, BlueprintLibraryService.Result.CHANGED);
        return result(actor, BlueprintLibraryService.forget(actor, id, pending.expected()));
    }
    private static Component link(String key, String command) {
        return Component.translatable("library.legacyoftheforce." + key).withStyle(style -> style.withColor(0x82dbea)
                .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, command)));
    }
    private static int result(ServerPlayer actor, BlueprintLibraryService.Result result) {
        actor.sendSystemMessage(Component.translatable("library.legacyoftheforce." + result.name().toLowerCase(Locale.ROOT)));
        return result == BlueprintLibraryService.Result.SAVED || result == BlueprintLibraryService.Result.LOADED || result == BlueprintLibraryService.Result.FORGOTTEN ? 1 : 0;
    }
    private void clear(UUID actor) { next.remove(actor); confirmations.remove(actor); }
    @SubscribeEvent public void logout(PlayerEvent.PlayerLoggedOutEvent event) { clear(event.getEntity().getUUID()); }
    @SubscribeEvent public void dimension(PlayerEvent.PlayerChangedDimensionEvent event) { confirmations.remove(event.getEntity().getUUID()); }
    @SubscribeEvent public void clone(PlayerEvent.Clone event) { confirmations.remove(event.getEntity().getUUID()); }
    @SubscribeEvent public void stopped(ServerStoppedEvent event) { next.clear(); confirmations.clear(); }
}
