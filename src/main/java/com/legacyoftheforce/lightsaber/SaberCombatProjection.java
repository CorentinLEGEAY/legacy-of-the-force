package com.legacyoftheforce.lightsaber;

import com.legacyoftheforce.core.api.SaberViewSnapshot;
import com.legacyoftheforce.core.network.SaberViewPayload;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** At most one packet per actor/tick; critical windows update immediately, steady energy periodically. */
final class SaberCombatProjection {
    private record Sent(long tick,SaberViewSnapshot snapshot){}
    private final Map<UUID,Sent> sent=new HashMap<>();
    void tick(ServerPlayer actor){
        if(actor.isFakePlayer()||!NetworkRegistry.hasChannel(actor.connection,SaberViewPayload.TYPE.id()))return;
        boolean main=equipped(actor.getMainHandItem()),off=equipped(actor.getOffhandItem());
        var previous=sent.get(actor.getUUID());
        if(!main&&!off&&(previous==null||!previous.snapshot().equipped()))return;
        long now=actor.server.overworld().getGameTime();
        if(previous!=null&&previous.tick()==now)return;
        var value=main||off?inspect(actor,main,off,now):SaberViewSnapshot.empty();
        if(!value.importantChange(previous==null?null:previous.snapshot())&&previous!=null&&now-previous.tick()<SaberConfig.HUD_INTERVAL.get())return;
        PacketDistributor.sendToPlayer(actor,new SaberViewPayload(actor.level().dimension().location(),value));
        sent.put(actor.getUUID(),new Sent(now,value));
    }
    private static boolean equipped(ItemStack stack){return stack.is(SaberContent.SABER.get());}
    private static SaberData data(ItemStack stack){
        var data=stack.get(SaberContent.ASSEMBLY.get());return stack.getCount()==1&&data!=null&&data.supported()?data:null;
    }
    private static boolean active(SaberData data){return data!=null&&data.active()&&SaberStats.calculate(data,SaberCatalog.parts()).isPresent();}
    private static SaberViewSnapshot inspect(ServerPlayer actor,boolean main,boolean off,long now){
        var primary=main?data(actor.getMainHandItem()):null;var secondary=off?data(actor.getOffhandItem()):null;
        var selected=main?primary:secondary;var state=actor.getData(SaberContent.ENDURANCE);
        int mask=(main?1:0)|(off?2:0)|(active(primary)?4:0)|(active(secondary)?8:0);
        boolean available=state.supported()&&selected!=null&&selected.compatible(SaberCatalog.parts());
        int crystal=0,bond=0,condition=selected==null?0:selected.condition();
        if(selected!=null&&selected.crystal().isPresent()){
            var kyber=selected.crystal().orElseThrow();
            crystal=switch(kyber.tag().getString("state")){case "natural"->1;case "corrupted"->2;case "purified"->3;default->0;};
            bond=kyber.state().map(KyberData.State::bondLevel).orElse(0);
        }
        return new SaberViewSnapshot(mask,available,state.energy(),state.style().ordinal(),SaberForms.active(actor).form().ordinal(),
                available?state.attackRemaining(now):0,available?state.guardRemaining(now):0,available?state.parryRemaining(now):0,
                available?state.counterRemaining(now,SaberForms.comboKey(actor)):0,condition,crystal,bond);
    }
    void remove(UUID actor){sent.remove(actor);}
    void clear(){sent.clear();}
}
