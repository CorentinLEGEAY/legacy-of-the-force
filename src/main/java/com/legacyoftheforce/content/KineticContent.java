package com.legacyoftheforce.content;
import java.util.function.Supplier;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.*;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.legacyoftheforce.core.api.ForceBlocksDeposited;
/** Craftable force puzzle component with native redstone output and no cross-module internals. */
public final class KineticContent {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks("legacyoftheforce");
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems("legacyoftheforce");
    public static final Supplier<KineticReceiverBlock> RECEIVER=BLOCKS.register("kinetic_receiver",()->new KineticReceiverBlock(BlockBehaviour.Properties.of().strength(3).requiresCorrectToolForDrops().noOcclusion()));
    public static final Supplier<BlockItem> RECEIVER_ITEM=ITEMS.register("kinetic_receiver",()->new BlockItem(RECEIVER.get(),new Item.Properties()));
    public static void register(IEventBus bus){BLOCKS.register(bus);ITEMS.register(bus);bus.addListener((net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent event)->{if(event.getTabKey().equals(CreativeModeTabs.REDSTONE_BLOCKS))event.accept(RECEIVER_ITEM.get());});net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(new KineticContent());}
    @SubscribeEvent public void deposited(ForceBlocksDeposited event){
        var server=net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();if(server==null||!server.isSameThread())return;var actor=server.getPlayerList().getPlayer(event.actor);
        if(actor==null||!actor.isAlive()||actor.isFakePlayer()||actor.isSpectator()||actor.hasDisconnected()||!actor.serverLevel().dimension().equals(event.dimension))return;
        var level=actor.serverLevel();var protection=new com.legacyoftheforce.core.security.VanillaProtectedWorldService();
        for(var deposited:event.positions){var pos=deposited.below();if(level.hasChunkAt(pos)&&level.getBlockState(pos).is(RECEIVER.get())&&protection.mayUseContainer(actor,level,pos))KineticReceiverBlock.activate(level,pos);}
    }
    private KineticContent(){}
}
