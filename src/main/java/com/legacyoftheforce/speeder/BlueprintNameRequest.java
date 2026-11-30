package com.legacyoftheforce.speeder;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
/** Bounded draft-edit intention; no arbitrary blueprint, material or vehicle state is accepted. */
public record BlueprintNameRequest(int menu,UUID session,long sequence,String name) implements CustomPacketPayload {
    public static final Type<BlueprintNameRequest> TYPE=new Type<>(SpeederContent.id("blueprint_name"));
    public static final StreamCodec<ByteBuf,BlueprintNameRequest> CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,BlueprintNameRequest::menu,UUIDUtil.STREAM_CODEC,BlueprintNameRequest::session,ByteBufCodecs.VAR_LONG,BlueprintNameRequest::sequence,ByteBufCodecs.stringUtf8(40),BlueprintNameRequest::name,BlueprintNameRequest::new);
    public static void register(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event){event.registrar("1").playToServer(TYPE,CODEC,(payload,context)->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer actor&&actor.containerMenu instanceof SpeederGarageMenu menu&&menu.containerId==payload.menu())menu.renameDraft(actor,payload.session(),payload.sequence(),payload.name());});}
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
