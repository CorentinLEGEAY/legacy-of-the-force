package com.legacyoftheforce.rpg;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class ProgressCommands {
    public void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("lotf")
                .then(Commands.literal("profile").then(Commands.literal("menu").executes(context->{
                    SkillMenu.open(context.getSource().getPlayerOrException(),true);return 1;
                })).executes(context -> {
                    var player = context.getSource().getPlayerOrException();
                    var snapshot = player.getData(ProgressAttachments.PLAYER_PROGRESS).snapshot();
                    ProgressEvents.sync(player);
                    var band = com.legacyoftheforce.core.api.AlignmentBand.of(snapshot.alignmentTenths(),
                            com.legacyoftheforce.core.api.AlignmentThresholds.fromList(
                                    com.legacyoftheforce.core.config.ServerConfig.ALIGNMENT_THRESHOLDS.get()));
                    context.getSource().sendSuccess(() -> Component.translatable("command.legacyoftheforce.profile",
                            snapshot.level(), snapshot.xpInLevel(), snapshot.forceEnergy(),
                            snapshot.maxForceEnergy(), snapshot.alignmentTenths() / 10.0), false);
                    context.getSource().sendSuccess(() -> Component.translatable("command.legacyoftheforce.orientation",
                            Component.translatable("alignment.legacyoftheforce." + band.name().toLowerCase(java.util.Locale.ROOT))), false);
                    return 1;
                }))
                .then(Commands.literal("debug").requires(source -> source.hasPermission(2))
                        .then(Commands.literal("add_xp")
                                .then(Commands.argument("amount", LongArgumentType.longArg(1, 1_000_000)).executes(context -> {
                                    var player = context.getSource().getPlayerOrException();
                                    var id = java.util.UUID.randomUUID();
                                    var result = RewardLifecycle.award(player, id, progress -> progress.award(
                                            id, LongArgumentType.getLong(context, "amount"), 0,
                                            CombatRewards.configuredRules()));
                                    ProgressEvents.sync(player);
                                    return result.accepted() ? 1 : 0;
                                })))
                        .then(Commands.literal("spend_energy")
                                .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.001, 1_000_000))
                                        .executes(context -> {
                                            var player = context.getSource().getPlayerOrException();
                                            var progress = player.getData(ProgressAttachments.PLAYER_PROGRESS);
                                            boolean spent = progress.trySpendEnergy(DoubleArgumentType.getDouble(context, "amount"));
                                            ProgressEvents.sync(player);
                                            context.getSource().sendSuccess(() -> Component.translatable(spent
                                                    ? "command.legacyoftheforce.energy_spent"
                                                    : "command.legacyoftheforce.energy_refused"), false);
                                            return spent ? 1 : 0;
                                        })))));
    }
}
