package com.legacyoftheforce.lightsaber;

import com.mojang.serialization.Codec;
import java.util.*;
import net.minecraft.nbt.*;

/** Death rule and retained personal menu share the same native file as inventory ownership. */
public record RareDeathReceipt(CompoundTag tag){
    public static final Codec<RareDeathReceipt> CODEC=CompoundTag.CODEC.xmap(RareDeathReceipt::new,RareDeathReceipt::tag);
    public RareDeathReceipt{tag=tag.copy();}
    @Override public CompoundTag tag(){return tag.copy();}
    public static CompoundTag emptyMenu(){var t=new CompoundTag();t.putInt("schemaVersion",2);t.put("items",new ListTag());return t;}
    public static RareDeathReceipt empty(){var t=new CompoundTag();t.putInt("schemaVersion",1);t.putLong("revision",0);t.putBoolean("keep",false);t.putBoolean("admission",false);t.putBoolean("settled",false);t.put("retainedMenu",emptyMenu());return new RareDeathReceipt(t);}
    public boolean supported(){
        try{if(tag.sizeInBytes()>73728||!tag.contains("schemaVersion",Tag.TAG_INT)||tag.getInt("schemaVersion")!=1||!tag.contains("revision",Tag.TAG_LONG)||tag.getLong("revision")<0||!bit("keep")||!bit("admission")||!bit("settled")||!tag.contains("retainedMenu",Tag.TAG_COMPOUND))return false;
            if(tag.getLong("revision")==0?tag.contains("operation"):!tag.hasUUID("operation")||tag.getUUID("operation").equals(new UUID(0,0)))return false;
            if(tag.getBoolean("settled")&&(tag.getLong("revision")==0||tag.getBoolean("admission")))return false;
            var menu=SaberMenuState.validate(tag.getCompound("retainedMenu"));return menu.isEmpty()||tag.getLong("revision")>0&&tag.getBoolean("keep")&&tag.getBoolean("settled")&&!tag.getBoolean("admission");
        }catch(RuntimeException invalid){return false;}
    }
    private boolean bit(String key){return tag.contains(key,Tag.TAG_BYTE)&&(tag.getByte(key)==0||tag.getByte(key)==1);}
    public long revision(){if(!supported())throw new IllegalStateException("Unsupported death receipt");return tag.getLong("revision");}
    public boolean settled(){return supported()&&tag.getBoolean("settled");}
    public RareDeathReceipt forgetDeath(){if(!supported()||admitted()||hasRetained())throw new IllegalStateException("Previous death unresolved");var t=tag.copy();t.putBoolean("settled",false);return new RareDeathReceipt(t);}
    public boolean admitted(){return supported()&&tag.getBoolean("admission");}
    public boolean keep(){if(!supported())throw new IllegalStateException("Unsupported death receipt");return tag.getBoolean("keep");}
    public CompoundTag retained(){if(!supported())throw new IllegalStateException("Unsupported death receipt");return tag.getCompound("retainedMenu").copy();}
    public boolean hasRetained(){return supported()&&!SaberMenuState.validate(retained()).isEmpty();}
    public RareDeathReceipt admit(boolean keep){if(!supported()||hasRetained())throw new IllegalArgumentException("Previous retained menu unresolved");var t=tag.copy();t.putBoolean("admission",true);t.putBoolean("settled",false);t.putBoolean("keep",keep);return new RareDeathReceipt(t);}
    public RareDeathReceipt next(UUID operation,boolean keep,CompoundTag menu){if(!supported()||revision()==Long.MAX_VALUE||operation==null||operation.equals(new UUID(0,0)))throw new IllegalArgumentException("Death revision exhausted");SaberMenuState.validate(menu);var t=tag.copy();t.putLong("revision",revision()+1);t.putUUID("operation",operation);t.putBoolean("keep",keep);t.putBoolean("admission",false);t.putBoolean("settled",true);t.put("retainedMenu",keep?menu.copy():emptyMenu());return new RareDeathReceipt(t);}
    public RareDeathReceipt release(){if(!supported()||admitted())throw new IllegalStateException("Death admission unresolved");var t=tag.copy();t.put("retainedMenu",emptyMenu());return new RareDeathReceipt(t);}
}
