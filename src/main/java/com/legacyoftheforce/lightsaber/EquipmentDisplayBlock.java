package com.legacyoftheforce.lightsaber;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

public final class EquipmentDisplayBlock extends ChestBlock {
    public static final MapCodec<EquipmentDisplayBlock> CODEC=simpleCodec(EquipmentDisplayBlock::new);
    public EquipmentDisplayBlock(Properties properties){super(properties,()->SaberContent.DISPLAY_ENTITY.get());}
    @Override public MapCodec<? extends ChestBlock> codec(){return CODEC;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new EquipmentDisplayEntity(pos,state);}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override protected VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context){return Block.box(1,0,1,15,12,15);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext context){
        return defaultBlockState().setValue(FACING,context.getHorizontalDirection().getOpposite()).setValue(TYPE,ChestType.SINGLE)
                .setValue(WATERLOGGED,context.getLevel().getFluidState(context.getClickedPos()).getType()==Fluids.WATER);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(player instanceof ServerPlayer actor){
            if(!(level.getBlockEntity(pos) instanceof EquipmentDisplayEntity display)||!display.known()
                    ||!actor.canInteractWithBlock(pos,0)||!com.legacyoftheforce.core.api.PlayerInventoryHooks.ready(actor)
                    ||!new com.legacyoftheforce.core.security.VanillaProtectedWorldService().mayUseContainer(actor,actor.serverLevel(),pos)){
                actor.displayClientMessage(Component.translatable("display.legacyoftheforce.unavailable"),true);return InteractionResult.FAIL;
            }
            if(actor.isShiftKeyDown()){
                var stack=display.presentation();var crystal=stack.is(SaberContent.KYBER.get())?stack.get(SaberContent.KYBER_DATA.get()):java.util.Optional.ofNullable(stack.get(SaberContent.ASSEMBLY.get())).filter(SaberData::supported).flatMap(SaberData::crystal).orElse(null);
                if(crystal!=null&&crystal.state().isPresent()){var lines=new java.util.ArrayList<Component>();KyberItem.describe(crystal,lines);lines.forEach(actor::sendSystemMessage);}
                else actor.displayClientMessage(Component.translatable("display.legacyoftheforce.hint"),true);
                return InteractionResult.CONSUME;
            }
            actor.displayClientMessage(Component.translatable("display.legacyoftheforce.hint"),true);
        }
        return super.useWithoutItem(state,level,pos,player,hit);
    }
    @Override public boolean canEntityDestroy(BlockState state,BlockGetter level,BlockPos pos,Entity entity){
        return level.getBlockEntity(pos) instanceof EquipmentDisplayEntity display&&display.known()&&display.isEmpty()&&!SaberStorageTransactions.blocked(display);
    }
}
