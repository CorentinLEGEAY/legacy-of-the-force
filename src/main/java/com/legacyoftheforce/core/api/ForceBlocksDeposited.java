package com.legacyoftheforce.core.api;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
/** Notification of a closed real deposit, never emitted for selection, rollback or recovery. */
public final class ForceBlocksDeposited extends net.neoforged.bus.api.Event {
    public final UUID actor,operation;public final ResourceKey<Level> dimension;public final List<BlockPos> positions;
    public ForceBlocksDeposited(UUID actor,UUID operation,ResourceKey<Level> dimension,List<BlockPos> positions){this.actor=Objects.requireNonNull(actor);this.operation=Objects.requireNonNull(operation);this.dimension=Objects.requireNonNull(dimension);if(positions.isEmpty()||positions.size()>32||new HashSet<>(positions).size()!=positions.size())throw new IllegalArgumentException("Invalid deposited block budget");this.positions=positions.stream().map(BlockPos::immutable).toList();}
}
