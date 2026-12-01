package com.legacyoftheforce.core.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Mode0 stops inspection,1 previews a single target,2 previews a connected block group. */
public record ForceViewRequest(long sequence,int mode) implements CustomPacketPayload {
    public static final Type<ForceViewRequest> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("legacyoftheforce","force_view_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf,ForceViewRequest> CODEC=StreamCodec.of(
            (buf,value)->{buf.writeLong(value.sequence);buf.writeByte(value.mode);},buf->new ForceViewRequest(buf.readLong(),buf.readUnsignedByte()));
    public ForceViewRequest {if(sequence<0||mode<0||mode>2)throw new IllegalArgumentException("Invalid Force inspection request");}
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
