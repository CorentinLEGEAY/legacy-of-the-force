package com.legacyoftheforce.core.diagnostics;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.api.RuntimeDiagnostics;
import com.legacyoftheforce.core.config.ServerConfig;
import java.util.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** Administrator-only, on-demand snapshots. No tick logger, writer, or gameplay action. */
public final class DiagnosticCommands {
    private final Map<UUID, Long> next = new HashMap<>();
    private static final UUID CONSOLE = new UUID(0, 0);

    @SubscribeEvent public void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("lotf").then(Commands.literal("diagnostics")
                .requires(source -> source.hasPermission(2)).executes(context -> show(context.getSource(), false))
                .then(Commands.literal("log").executes(context -> show(context.getSource(), true)))));
    }
    private int show(CommandSourceStack source, boolean log) {
        var server = source.getServer();
        if (!server.isSameThread()) return 0;
        UUID actor = source.getEntity() instanceof ServerPlayer player ? player.getUUID() : CONSOLE;
        long now = server.overworld().getGameTime();
        if (now < next.getOrDefault(actor, Long.MIN_VALUE)) {
            source.sendFailure(Component.translatable("diagnostics.legacyoftheforce.cooldown")); return 0;
        }
        next.put(actor, now + ServerConfig.DIAGNOSTIC_INTERVAL.get());
        var snapshot = RuntimeDiagnostics.snapshot(server);
        source.sendSuccess(() -> Component.translatable("diagnostics.legacyoftheforce.header"), false);
        int shown = 0;
        for (var entry : snapshot.values().entrySet()) {
            if (shown++ >= 32) break;
            String value = entry.getKey().endsWith("_ns") ? String.format(Locale.ROOT, "%.3f", entry.getValue() / 1_000_000d) : Long.toString(entry.getValue());
            source.sendSuccess(() -> Component.translatable("diagnostics.legacyoftheforce.entry",
                    Component.translatable("diagnostics.legacyoftheforce." + entry.getKey()), value), false);
        }
        if (snapshot.values().size() > 32)
            source.sendSuccess(() -> Component.translatable("diagnostics.legacyoftheforce.more", snapshot.values().size() - 32), false);
        for (String id : snapshot.unavailable()) source.sendFailure(Component.translatable("diagnostics.legacyoftheforce.unavailable", id));
        if (log) LegacyOfTheForce.LOGGER.info("Runtime diagnostics: {} ; unavailable={}", snapshot.values(), snapshot.unavailable());
        return snapshot.unavailable().isEmpty() ? 1 : 0;
    }
    @SubscribeEvent public void stopped(ServerStoppedEvent event) { next.clear(); }
    @SubscribeEvent public void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        next.remove(event.getEntity().getUUID());
    }
}
