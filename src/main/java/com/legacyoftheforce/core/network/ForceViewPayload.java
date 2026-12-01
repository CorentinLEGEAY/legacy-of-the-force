package com.legacyoftheforce.core.network;

import com.legacyoftheforce.core.api.ForceViewSnapshot;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ForceViewPayload(ResourceLocation dimension,ForceViewSnapshot snapshot) implements CustomPacketPayload {
    public static final Type<ForceViewPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("legacyoftheforce","force_view"));
    public static final StreamCodec<RegistryFriendlyByteBuf,ForceViewPayload> CODEC=StreamCodec.of((buf,value)->{
        buf.writeResourceLocation(value.dimension);var s=value.snapshot;buf.writeByte(s.kind());buf.writeBoolean(s.held());buf.writeByte(s.count());
        buf.writeDouble(s.mass());buf.writeDouble(s.range());buf.writeDouble(s.cost());buf.writeBoolean(s.maintenance());
        buf.writeUtf(s.reason(),48);buf.writeUtf(s.feedback(),48);
    },buf->new ForceViewPayload(buf.readResourceLocation(),new ForceViewSnapshot(buf.readUnsignedByte(),buf.readBoolean(),buf.readUnsignedByte(),
            buf.readDouble(),buf.readDouble(),buf.readDouble(),buf.readBoolean(),buf.readUtf(48),buf.readUtf(48))));
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
