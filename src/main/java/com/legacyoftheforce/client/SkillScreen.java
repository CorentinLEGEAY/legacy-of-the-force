package com.legacyoftheforce.client;

import com.legacyoftheforce.rpg.SkillMenu;
import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class SkillScreen extends AbstractContainerScreen<SkillMenu> {
    private boolean primitives,profile,initialProfileApplied;
    private int profileOffset;
    private record ProfileRow(net.minecraft.util.FormattedCharSequence text,int color) {}
    private final Map<Integer,Button> nodes=new HashMap<>();
    public SkillScreen(SkillMenu menu,Inventory inventory,Component title) {super(menu,inventory,title);imageWidth=420;imageHeight=236;}
    @Override protected void init() {imageWidth=Math.min(420,width-8);imageHeight=Math.min(236,height-8);super.init();nodes.clear();int columnWidth=(imageWidth-16)/3;int step=Math.max(15,(imageHeight-55)/9);
        if(profile) {
            int footer=topPos+imageHeight-43;
            addRenderableWidget(Button.builder(Component.literal("▲"),b->profileOffset=Math.max(0,profileOffset-profileVisibleRows())).bounds(leftPos+6,footer,26,17).build());
            addRenderableWidget(Button.builder(Component.literal("▼"),b->profileOffset=Math.min(Math.max(0,profileRows().size()-profileVisibleRows()),profileOffset+profileVisibleRows())).bounds(leftPos+36,footer,26,17).build());
            addRenderableWidget(Button.builder(Component.translatable("profile.legacyoftheforce.journal"),b->{if(minecraft.getConnection()!=null)minecraft.getConnection().sendCommand("lotf journal");})
                    .bounds(leftPos+68,footer,imageWidth-74,17).build());
        }
        var visible=primitives?List.of(com.legacyoftheforce.core.api.PrimitivePowerRules.PATHS):SkillMenu.BRANCHES;
        if(!profile) for(int branch=0;branch<visible.size();branch++) {int row=0;for(String power:visible.get(branch)) {int index=SkillMenu.IDS.indexOf(power);var button=Button.builder(Component.translatable("power.legacyoftheforce."+power),b->minecraft.gameMode.handleInventoryButtonClick(menu.containerId,index)).bounds(leftPos+6+branch*columnWidth,topPos+35+row*step,primitives?imageWidth-18:columnWidth-5,Math.min(19,step-1)).build();addRenderableWidget(button);nodes.put(index,button);row++;}}
        int tabWidth=(imageWidth-16)/3;
        addRenderableWidget(Button.builder(Component.translatable("profile.legacyoftheforce.title"),b->{initialProfileApplied=true;profile=true;rebuildWidgets();}).bounds(leftPos+6,topPos+imageHeight-22,tabWidth-2,18).build());
        addRenderableWidget(Button.builder(Component.translatable("power.legacyoftheforce.show_tree"),b->{initialProfileApplied=true;profile=false;primitives=false;rebuildWidgets();}).bounds(leftPos+6+tabWidth,topPos+imageHeight-22,tabWidth-2,18).build());
        addRenderableWidget(Button.builder(Component.translatable("power.legacyoftheforce.show_practice"),b->{initialProfileApplied=true;profile=false;primitives=true;rebuildWidgets();}).bounds(leftPos+6+2*tabWidth,topPos+imageHeight-22,tabWidth-2,18).build());
        containerTick();
    }
    @Override protected void containerTick() {super.containerTick();
        if(!initialProfileApplied&&menu.openProfile()){initialProfileApplied=true;profile=true;rebuildWidgets();return;}
        for(var entry:nodes.entrySet()) {int id=entry.getKey(),state=menu.state(id);var button=entry.getValue();button.active=id<SkillMenu.LEARNABLE_COUNT&&state==1;var color=state==3?ChatFormatting.GREEN:state==2?ChatFormatting.YELLOW:state==1?ChatFormatting.AQUA:ChatFormatting.GRAY;button.setMessage(Component.translatable("power.legacyoftheforce."+SkillMenu.IDS.get(id)).withStyle(color));button.setTooltip(Tooltip.create((id>=SkillMenu.LEARNABLE_COUNT?Component.translatable("power.legacyoftheforce.primitive_node",menu.required(id)):Component.translatable("power.legacyoftheforce.node",menu.required(id),menu.cost(id),Component.translatable("power.legacyoftheforce.state_"+state))).append(Component.literal("\n")).append(Component.translatable("power.legacyoftheforce.mastery",menu.rank(id),menu.uses(id),menu.threshold(id)==0?Component.translatable("power.legacyoftheforce.mastery_max"):Component.literal(Integer.toString(menu.threshold(id))),menu.energyPercent(id)))));}}
    @Override protected void renderBg(GuiGraphics graphics,float partialTick,int mouseX,int mouseY) {graphics.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff142332);for(var entry:nodes.entrySet()) {var parent=nodes.get(menu.parent(entry.getKey()));if(parent==null||parent==entry.getValue())continue;var child=entry.getValue();int x1=parent.getX()+parent.getWidth()/2,y1=parent.getY()+parent.getHeight()/2,x2=child.getX()+child.getWidth()/2,y2=child.getY()+child.getHeight()/2;graphics.fill(Math.min(x1,x2),y1,Math.max(x1,x2)+1,y1+1,0xff557f9b);graphics.fill(x2,Math.min(y1,y2),x2+1,Math.max(y1,y2)+1,0xff557f9b);}}
    @Override protected void renderLabels(GuiGraphics graphics,int mouseX,int mouseY) {graphics.drawString(font,title,6,5,0xc9f5ff,false);
        if(menu.status()>0)graphics.drawString(font,menu.status()==1?"[+]":"[!]",imageWidth-24,5,menu.status()==1?0xa6efb3:0xffd085,false);graphics.drawString(font,Component.translatable("power.legacyoftheforce.header",menu.level(),menu.points(),menu.alignment()/10.0),6,16,0xd5e9e9,false);if(profile){
            var rows=profileRows();profileOffset=Math.clamp(profileOffset,0,Math.max(0,rows.size()-profileVisibleRows()));
            for(int index=0;index<profileVisibleRows()&&profileOffset+index<rows.size();index++) {
                var row=rows.get(profileOffset+index);graphics.drawString(font,row.text(),8,30+index*10,row.color(),false);
            }
            return;
        }
        int column=(imageWidth-16)/3;for(int branch=0;branch<(primitives?1:3);branch++)graphics.drawString(font,Component.translatable("power.legacyoftheforce.branch_"+(primitives?3:branch)),6+branch*column,26,0xa6d9ed,false);}
    private int profileVisibleRows(){return Math.max(1,(imageHeight-78)/10);}
    private List<ProfileRow> profileRows(){
        var rows=new ArrayList<ProfileRow>();
        var projection=ProgressHud.current();
        if(projection.isEmpty()||projection.get().unavailable()||menu.level()<1){
            appendProfile(rows,Component.translatable("hud.legacyoftheforce.unavailable"),0xffd085);return rows;
        }
        var snapshot=projection.get();
        appendProfile(rows,Component.translatable("profile.legacyoftheforce.experience",snapshot.xpInLevel(),snapshot.totalXpEarned()),0xd5e9e9);
        appendProfile(rows,Component.translatable("profile.legacyoftheforce.energy",Math.round(snapshot.forceEnergy()),Math.round(snapshot.maxForceEnergy())),0xa6d9ed);
        var bands=com.legacyoftheforce.core.api.AlignmentBand.values();
        var band=bands[Math.clamp(menu.orientation(),0,bands.length-1)];
        appendProfile(rows,Component.translatable("command.legacyoftheforce.orientation",Component.translatable("alignment.legacyoftheforce."+band.name().toLowerCase(Locale.ROOT))),0xd5e9e9);
        appendProfile(rows,Component.translatable("profile.legacyoftheforce.talents"),0xc9f5ff);
        int learned=0;
        for(int index=0;index<SkillMenu.IDS.size();index++){
            int state=menu.state(index);if(state<2)continue;learned++;
            var row=Component.literal(state==2?"[!] ":"[+] ").append(Component.translatable("power.legacyoftheforce."+SkillMenu.IDS.get(index)));
            if(state==2)row.append(" — ").append(Component.translatable("power.legacyoftheforce.state_2"));
            appendProfile(rows,row,state==2?0xffd085:0xa6efb3);
        }
        if(learned==0)appendProfile(rows,Component.translatable("profile.legacyoftheforce.none"),0xd5e9e9);
        appendProfile(rows,Component.translatable("profile.legacyoftheforce.journal_hint"),0xa6d9ed);
        return rows;
    }
    private void appendProfile(List<ProfileRow> rows,Component text,int color){
        for(var line:font.split(text,imageWidth-20))rows.add(new ProfileRow(line,color));
    }
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partialTick) {super.render(graphics,mouseX,mouseY,partialTick);renderTooltip(graphics,mouseX,mouseY);
        if(menu.status()>0&&mouseX>=leftPos+imageWidth-26&&mouseX<leftPos+imageWidth&&mouseY>=topPos+4&&mouseY<topPos+15)
            graphics.renderTooltip(font,Component.translatable("power.legacyoftheforce."+(menu.status()==1?"learned":"learn_failed")),mouseX,mouseY);
    }
}
