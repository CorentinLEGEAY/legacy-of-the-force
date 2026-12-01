package com.legacyoftheforce.lightsaber;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A native 27-slot inventory. Only its first eligible stack has a separate read-only rendering projection. */
public final class EquipmentDisplayEntity extends ChestBlockEntity {
    private static final String SCHEMA="legacyoftheforce:display_schema";
    private boolean known=true;
    private CompoundTag retained;
    private ItemStack preview=ItemStack.EMPTY;
    public EquipmentDisplayEntity(BlockPos pos,BlockState state){super(SaberContent.DISPLAY_ENTITY.get(),pos,state);}
    public boolean known(){return known;}
    @Override protected Component getDefaultName(){return Component.translatable("block.legacyoftheforce.equipment_display");}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        preview=ItemStack.EMPTY;retained=tag.copy();known=tag.contains(SCHEMA,Tag.TAG_INT)&&tag.getInt(SCHEMA)==1&&!tag.contains("LootTable");
        if(!known)return;
        try {
            if(tag.contains("Items")&&(!(tag.get("Items") instanceof ListTag rawList)||!rawList.isEmpty()&&rawList.getElementType()!=Tag.TAG_COMPOUND))throw new IllegalArgumentException("Invalid display inventory");
            var items=tag.getList("Items",Tag.TAG_COMPOUND);SaberStorageImages.validate(items,27);
            for(var raw:items){
                var encoded=((CompoundTag)raw).copy();encoded.remove("Slot");
                var decoded=ItemStack.parse(lookup,encoded).orElseThrow(()->new IllegalArgumentException("Unreadable display item"));
                if(decoded.isEmpty()||decoded.getCount()>decoded.getMaxStackSize()||!decoded.save(lookup).equals(encoded))
                    throw new IllegalArgumentException("Display item cannot be preserved exactly");
            }
            super.loadAdditional(tag,lookup);
            retained=null;
        }catch(RuntimeException invalid){known=false;}
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        if(!known){if(retained!=null)tag.merge(retained);return;}
        super.saveAdditional(tag,lookup);tag.putInt(SCHEMA,1);
    }
    @Override public boolean stillValid(Player player){
        return known&&super.stillValid(player)&&(!(player instanceof ServerPlayer actor)
                ||new com.legacyoftheforce.core.security.VanillaProtectedWorldService().mayUseContainer(actor,actor.serverLevel(),worldPosition));
    }
    @Override public void setChanged(){
        super.setChanged();
        if(level instanceof ServerLevel server&&!isRemoved()&&server.hasChunkAt(worldPosition))server.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),2);
    }
    private static boolean presentable(ItemStack stack){
        if(stack.getCount()!=1)return false;
        if(stack.is(SaberContent.KYBER.get())){var data=stack.get(SaberContent.KYBER_DATA.get());return data!=null&&data.state().isPresent();}
        if(stack.is(SaberContent.SABER.get())){var data=stack.get(SaberContent.ASSEMBLY.get());return data!=null&&data.supported();}
        return false;
    }
    public ItemStack presentation(){
        if(level!=null&&level.isClientSide())return preview.copy();
        var stack=known&&!SaberStorageTransactions.blocked(this)?getItem(0):ItemStack.EMPTY;
        return presentable(stack)?stack.copy():ItemStack.EMPTY;
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup){
        var tag=new CompoundTag();tag.putInt("schemaVersion",1);var stack=presentation();
        if(!stack.isEmpty())tag.put("display",stack.save(lookup));return tag;
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
    @Override public void handleUpdateTag(CompoundTag tag,HolderLookup.Provider lookup){
        // Network updates never load or replace a container inventory.
        preview=ItemStack.EMPTY;
        if(tag.getInt("schemaVersion")!=1||tag.sizeInBytes()>32768||!tag.contains("display",Tag.TAG_COMPOUND))return;
        try {
            var stack=ItemStack.parse(lookup,tag.getCompound("display")).orElse(ItemStack.EMPTY);
            if(presentable(stack))preview=stack.copy();
        }catch(RuntimeException invalid){preview=ItemStack.EMPTY;}
    }
    @Override public void onDataPacket(Connection connection,ClientboundBlockEntityDataPacket packet,HolderLookup.Provider lookup){handleUpdateTag(packet.getTag(),lookup);}
}
