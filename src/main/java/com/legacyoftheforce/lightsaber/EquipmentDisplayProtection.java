package com.legacyoftheforce.lightsaber;

import com.legacyoftheforce.core.api.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** Empty before dismantling; unknown formats remain opaque and immovable. */
public final class EquipmentDisplayProtection implements ProtectionPolicy {
    private static boolean occupied(net.minecraft.world.level.block.entity.BlockEntity entity){
        return entity instanceof EquipmentDisplayEntity display&&(!display.known()||!display.isEmpty()||SaberStorageTransactions.blocked(display));
    }
    @SubscribeEvent public void breaking(BlockEvent.BreakEvent event){
        if(occupied(event.getLevel().getBlockEntity(event.getPos()))){event.setCanceled(true);event.getPlayer().displayClientMessage(net.minecraft.network.chat.Component.translatable("display.legacyoftheforce.empty_first"),true);}
    }
    @SubscribeEvent public void explosion(ExplosionEvent.Detonate event){event.getAffectedBlocks().removeIf(pos->occupied(event.getLevel().getBlockEntity(pos)));}
    @Override public boolean allows(ServerPlayer actor,ServerLevel level,BlockPos pos,ModificationKind kind){return !occupied(level.getBlockEntity(pos));}
    @Override public boolean allowsEntity(ServerPlayer actor,net.minecraft.world.entity.Entity target,BlockPos pos){return true;}
    @Override public boolean allowsArrival(ServerPlayer actor,ServerLevel destination,BlockPos pos){return true;}
    @Override public boolean allowsContainer(ServerPlayer actor,ServerLevel level,BlockPos pos){
        return !(level.getBlockEntity(pos) instanceof EquipmentDisplayEntity display)||display.known()&&!SaberStorageTransactions.blocked(display);
    }
}
