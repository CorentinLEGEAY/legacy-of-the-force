package com.legacyoftheforce.speeder;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
/** Uses the existing paid native recharge; never manufactures charge or takes custody of cargo. */
public final class SpeederChargerBlock extends Block {
    public static final MapCodec<SpeederChargerBlock> CODEC=simpleCodec(SpeederChargerBlock::new);
    public SpeederChargerBlock(Properties properties){super(properties);}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(player instanceof ServerPlayer actor){
            var protection=new com.legacyoftheforce.core.security.VanillaProtectedWorldService();
            if(!actor.canInteractWithBlock(pos,0)||!com.legacyoftheforce.core.api.PlayerInventoryHooks.ready(actor)||!protection.mayUseContainer(actor,actor.serverLevel(),pos))return InteractionResult.FAIL;
            if(actor.getCooldowns().isOnCooldown(SpeederContent.CHARGER_ITEM.get()))return InteractionResult.CONSUME;actor.getCooldowns().addCooldown(SpeederContent.CHARGER_ITEM.get(),Math.max(10,SpeederConfig.RECHARGE_INTERVAL.get()));
            var report=GarageDiagnostics.inspect(actor,pos,null,protection);
            if(report.status()!=GarageDiagnostics.Status.READY){actor.displayClientMessage(Component.translatable("speeder.legacyoftheforce.diagnostic_"+report.status().name().toLowerCase(java.util.Locale.ROOT)),true);return InteractionResult.CONSUME;}
            var result=SpeederAssemblyLifecycle.recharge(actor,pos,report.vehicle());actor.displayClientMessage(Component.translatable("speeder.legacyoftheforce.recharge_"+result.name().toLowerCase(java.util.Locale.ROOT)),true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
