package com.legacyoftheforce.lightsaber;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.operation.VerifiedPlayerSaveBarrier;
import com.legacyoftheforce.core.security.VanillaProtectedWorldService;
import com.legacyoftheforce.lightsaber.mixin.EnderStorageAccessor;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.io.IOException;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** All Ender items and the personal menu are owned by one native player file. */
public final class RareEnderStorage {
    private static final Map<ServerPlayer,Boolean> CLICKS=new IdentityHashMap<>();
    private static final Map<ServerPlayer,Long> NEXT=new IdentityHashMap<>();
    static boolean busy(ServerPlayer actor){return CLICKS.containsKey(actor);}
    private static void checkpoint(ServerPlayer actor,UUID operation,com.legacyoftheforce.core.api.RareEnderCheckpoint.Stage stage){net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new com.legacyoftheforce.core.api.RareEnderCheckpoint(stage,actor.getUUID(),operation));}
    static boolean owned(ServerPlayer actor,AbstractContainerMenu menu){return menu.getClass()==ChestMenu.class&&((ChestMenu)menu).getContainer()==actor.getEnderChestInventory()&&menu.slots.stream().allMatch(slot->slot.container==actor.getInventory()||slot.container==actor.getEnderChestInventory());}
    static boolean accessible(ServerPlayer actor,AbstractContainerMenu menu){
        if(!owned(actor,menu)||actor.containerMenu!=menu||!actor.server.isSameThread()||!actor.isAlive()||actor.isFakePlayer()||actor.isSpectator()||actor.hasDisconnected()||!menu.stillValid(actor))return false;
        var block=((EnderStorageAccessor)actor.getEnderChestInventory()).legacyoftheforce$activeChest();
        return block!=null&&block.getLevel()==actor.level()&&actor.serverLevel().hasChunkAt(block.getBlockPos())&&actor.serverLevel().getBlockEntity(block.getBlockPos())==block&&block.stillValid(actor)&&new VanillaProtectedWorldService().mayUseContainer(actor,actor.serverLevel(),block.getBlockPos());
    }
    static ListTag items(ServerPlayer actor){var result=actor.getEnderChestInventory().createTag(actor.registryAccess());SaberStorageImages.validate(result,27);return result;}
    static ListTag fromPlayer(CompoundTag player){if(player.contains("EnderItems")&&!player.contains("EnderItems",Tag.TAG_LIST))throw new IllegalArgumentException("Invalid native Ender inventory");var raw=player.getList("EnderItems",Tag.TAG_COMPOUND);if(player.contains("EnderItems")&&!raw.equals(player.get("EnderItems")))throw new IllegalArgumentException("Invalid native Ender item list");SaberStorageImages.validate(raw,27);return raw;}
    static void apply(ServerPlayer actor,ListTag items){SaberStorageImages.validate(items,27);for(var raw:items){var stack=net.minecraft.world.item.ItemStack.parse(actor.registryAccess(),(CompoundTag)raw).orElseThrow();if(stack.isEmpty()||stack.getCount()>stack.getMaxStackSize())throw new IllegalArgumentException("Invalid Ender stack");}actor.getEnderChestInventory().fromTag(items,actor.registryAccess());}
    private static CompoundTag image(ServerPlayer actor){var result=SaberStorageImages.player(actor);result.put("EnderItems",items(actor));return result;}
    private static void restore(ServerPlayer actor,CompoundTag image){SaberStorageImages.apply(actor,image);apply(actor,image.getList("EnderItems",Tag.TAG_COMPOUND));actor.containerMenu.broadcastFullState();}
    private static Map<CompoundTag,Integer> stock(CompoundTag image){var ender=new CompoundTag();ender.put("items",fromPlayer(image));return SaberStorageImages.stock(image,List.of(ender));}
    private static void unique(ServerPlayer actor,CompoundTag image){var entries=image.getList("Inventory",Tag.TAG_COMPOUND).copy();entries.addAll(SaberMenuState.fromPlayer(image));entries.addAll(fromPlayer(image));if(RareItemIdentity.counts(entries,actor.registryAccess()).values().stream().anyMatch(count->count!=1))throw new IllegalArgumentException("Duplicate owned Ender identities");}
    private static void persist(ServerPlayer actor,CompoundTag expected)throws IOException{
        var saved=new VerifiedPlayerSaveBarrier().persist(actor);
        if(!saved.getList("Inventory",Tag.TAG_COMPOUND).equals(expected.get("Inventory"))||!saved.getCompound(SaberMenuState.KEY).equals(expected.get(SaberMenuState.KEY))||!fromPlayer(saved).equals(expected.get("EnderItems"))||!image(actor).equals(expected))throw new IOException("Native Ender aggregate differs");
    }
    static boolean defer(ItemTossEvent event){if(!(event.getPlayer() instanceof ServerPlayer actor)||!CLICKS.containsKey(actor))return false;CLICKS.put(actor,true);event.setCanceled(true);return true;}
    static boolean clicked(AbstractContainerMenu menu,int slot,int button,ClickType type,Player player,Operation<Void> original){
        if(!(player instanceof ServerPlayer actor)||!owned(actor,menu)||CLICKS.containsKey(actor))return false;
        if(!accessible(actor,menu)||!new SaberInventoryPolicy().test(actor)){reject(actor);return true;}
        CompoundTag before;try{before=image(actor);}catch(RuntimeException invalid){reject(actor);return true;}boolean rare=SaberStorageImages.containsRare(menu)||SaberMenuState.validate(before.getCompound(SaberMenuState.KEY)).stream().anyMatch(raw->RareItemIdentity.encodedRelevant((CompoundTag)raw));if(!rare)return false;
        if(SaberStorageImages.rareDrop(menu,slot,type))return false; // Existing scoped drop journal owns this path.
        if(SaberStorageImages.worldDrop(menu,slot,type)){reject(actor);return true;}
        long now=actor.server.overworld().getGameTime();if(now<NEXT.getOrDefault(actor,0L)||!NEXT.containsKey(actor)&&NEXT.size()>=1024){reject(actor);return true;}NEXT.put(actor,now+SaberConfig.STORAGE_INTERVAL.get());
        try{unique(actor,before);persist(actor,before);}catch(IOException|RuntimeException failure){LegacyOfTheForce.LOGGER.error("Ender click refused before mutation",failure);reject(actor);return true;}
        CLICKS.put(actor,false);boolean completed=false;UUID operation=UUID.randomUUID();
        try{checkpoint(actor,operation,com.legacyoftheforce.core.api.RareEnderCheckpoint.Stage.BEFORE_DURABLE);original.call(slot,button,type,player);completed=true;}
        finally{
            boolean refused=Boolean.TRUE.equals(CLICKS.get(actor));
            try{
            if(!completed||refused){restore(actor,before);reject(actor);}
            else{
                CompoundTag after=null;
                try{after=image(actor);unique(actor,after);if(!stock(before).equals(stock(after)))throw new IllegalArgumentException("Ender click changes owned stock");}
                catch(RuntimeException failure){restore(actor,before);reject(actor);after=null;}
                if(after!=null)try{checkpoint(actor,operation,com.legacyoftheforce.core.api.RareEnderCheckpoint.Stage.CLICK_APPLIED);persist(actor,after);checkpoint(actor,operation,com.legacyoftheforce.core.api.RareEnderCheckpoint.Stage.AFTER_DURABLE);menu.broadcastFullState();}
                catch(IOException|RuntimeException failure){LegacyOfTheForce.LOGGER.error("Ender save uncertain; retaining live aggregate for native recovery",failure);actor.connection.disconnect(Component.translatable("saber.legacyoftheforce.ender_pending"));}
            }
            }finally{CLICKS.remove(actor);}
        }
        return true;
    }
    private static void reject(ServerPlayer actor){actor.displayClientMessage(Component.translatable("saber.legacyoftheforce.ender_wait"),true);actor.containerMenu.broadcastFullState();}
    @SubscribeEvent public void logout(PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer actor){CLICKS.remove(actor);NEXT.remove(actor);}}
    @SubscribeEvent public void stop(ServerStoppedEvent event){CLICKS.keySet().removeIf(actor->actor.server==event.getServer());NEXT.keySet().removeIf(actor->actor.server==event.getServer());}
    public RareEnderStorage(){}
}
