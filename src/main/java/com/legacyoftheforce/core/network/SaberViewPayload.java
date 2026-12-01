package com.legacyoftheforce.core.network;

import com.legacyoftheforce.core.api.SaberViewSnapshot;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Registered S→C only; bounded numeric fields, no inventory or crystal identity. */
public record SaberViewPayload(ResourceLocation dimension,SaberViewSnapshot snapshot) implements CustomPacketPayload {
    public static final Type<SaberViewPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("legacyoftheforce","saber_view"));
    public static final StreamCodec<RegistryFriendlyByteBuf,SaberViewPayload> CODEC=StreamCodec.of((buf,value)->{
        buf.writeResourceLocation(value.dimension);var s=value.snapshot;
        buf.writeByte(s.equipment());buf.writeBoolean(s.available());buf.writeDouble(s.endurance());buf.writeByte(s.style());buf.writeByte(s.form());
        buf.writeVarInt(s.attackTicks());buf.writeVarInt(s.guardTicks());buf.writeVarInt(s.parryTicks());buf.writeVarInt(s.counterTicks());
        buf.writeByte(s.condition());buf.writeByte(s.crystalState());buf.writeByte(s.bond());
    },buf->new SaberViewPayload(buf.readResourceLocation(),new SaberViewSnapshot(buf.readUnsignedByte(),buf.readBoolean(),buf.readDouble(),buf.readUnsignedByte(),buf.readUnsignedByte(),
            buf.readVarInt(),buf.readVarInt(),buf.readVarInt(),buf.readVarInt(),buf.readUnsignedByte(),buf.readUnsignedByte(),buf.readUnsignedByte())));
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
