package com.legacyoftheforce.content;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
/** A force-operated redstone input. It never contains or rewards a block/item. */
public final class KineticReceiverBlock extends Block {
    public static final MapCodec<KineticReceiverBlock> CODEC=simpleCodec(KineticReceiverBlock::new);
    public KineticReceiverBlock(Properties properties){super(properties);registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.POWERED,false));}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(BlockStateProperties.POWERED);}
    @Override protected boolean isSignalSource(BlockState state){return true;}
    @Override protected int getSignal(BlockState state,BlockGetter world,BlockPos pos,Direction direction){return state.getValue(BlockStateProperties.POWERED)?15:0;}
    @Override protected int getDirectSignal(BlockState state,BlockGetter world,BlockPos pos,Direction direction){return getSignal(state,world,pos,direction);}
    static boolean loadedWeight(Level level,BlockPos pos){var above=pos.above();var state=level.getBlockState(above);return !state.hasBlockEntity()&&level.getFluidState(above).isEmpty()&&state.isCollisionShapeFullBlock(level,above);}
    static void activate(ServerLevel level,BlockPos pos){var state=level.getBlockState(pos);if(state.is(KineticContent.RECEIVER.get())&&!state.getValue(BlockStateProperties.POWERED)&&loadedWeight(level,pos)){level.setBlock(pos,state.setValue(BlockStateProperties.POWERED,true),3);level.updateNeighborsAt(pos,state.getBlock());level.scheduleTick(pos,state.getBlock(),20);}}
    private void verify(BlockState state,ServerLevel level,BlockPos pos){if(!state.getValue(BlockStateProperties.POWERED))return;if(!loadedWeight(level,pos)){level.setBlock(pos,state.setValue(BlockStateProperties.POWERED,false),3);level.updateNeighborsAt(pos,this);}else level.scheduleTick(pos,this,20);}
    @Override protected void tick(BlockState state,ServerLevel level,BlockPos pos,RandomSource random){verify(state,level,pos);}
    @Override protected void neighborChanged(BlockState state,Level level,BlockPos pos,Block neighbor,BlockPos source,boolean moving){if(level instanceof ServerLevel server&&state.getValue(BlockStateProperties.POWERED)&&!loadedWeight(level,pos))verify(state,server,pos);}
}
