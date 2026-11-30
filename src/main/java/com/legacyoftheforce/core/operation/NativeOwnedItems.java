package com.legacyoftheforce.core.operation;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
/** Opaque item aggregates sharing the native player file; never restores a historical image. */
public final class NativeOwnedItems {
    private static final String MENU="legacyoftheforce:personal_menu";
    public static CompoundTag capture(ServerPlayer actor){if(!actor.server.isSameThread())throw new IllegalArgumentException("Native image requires server thread");return read(actor.saveWithoutId(new CompoundTag()));}
    public static CompoundTag read(CompoundTag player){
        var result=new CompoundTag();var inventory=player.getList("Inventory",Tag.TAG_COMPOUND);NativeInventoryImage.validate(inventory);if(!player.contains("Inventory",Tag.TAG_LIST)||!inventory.equals(player.get("Inventory")))throw new IllegalArgumentException("Invalid native inventory envelope");result.put("Inventory",inventory.copy());
        if(player.contains("EnderItems")){var ender=player.getList("EnderItems",Tag.TAG_COMPOUND);if(!ender.equals(player.get("EnderItems")))throw new IllegalArgumentException("Invalid Ender envelope");NativeInventoryImage.validate(ender);for(var raw:ender)if((((CompoundTag)raw).getByte("Slot")&255)>=27)throw new IllegalArgumentException("Invalid Ender slot");result.put("EnderItems",ender.copy());}
        if(player.contains(MENU))result.put(MENU,player.get(MENU).copy());if(result.sizeInBytes()>220000)throw new IllegalArgumentException("Native item image exceeds budget");return result;
    }
    private NativeOwnedItems(){}
}
