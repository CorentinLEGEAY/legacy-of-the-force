package com.legacyoftheforce.force;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.api.ForceViewSnapshot;
import com.legacyoftheforce.core.network.ForceViewPayload;
import com.legacyoftheforce.core.security.RequestGate;
import java.util.*;
import java.util.function.*;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** Leased diagnostics with a separate rate gate and global work budget. Never calls a cast or spends energy. */
final class ForceInspection {
    private static final class State {
        final RequestGate gate=new RequestGate();
        int mode;long until,next,feedbackUntil;String feedback="";boolean visible,warned;
    }
    private final Map<UUID,State> states=new HashMap<>();
    private long budgetTick=Long.MIN_VALUE;
    private int used;
    void request(ServerPlayer actor,long sequence,int mode){
        if(sequence<0||mode<0||mode>2||actor.isFakePlayer())return;
        long now=actor.server.overworld().getGameTime();
        var state=states.computeIfAbsent(actor.getUUID(),ignored->new State());
        if(!state.gate.accept(sequence,now,ForceConfig.HUD_REQUEST_INTERVAL.get()))return;
        state.mode=mode;state.until=mode==0?0:now+ForceConfig.HUD_LEASE_TICKS.get();
    }
    void feedback(ServerPlayer actor,ForceResult result){
        var state=states.computeIfAbsent(actor.getUUID(),ignored->new State());
        state.feedback=result.reason().matches("[a-z0-9_]{1,48}")?result.reason():"inspection_unavailable";
        state.feedbackUntil=actor.server.overworld().getGameTime()+ForceConfig.HUD_FEEDBACK_TICKS.get();
    }
    void tick(ServerPlayer actor,boolean controlled,Supplier<ForceViewSnapshot> held,BiFunction<ServerPlayer,Integer,ForceViewSnapshot> preview){
        var state=states.get(actor.getUUID());
        if(state==null&&!controlled)return;
        if(state==null){state=new State();states.put(actor.getUUID(),state);}
        long now=actor.server.overworld().getGameTime();
        if(now<state.next)return;
        boolean inspect=state.mode!=0&&now<state.until&&actor.isAlive()&&!actor.isSpectator()&&actor.containerMenu==actor.inventoryMenu;
        if(!inspect&&!controlled&&!state.visible)return;
        if(!NetworkRegistry.hasChannel(actor.connection,ForceViewPayload.TYPE.id()))return;
        if(budgetTick!=now){budgetTick=now;used=0;}
        if(used>=ForceConfig.HUD_PER_TICK.get())return;
        used++;state.next=now+ForceConfig.HUD_INTERVAL.get();
        ForceViewSnapshot value;
        try {
            value=controlled?held.get():inspect?preview.apply(actor,state.mode):empty("no_target");
            if(value==null)value=empty("no_target");
        }catch(RuntimeException failure){
            value=empty("inspection_unavailable");
            if(!state.warned){state.warned=true;LegacyOfTheForce.LOGGER.warn("Force inspection unavailable for {}",actor.getUUID(),failure);}
        }
        if(now<state.feedbackUntil)value=new ForceViewSnapshot(value.kind(),value.held(),value.count(),value.mass(),value.range(),value.cost(),value.maintenance(),value.reason(),state.feedback);
        PacketDistributor.sendToPlayer(actor,new ForceViewPayload(actor.level().dimension().location(),value));state.visible=inspect||controlled;
    }
    static ForceViewSnapshot view(int kind,boolean held,int count,double mass,double range,double cost,boolean maintenance,String reason){
        return new ForceViewSnapshot(kind,held,count,mass,range,cost,maintenance,reason,"");
    }
    static ForceViewSnapshot empty(String reason){return view(ForceViewSnapshot.NONE,false,0,0,0,0,false,reason);}
    long due(UUID actor){var state=states.get(actor);return state==null?Long.MIN_VALUE:state.next;}
    void remove(UUID actor){states.remove(actor);}
    void clear(){states.clear();budgetTick=Long.MIN_VALUE;used=0;}
}
