package com.legacyoftheforce.client;

import com.legacyoftheforce.core.api.ForceViewSnapshot;
import com.legacyoftheforce.core.network.ForceViewRequest;
import java.util.ArrayList;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** No client-side target validation or costs. Stale/wrong-dimension projections never appear as ready. */
public final class ForceHud {
    private ClientPacketListener connection;
    private net.minecraft.client.multiplayer.ClientLevel world;
    private ForceViewSnapshot snapshot;
    private long receivedAt,sequence;
    private int tick,lastMode,nextRequest;
    public void receive(ResourceLocation dimension,ForceViewSnapshot value){
        var level=Minecraft.getInstance().level;
        if(level==null||!level.dimension().location().equals(dimension))return;
        world=level;snapshot=value;receivedAt=System.nanoTime();
    }
    public void logout(ClientPlayerNetworkEvent.LoggingOut event){
        snapshot=null;world=null;connection=null;sequence=0;tick=0;lastMode=0;nextRequest=0;
    }
    public void tick(ClientTickEvent.Post event){
        var minecraft=Minecraft.getInstance();
        if(connection!=minecraft.getConnection()){
            connection=minecraft.getConnection();sequence=0;tick=0;lastMode=0;nextRequest=0;snapshot=null;
        }
        if(world!=minecraft.level){world=minecraft.level;snapshot=null;}
        if(connection==null||minecraft.player==null)return;
        int mode=minecraft.screen==null&&minecraft.isWindowActive()&&minecraft.player.isAlive()&&!minecraft.player.isSpectator()?ForceKeys.inspectionMode():0;
        tick++;
        if(!NetworkRegistry.hasChannel(connection,ForceViewRequest.TYPE.id())||sequence==Long.MAX_VALUE)return;
        if((mode==0&&lastMode==0)||tick<nextRequest)return;
        PacketDistributor.sendToServer(new ForceViewRequest(sequence++,mode));lastMode=mode;nextRequest=tick+10;
    }
    private static int textHeight(java.util.List<Component> lines,int width,Minecraft minecraft){
        int result=0;for(var line:lines)result+=minecraft.font.split(line,width).size()*minecraft.font.lineHeight;return result;
    }
    private static String number(double value){return String.format(Locale.ROOT,"%.1f",value);}
    public void render(RenderGuiEvent.Post event){
        var minecraft=Minecraft.getInstance();
        if(minecraft.player==null||minecraft.level!=world||minecraft.screen!=null||minecraft.options.hideGui||!ClientConfig.SHOW_HUD.get())return;
        boolean inspecting=ForceKeys.inspectionMode()!=0;
        var value=System.nanoTime()-receivedAt<4_000_000_000L?snapshot:null;
        if(!inspecting&&(value==null||!value.held()))return;
        var graphics=event.getGuiGraphics();var lines=new ArrayList<Component>();
        if(value==null)lines.add(Component.translatable("forcehud.legacyoftheforce.waiting"));
        else {
            var kind=Component.translatable("forcehud.legacyoftheforce.kind_"+value.kind());
            lines.add(Component.translatable("forcehud.legacyoftheforce.context",kind,Component.translatable("forcehud.legacyoftheforce."+(value.held()?"held":"preview"))));
            if(value.kind()!=ForceViewSnapshot.NONE){
                lines.add(Component.translatable("forcehud.legacyoftheforce.stats",value.count(),number(value.mass()),number(value.range())));
                lines.add(value.held()&&!value.maintenance()?Component.translatable("forcehud.legacyoftheforce.prepaid"):
                        Component.translatable("forcehud.legacyoftheforce."+(value.maintenance()?"maintenance":"cost"),number(value.cost())));
            }
            boolean ready=value.held()||value.reason().equals("inspection_ready");
            lines.add(1,Component.literal(ready?"[+] ":"[!] ").append(value.held()?Component.translatable("forcehud.legacyoftheforce.control_active"):Component.translatable("force.legacyoftheforce."+value.reason())));
            if(!value.feedback().isEmpty())lines.add(Component.translatable("forcehud.legacyoftheforce.feedback",Component.translatable("force.legacyoftheforce."+value.feedback())));
            int x=graphics.guiWidth()/2,y=graphics.guiHeight()/2;
            int color=ClientConfig.HIGH_CONTRAST.get()?0xffffffff:ready?0xffa6efb3:0xffffd085;
            graphics.fill(x-10,y-10,x-5,y-9,color);graphics.fill(x-10,y-10,x-9,y-5,color);
            graphics.fill(x+6,y+9,x+11,y+10,color);graphics.fill(x+10,y+5,x+11,y+10,color);
            graphics.drawString(minecraft.font,ready?"+":"!",x+13,y-4,color,true);
        }
        int available=Math.max(1,graphics.guiWidth()-12),top=HudLayout.forceTop(),height=0;
        int bottom=graphics.guiHeight()-62;
        // Keep the native health/food/hotbar region free. Optional feedback yields first.
        while(lines.size()>2&&top+textHeight(lines,available,minecraft)>bottom)lines.remove(lines.size()-1);
        if(top+textHeight(lines,available,minecraft)>bottom)return;
        for(var line:lines)height+=minecraft.font.split(line,available).size()*minecraft.font.lineHeight;
        if(ClientConfig.HIGH_CONTRAST.get())graphics.fill(3,top-3,graphics.guiWidth()-3,top+height+3,0xee10141c);
        for(var line:lines){graphics.drawWordWrap(minecraft.font,line,6,top,available,0xffffffff);top+=minecraft.font.split(line,available).size()*minecraft.font.lineHeight;}
        HudLayout.contextBottom(top);
    }
}
