package com.legacyoftheforce.lightsaber;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import com.legacyoftheforce.core.operation.NativeInventoryImage;

/** Item images only; native health, RPG attachments and other modules are never rewound. */
record RareDeathRecord(CompoundTag tag){
    RareDeathRecord{tag=tag.copy();validate(tag);}
    @Override public CompoundTag tag(){return tag.copy();}
    UUID owner(){return tag.getUUID("actor");}UUID operation(){return tag.getUUID("operation");}
    CompoundTag before(){return tag.getCompound("before").copy();}CompoundTag after(){return tag.getCompound("after").copy();}
    boolean keep(){return tag.getBoolean("keep");}
    ResourceLocation dimension(){return ResourceLocation.parse(tag.getString("dimension"));}
    ListTag entities(){return tag.getList("entities",Tag.TAG_COMPOUND).copy();}
    static void image(CompoundTag image){if(!image.contains("Inventory",Tag.TAG_LIST)||!image.contains(SaberMenuState.KEY,Tag.TAG_COMPOUND)||!image.contains("receipt",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Invalid death item image");NativeInventoryImage.validate(image.getList("Inventory",Tag.TAG_COMPOUND));SaberMenuState.validate(image.getCompound(SaberMenuState.KEY));if(!new RareDeathReceipt(image.getCompound("receipt")).supported())throw new IllegalArgumentException("Unsupported death receipt");}
    private static void validate(CompoundTag t){
        if(!t.contains("schemaVersion",Tag.TAG_INT)||t.getInt("schemaVersion")!=1||!t.hasUUID("actor")||!t.hasUUID("operation")||t.getUUID("actor").equals(new UUID(0,0))||t.getUUID("operation").equals(new UUID(0,0))||!t.contains("keep",Tag.TAG_BYTE)||t.getByte("keep")<0||t.getByte("keep")>1||!t.contains("cancelled",Tag.TAG_BYTE)||t.getByte("cancelled")<0||t.getByte("cancelled")>1||!t.contains("entities",Tag.TAG_LIST)||!t.contains("dimension",Tag.TAG_STRING))throw new IllegalArgumentException("Unsupported death record");
        var dimension=ResourceLocation.tryParse(t.getString("dimension"));if(dimension==null||!dimension.toString().equals(t.getString("dimension"))||t.getString("dimension").length()>128)throw new IllegalArgumentException("Invalid death dimension");
        image(t.getCompound("before"));image(t.getCompound("after"));var before=new RareDeathReceipt(t.getCompound("before").getCompound("receipt"));var after=new RareDeathReceipt(t.getCompound("after").getCompound("receipt"));
        if(!before.admitted()||after.admitted()||after.revision()!=Math.incrementExact(before.revision())||!after.tag().getUUID("operation").equals(t.getUUID("operation"))||after.keep()!=t.getBoolean("keep"))throw new IllegalArgumentException("Death receipt sequence differs");
        if(before.keep()!=t.getBoolean("keep")||!before.next(t.getUUID("operation"),t.getBoolean("keep"),t.getCompound("before").getCompound(SaberMenuState.KEY)).tag().equals(after.tag())
                ||!t.getCompound("after").getList("Inventory",Tag.TAG_COMPOUND).equals(t.getBoolean("keep")?t.getCompound("before").getList("Inventory",Tag.TAG_COMPOUND):new ListTag())
                ||!SaberMenuState.validate(t.getCompound("after").getCompound(SaberMenuState.KEY)).isEmpty())throw new IllegalArgumentException("Death after-image differs from admitted rule");
        var sources=t.getList("entities",Tag.TAG_COMPOUND);if(!sources.equals(t.get("entities"))||sources.size()>64||t.getBoolean("keep")&&!sources.isEmpty())throw new IllegalArgumentException("Invalid death source count");
        var ids=new HashSet<UUID>();net.minecraft.world.level.ChunkPos chunk=null;for(var raw:sources){var entry=(CompoundTag)raw;if(!entry.contains("data",Tag.TAG_COMPOUND)||!entry.contains("menu",Tag.TAG_BYTE)||entry.getByte("menu")<0||entry.getByte("menu")>1)throw new IllegalArgumentException("Invalid death source envelope");var data=entry.getCompound("data");var pos=data.getList("Pos",Tag.TAG_DOUBLE);if(!data.hasUUID("UUID")||data.getUUID("UUID").equals(new UUID(0,0))||!ids.add(data.getUUID("UUID"))||!data.contains("Item",Tag.TAG_COMPOUND)||pos.size()!=3)throw new IllegalArgumentException("Invalid death entity");for(int i=0;i<3;i++)if(!Double.isFinite(pos.getDouble(i))||Math.abs(pos.getDouble(i))>30000000)throw new IllegalArgumentException("Invalid death position");var current=new net.minecraft.world.level.ChunkPos(net.minecraft.core.BlockPos.containing(pos.getDouble(0),pos.getDouble(1),pos.getDouble(2)));if(chunk!=null&&!chunk.equals(current))throw new IllegalArgumentException("Death sources must share the admitted chunk");chunk=current;}
    }
    RareDeathRecord sources(ListTag sources,boolean canceled){var t=tag.copy();t.putBoolean("cancelled",canceled);t.put("entities",sources.copy());return new RareDeathRecord(t);}
}
