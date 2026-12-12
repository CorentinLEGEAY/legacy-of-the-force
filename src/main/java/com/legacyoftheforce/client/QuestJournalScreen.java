package com.legacyoftheforce.client;

import com.legacyoftheforce.quests.QuestJournalMenu;
import java.util.ArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class QuestJournalScreen extends AbstractContainerScreen<QuestJournalMenu> {
    private int filter;
    private ReadOnlyTextPane text;
    public QuestJournalScreen(QuestJournalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title); imageWidth = 300; imageHeight = 228;
    }
    @Override protected void init() {
        int previous = text == null ? 0 : text.offset();
        imageWidth=Math.min(320,width-8); imageHeight=Math.min(250,height-8); super.init();
        text=addRenderableWidget(new ReadOnlyTextPane(leftPos+8,topPos+25,imageWidth-16,imageHeight-56,title));
        var paragraphs=new ArrayList<Component>(); int section=0;
        for (var line : menu.lines()) {
            if(line.key().startsWith("quest.legacyoftheforce.section_")&&!line.key().equals("quest.legacyoftheforce.section_empty"))
                try { section=Integer.parseInt(line.key().substring(line.key().lastIndexOf('_')+1)); }
                catch(NumberFormatException ignored) {}
            if(filter!=0&&section!=0&&section!=filter)continue;
            var prefix=line.status()==0?"":line.status()==1?"☐ ":"✓ ";
            paragraphs.add(Component.literal(prefix).append(Component.translatable(line.key()))
                    .withStyle(line.status()==2?ChatFormatting.GREEN:line.status()==1?ChatFormatting.YELLOW:ChatFormatting.WHITE));
            paragraphs.add(Component.empty());
        }
        text.setParagraphs(paragraphs); text.setOffset(previous);
        int footer=topPos+imageHeight-25;
        addRenderableWidget(ReadOnlyTextPane.pageButton(false,()->text.pageBy(-1)).bounds(leftPos+8,footer,28,18).build());
        addRenderableWidget(ReadOnlyTextPane.pageButton(true,()->text.pageBy(1)).bounds(leftPos+40,footer,28,18).build());
        addRenderableWidget(HolographicButton.builder(Component.translatable("quest.legacyoftheforce.filter_"+filter),button->{
            filter=(filter+1)%4; text.setOffset(0); rebuildWidgets();
        }).bounds(leftPos+72,footer,Math.max(30,imageWidth-144),18).build());
        addRenderableWidget(HolographicButton.builder(Component.translatable("gui.done"),button->onClose())
                .bounds(leftPos+imageWidth-64,footer,56,18).build());
    }
    @Override protected void renderBg(GuiGraphics graphics,float partialTick,int mouseX,int mouseY) {
        HolographicTheme.panel(graphics,leftPos,topPos,imageWidth,imageHeight);
    }
    @Override protected void renderLabels(GuiGraphics graphics,int mouseX,int mouseY) {
        graphics.drawString(font,title,10,7,0xc9f5ff,false);
    }
}
