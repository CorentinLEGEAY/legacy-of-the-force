package com.legacyoftheforce.client;

import com.legacyoftheforce.planets.GalacticTerminalMenu;
import com.legacyoftheforce.planets.PlanetId;
import com.legacyoftheforce.planets.TravelService;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Selection only changes the server cursor; travel requires a separate, explicit confirmation. */
public final class GalacticTerminalScreen extends AbstractContainerScreen<GalacticTerminalMenu> {
    private Button discover, outward, home;
    private final List<Button> destinations = new ArrayList<>();
    private PlanetId shown;
    private int confirmation = -1, confirmedCost;
    private long confirmationUntil;
    public GalacticTerminalScreen(GalacticTerminalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 320; imageHeight = 226; inventoryLabelX = 79; inventoryLabelY = 134;
    }
    private void click(int button) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button); }
    private void select(PlanetId planet) { confirmation=-1; click(110+planet.ordinal()); }
    private void travel(int action) {
        if (confirmation==action && shown==menu.selectedPlanet() && confirmedCost==menu.cost()
                && System.nanoTime()<confirmationUntil) {
            confirmation=-1;
            click(action);
        } else {
            confirmation=action; confirmedCost=menu.cost(); shown=menu.selectedPlanet();
            confirmationUntil=System.nanoTime()+10_000_000_000L;
        }
        updateButtons();
    }
    @Override protected void init() {
        super.init(); destinations.clear(); confirmation=-1; shown=menu.selectedPlanet();
        for (var planet:PlanetId.values()) destinations.add(addRenderableWidget(Button.builder(name(planet),b->select(planet))
                .bounds(leftPos+8,topPos+24+planet.ordinal()*18,94,16).build()));
        discover=addRenderableWidget(Button.builder(Component.translatable("travel.legacyoftheforce.decode"),b->click(2))
                .bounds(leftPos+110,topPos+98,96,16).build());
        outward=addRenderableWidget(Button.builder(Component.empty(),b->travel(0)).bounds(leftPos+212,topPos+98,100,16).build());
        home=addRenderableWidget(Button.builder(Component.empty(),b->travel(1)).bounds(leftPos+110,topPos+118,202,16).build());
        discover.setTooltip(Tooltip.create(Component.translatable("travel.legacyoftheforce.help")));
        updateButtons();
    }
    private static Component name(PlanetId planet) { return Component.translatable("travel.legacyoftheforce.planet_"+planet.key()); }
    @Override protected void containerTick() {
        super.containerTick();
        if (shown!=menu.selectedPlanet() || confirmedCost!=menu.cost() || System.nanoTime()>=confirmationUntil) confirmation=-1;
        shown=menu.selectedPlanet(); updateButtons();
    }
    private void updateButtons() {
        discover.active=!menu.known();
        outward.active=menu.known()&&menu.available()&&menu.atHome();
        home.active=menu.credit()&&menu.atPlanet();
        if ((confirmation==0&&!outward.active)||(confirmation==1&&!home.active)) confirmation=-1;
        outward.setMessage(Component.translatable("travel.legacyoftheforce."+(confirmation==0?"confirm":"depart")));
        home.setMessage(Component.translatable("travel.legacyoftheforce."+(confirmation==1?"confirm_return":"return")));
        outward.setTooltip(Tooltip.create(Component.translatable("travel.legacyoftheforce.confirm_cost",menu.cost())));
        home.setTooltip(Tooltip.create(Component.translatable("travel.legacyoftheforce.confirm_home")));
        for (var planet:PlanetId.values()) {
            var button=destinations.get(planet.ordinal());
            button.setMessage(Component.literal(planet==menu.selectedPlanet()?"> ":"").append(name(planet)).append(menu.known(planet)?"":" [?]"));
            button.setTooltip(Tooltip.create(menu.known(planet)?Component.translatable("travel.legacyoftheforce.info_"+planet.key())
                    :Component.translatable("travel.legacyoftheforce.unknown_details")));
        }
    }
    @Override protected void renderBg(GuiGraphics graphics,float partialTick,int mouseX,int mouseY) {
        graphics.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff142332);
        graphics.fill(leftPos+106,topPos+20,leftPos+314,topPos+95,0xff1d3344);
        for (var slot:menu.slots) {
            graphics.fill(leftPos+slot.x-1,topPos+slot.y-1,leftPos+slot.x+17,topPos+slot.y+17,0xff263c4b);
            graphics.fill(leftPos+slot.x,topPos+slot.y,leftPos+slot.x+16,topPos+slot.y+16,0xff52687a);
        }
    }
    private Component statusText() {
        String key=menu.status()==TravelService.Result.READY
                ?menu.atPlanet()&&menu.credit()?"ready_return":!menu.available()?"unavailable":"ready"
                :menu.status().name().toLowerCase(java.util.Locale.ROOT);
        return Component.translatable("travel.legacyoftheforce."+key);
    }
    private Component details() {
        return Component.translatable(menu.known()?"travel.legacyoftheforce.info_"+menu.selectedPlanet().key():"travel.legacyoftheforce.unknown_details");
    }
    @Override protected void renderLabels(GuiGraphics graphics,int mouseX,int mouseY) {
        graphics.drawString(font,Component.translatable("travel.legacyoftheforce.map_title"),8,6,0xc9f5ff,false);
        var cost=menu.atPlanet()&&menu.credit()?Component.translatable("travel.legacyoftheforce.return_reserved")
                :Component.translatable("travel.legacyoftheforce.cost",menu.cost());
        graphics.drawString(font,font.plainSubstrByWidth(cost.getString(),202),110,6,0xd5e9e9,false);
        graphics.drawString(font,name(menu.selectedPlanet()),110,24,0xc9f5ff,false);
        int y=38;
        for(var line:font.split(details(),196)) { if(y>56)break; graphics.drawString(font,line,110,y,0xd5e9e9,false);y+=9; }
        if(menu.known()) {
            int count=(menu.defeated(menu.selectedPlanet(),false)?1:0)+(menu.defeated(menu.selectedPlanet(),true)?1:0);
            graphics.drawString(font,Component.translatable("travel.legacyoftheforce.victories",count),110,70,0xd5e9e9,false);
        }
        graphics.drawString(font,font.plainSubstrByWidth(statusText().getString(),196),110,84,0xffd085,false);
        graphics.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0xd5e9e9,false);
    }
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partialTick) {
        super.render(graphics,mouseX,mouseY,partialTick);renderTooltip(graphics,mouseX,mouseY);
        if(mouseX>=leftPos+110&&mouseX<leftPos+312&&mouseY>=topPos+20&&mouseY<topPos+95) {
            var lines=new ArrayList<net.minecraft.util.FormattedCharSequence>();
            lines.addAll(font.split(details(),Math.max(120,Math.min(260,width-24))));
            if(menu.known()) for(boolean dark:new boolean[]{false,true})
                lines.addAll(font.split(Component.literal(menu.defeated(menu.selectedPlanet(),dark)?"[+] ":"[ ] ")
                        .append(Component.translatable("entity.legacyoftheforce."+menu.selectedPlanet().bossId(dark).getPath())),260));
            lines.addAll(font.split(statusText(),260));
            graphics.renderTooltip(font,lines,Optional.empty(),mouseX,mouseY);
        }
    }
}
