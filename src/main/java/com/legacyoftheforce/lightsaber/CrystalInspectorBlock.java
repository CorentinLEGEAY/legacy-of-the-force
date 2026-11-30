package com.legacyoftheforce.lightsaber;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
/** Read-only examination, with no deposited stack or duplicate ownership in the block. */
public final class CrystalInspectorBlock extends Block {
    public static final MapCodec<CrystalInspectorBlock> CODEC=simpleCodec(CrystalInspectorBlock::new);
    public CrystalInspectorBlock(Properties properties){super(properties);}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
        if(!stack.is(SaberContent.KYBER.get())&&!stack.is(SaberContent.SABER.get()))return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if(player instanceof ServerPlayer actor&&permitted(actor,pos)){
            if(actor.getCooldowns().isOnCooldown(SaberContent.INSPECTOR_ITEM.get()))return ItemInteractionResult.CONSUME;actor.getCooldowns().addCooldown(SaberContent.INSPECTOR_ITEM.get(),20);
            var crystal=stack.is(SaberContent.KYBER.get())?stack.get(SaberContent.KYBER_DATA.get()):java.util.Optional.ofNullable(stack.get(SaberContent.ASSEMBLY.get())).filter(SaberData::supported).flatMap(SaberData::crystal).orElse(null);
            if(crystal==null||crystal.state().isEmpty())actor.displayClientMessage(Component.translatable("crystal.legacyoftheforce.inspector_invalid"),true);
            else{actor.sendSystemMessage(Component.translatable("crystal.legacyoftheforce.inspector_heading"));var lines=new java.util.ArrayList<Component>();KyberItem.describe(crystal,lines);lines.forEach(actor::sendSystemMessage);}
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }
    private static boolean permitted(ServerPlayer actor,BlockPos pos){return actor.canInteractWithBlock(pos,0)&&com.legacyoftheforce.core.api.PlayerInventoryHooks.ready(actor)&&new com.legacyoftheforce.core.security.VanillaProtectedWorldService().mayUseContainer(actor,actor.serverLevel(),pos);}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){if(player instanceof ServerPlayer actor&&permitted(actor,pos))actor.displayClientMessage(Component.translatable("crystal.legacyoftheforce.inspector_hint"),true);return InteractionResult.sidedSuccess(level.isClientSide());}
}
