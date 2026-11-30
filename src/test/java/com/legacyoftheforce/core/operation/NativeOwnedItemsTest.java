package com.legacyoftheforce.core.operation;
import net.minecraft.nbt.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class NativeOwnedItemsTest {
    private static ListTag items(int slot){var item=new CompoundTag();item.putByte("Slot",(byte)slot);item.putString("id","minecraft:stone");item.putInt("count",2);var list=new ListTag();list.add(item);return list;}
    @Test void aggregatesKeepOpaqueMenuAndEnderDataWithoutCapturingHealth(){
        var nativePlayer=new CompoundTag();nativePlayer.put("Inventory",items(4));nativePlayer.put("EnderItems",items(26));nativePlayer.putString("legacyoftheforce:personal_menu","future opaque image");nativePlayer.putFloat("Health",7);
        var image=NativeOwnedItems.read(nativePlayer);assertFalse(image.contains("Health"));assertEquals(nativePlayer.get("EnderItems"),image.get("EnderItems"));assertEquals(nativePlayer.get("legacyoftheforce:personal_menu"),image.get("legacyoftheforce:personal_menu"));
        image.getList("Inventory",Tag.TAG_COMPOUND).getCompound(0).putInt("count",9);assertEquals(2,nativePlayer.getList("Inventory",Tag.TAG_COMPOUND).getCompound(0).getInt("count"));
    }
    @Test void invalidNativeEnvelopeAndEnderSlotAreRejected(){
        var player=new CompoundTag();player.put("Inventory",items(0));player.put("EnderItems",items(27));assertThrows(IllegalArgumentException.class,()->NativeOwnedItems.read(player));
        player.putString("EnderItems","bad type");assertThrows(IllegalArgumentException.class,()->NativeOwnedItems.read(player));player.remove("EnderItems");player.remove("Inventory");assertThrows(IllegalArgumentException.class,()->NativeOwnedItems.read(player));
    }
}
