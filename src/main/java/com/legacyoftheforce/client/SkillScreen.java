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
    private int skillPage, skillPageCount=1;
    private ReadOnlyTextPane profileText;
    private boolean profileMetrics;
    private final Map<Integer,Button> nodes=new HashMap<>();
    public SkillScreen(SkillMenu menu,Inventory inventory,Component title) {super(menu,inventory,title);imageWidth=420;imageHeight=236;}
    @Override protected void init() {if(profileText!=null)profileOffset=profileText.offset();profileText=null;imageWidth=Math.min(420,width-8);imageHeight=Math.min(236,height-8);super.init();nodes.clear();int columnWidth=(imageWidth-16)/3;
        if(profile) {
            profileMetrics=imageWidth>=280&&imageHeight>=210;
            int metrics=profileMetrics?48:0;
            profileText=addRenderableWidget(new ReadOnlyTextPane(leftPos+6,topPos+30+metrics,imageWidth-12,imageHeight-78-metrics,Component.translatable("profile.legacyoftheforce.title")));
            profileText.setParagraphs(profileParagraphs());profileText.setOffset(profileOffset);
            int footer=topPos+imageHeight-43;
            addRenderableWidget(ReadOnlyTextPane.pageButton(false,()->profileText.pageBy(-1)).bounds(leftPos+6,footer,26,17).build());
            addRenderableWidget(ReadOnlyTextPane.pageButton(true,()->profileText.pageBy(1)).bounds(leftPos+36,footer,26,17).build());
            addRenderableWidget(HolographicButton.builder(Component.translatable("profile.legacyoftheforce.journal"),b->{if(minecraft.getConnection()!=null)minecraft.getConnection().sendCommand("lotf journal");})
                    .bounds(leftPos+68,footer,imageWidth-74,17).build());
        }
        var visible=primitives?List.of(com.legacyoftheforce.core.api.PrimitivePowerRules.PATHS):SkillMenu.BRANCHES;
        int maximumRows=visible.stream().mapToInt(List::size).max().orElse(1);
        int rows=Math.max(1,(imageHeight-62)/17);
        if(maximumRows>rows) rows=Math.max(1,(imageHeight-82)/17);
        skillPageCount=Math.max(1,(maximumRows+rows-1)/rows);skillPage=Math.clamp(skillPage,0,skillPageCount-1);
        if(!profile) {
            for(int branch=0;branch<visible.size();branch++) {
                var powers=visible.get(branch);int first=skillPage*rows;
                for(int row=0;row<rows&&first+row<powers.size();row++) {
                    String power=powers.get(first+row);int index=SkillMenu.IDS.indexOf(power);
                    var button=HolographicButton.builder(Component.translatable("power.legacyoftheforce."+power),b->minecraft.gameMode.handleInventoryButtonClick(menu.containerId,index))
                            .bounds(leftPos+6+branch*columnWidth,topPos+35+row*17,primitives?imageWidth-18:columnWidth-5,16).build();
                    addRenderableWidget(button);nodes.put(index,button);
                }
            }
            if(skillPageCount>1) {
                addRenderableWidget(ReadOnlyTextPane.pageButton(false,()->{skillPage=Math.max(0,skillPage-1);rebuildWidgets();}).bounds(leftPos+6,topPos+imageHeight-43,26,17).build());
                addRenderableWidget(ReadOnlyTextPane.pageButton(true,()->{skillPage=Math.min(skillPageCount-1,skillPage+1);rebuildWidgets();}).bounds(leftPos+36,topPos+imageHeight-43,26,17).build());
            }
        }
        int tabWidth=(imageWidth-16)/3;
        addRenderableWidget(HolographicButton.builder(Component.translatable("profile.legacyoftheforce.title"),b->{initialProfileApplied=true;profile=true;rebuildWidgets();}).bounds(leftPos+6,topPos+imageHeight-22,tabWidth-2,18).build());
        addRenderableWidget(HolographicButton.builder(Component.translatable("power.legacyoftheforce.show_tree"),b->{initialProfileApplied=true;profile=false;primitives=false;skillPage=0;rebuildWidgets();}).bounds(leftPos+6+tabWidth,topPos+imageHeight-22,tabWidth-2,18).build());
        addRenderableWidget(HolographicButton.builder(Component.translatable("power.legacyoftheforce.show_practice"),b->{initialProfileApplied=true;profile=false;primitives=true;skillPage=0;rebuildWidgets();}).bounds(leftPos+6+2*tabWidth,topPos+imageHeight-22,tabWidth-2,18).build());
        containerTick();
    }
    @Override protected void containerTick() {super.containerTick();
        if(!initialProfileApplied&&menu.openProfile()){initialProfileApplied=true;profile=true;rebuildWidgets();return;}
        if(profileText!=null)profileText.setParagraphs(profileParagraphs());
        for(var entry:nodes.entrySet()) {
            int id=entry.getKey(),state=menu.state(id);var button=entry.getValue();
            button.active=id<SkillMenu.LEARNABLE_COUNT&&state==1;
            var color=state==3?ChatFormatting.GREEN:state==2?ChatFormatting.YELLOW:state==1?ChatFormatting.AQUA:ChatFormatting.GRAY;
            button.setMessage(Component.translatable("power.legacyoftheforce."+SkillMenu.IDS.get(id)).withStyle(color));
            var tip=id>=SkillMenu.LEARNABLE_COUNT?Component.translatable("power.legacyoftheforce.primitive_node",menu.required(id))
                    :Component.translatable("power.legacyoftheforce.node",menu.required(id),menu.cost(id),Component.translatable("power.legacyoftheforce.state_"+state));
            int parent=menu.parent(id);
            if(parent>=0&&parent<SkillMenu.IDS.size())tip.append("\n").append(Component.translatable("power.legacyoftheforce.prerequisite",Component.translatable("power.legacyoftheforce."+SkillMenu.IDS.get(parent))));
            if(SkillMenu.IDS.get(id).equals("debris_shield"))tip.append("\n").append(Component.translatable("power.legacyoftheforce.debris_shield_help"));
            tip.append("\n").append(Component.translatable("power.legacyoftheforce.mastery",menu.rank(id),menu.uses(id),menu.threshold(id)==0?Component.translatable("power.legacyoftheforce.mastery_max"):Component.literal(Integer.toString(menu.threshold(id))),menu.energyPercent(id)));
            button.setTooltip(Tooltip.create(tip));
        }
    }
    @Override protected void renderBg(GuiGraphics graphics,float partialTick,int mouseX,int mouseY) {HolographicTheme.panel(graphics,leftPos,topPos,imageWidth,imageHeight);for(var entry:nodes.entrySet()) {var parent=nodes.get(menu.parent(entry.getKey()));if(parent==null||parent==entry.getValue())continue;var child=entry.getValue();int x1=parent.getX()+parent.getWidth()/2,y1=parent.getY()+parent.getHeight()/2,x2=child.getX()+child.getWidth()/2,y2=child.getY()+child.getHeight()/2;graphics.fill(Math.min(x1,x2),y1,Math.max(x1,x2)+1,y1+1,0xff557f9b);graphics.fill(x2,Math.min(y1,y2),x2+1,Math.max(y1,y2)+1,0xff557f9b);}}
    @Override protected void renderLabels(GuiGraphics graphics,int mouseX,int mouseY) {graphics.drawString(font,title,6,5,0xc9f5ff,false);
        if(menu.status()>0)graphics.drawString(font,menu.status()==1?"[+]":"[!]",imageWidth-24,5,menu.status()==1?0xa6efb3:0xffd085,false);graphics.drawString(font,Component.translatable("power.legacyoftheforce.header",menu.level(),menu.points(),menu.alignment()/10.0),6,16,0xd5e9e9,false);if(profile){
            if(profileMetrics)renderProfileMetrics(graphics);
            return;
        }
        int column=(imageWidth-16)/3;for(int branch=0;branch<(primitives?1:3);branch++)graphics.drawString(font,Component.translatable("power.legacyoftheforce.branch_"+(primitives?3:branch)),6+branch*column,26,0xa6d9ed,false);
        if(skillPageCount>1)graphics.drawString(font,Component.translatable("power.legacyoftheforce.page",skillPage+1,skillPageCount),72,imageHeight-38,0xd5e9e9,false);}
    private List<Component> profileParagraphs(){
        var rows=new ArrayList<Component>();
        var projection=ProgressHud.current();
        if(projection.isEmpty()||projection.get().unavailable()||menu.level()<1){
            appendProfile(rows,Component.translatable("hud.legacyoftheforce.unavailable"),0xffd085);return rows;
        }
        var snapshot=projection.get();
        appendProfile(rows,Component.translatable("profile.legacyoftheforce.experience",snapshot.xpInLevel(),snapshot.totalXpEarned()),0xd5e9e9);
        // Keep the numeric energy row in the narrated reading pane as well as the visual card.
        appendProfile(rows,Component.translatable("profile.legacyoftheforce.energy",Math.round(snapshot.forceEnergy()),Math.round(snapshot.maxForceEnergy())),0xa6d9ed);
        var bands=com.legacyoftheforce.core.api.AlignmentBand.values();
        var band=bands[Math.clamp(menu.orientation(),0,bands.length-1)];
        appendProfile(rows,Component.translatable("command.legacyoftheforce.orientation",Component.translatable("alignment.legacyoftheforce."+band.name().toLowerCase(Locale.ROOT)))
                .append(Component.literal(String.format(Locale.ROOT," (%+.1f)",menu.alignment()/10d))),0xd5e9e9);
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
    private void appendProfile(List<Component> rows,Component text,int color){
        rows.add(text.copy().withStyle(style->style.withColor(color)));
    }
    private void renderProfileMetrics(GuiGraphics g){
        int card=(imageWidth-20)/2,left=6,right=12+card;
        HolographicTheme.instrument(g,left,30,card,42);HolographicTheme.instrument(g,right,30,card,42);
        var projection=ProgressHud.current();
        if(projection.isEmpty()||projection.get().unavailable()||menu.level()<1){
            g.drawWordWrap(font,Component.translatable("hud.legacyoftheforce.unavailable"),left+6,36,card-12,HolographicTheme.GOLD);return;
        }
        var value=projection.get();
        g.drawString(font,Component.translatable("profile.legacyoftheforce.energy_title"),left+6,35,HolographicTheme.MUTED,false);
        g.drawString(font,Component.literal(Math.round(value.forceEnergy())+" / "+Math.round(value.maxForceEnergy())),left+6,49,HolographicTheme.TEXT,false);
        HolographicTheme.meter(g,left+6,63,card-12,4,value.forceEnergy()/value.maxForceEnergy(),HolographicTheme.CYAN);
        g.drawString(font,Component.translatable("profile.legacyoftheforce.alignment_title"),right+6,35,HolographicTheme.MUTED,false);
        g.drawString(font,Component.literal(String.format(Locale.ROOT,"%+.1f",menu.alignment()/10d)),right+6,49,HolographicTheme.TEXT,false);
        // Signed position with a visible neutral tick: the number and text also convey alignment.
        int track=card-12,x=right+6;g.fill(x,63,x+track,67,0xff071018);
        g.fill(x+track/2,62,x+track/2+1,68,HolographicTheme.MUTED);
        int marker=(int)Math.round((Math.clamp(menu.alignment(),-1000,1000)+1000)/2000d*(track-3));
        g.fill(x+marker,62,x+marker+3,68,HolographicTheme.GOLD);
    }
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partialTick) {super.render(graphics,mouseX,mouseY,partialTick);renderTooltip(graphics,mouseX,mouseY);
        if(menu.status()>0&&mouseX>=leftPos+imageWidth-26&&mouseX<leftPos+imageWidth&&mouseY>=topPos+4&&mouseY<topPos+15)
            graphics.renderTooltip(font,Component.translatable("power.legacyoftheforce."+(menu.status()==1?"learned":"learn_failed")),mouseX,mouseY);
    }
}
