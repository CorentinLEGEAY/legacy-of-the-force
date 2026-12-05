package com.legacyoftheforce.client;

import com.legacyoftheforce.lightsaber.*;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.math.Axis;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

/** Local render fixtures only. No inventory, world, packet, recipe or saved state is changed. */
@EventBusSubscriber(modid="legacyoftheforce", value=Dist.CLIENT)
public final class PrecisionItemGalleryScreen extends Screen {
    private record Sample(String label, ItemStack stack) {}
    private static final List<ItemDisplayContext> CONTEXTS=List.of(ItemDisplayContext.GUI,
            ItemDisplayContext.FIXED,ItemDisplayContext.GROUND,
            ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,ItemDisplayContext.FIRST_PERSON_LEFT_HAND);
    private final List<Sample> samples;
    private final int page,view;

    private PrecisionItemGalleryScreen(int page,int view) {
        super(Component.literal("LOTF · precision item review"));
        this.view=view; samples=new ArrayList<>();
        BuiltInRegistries.ITEM.stream().filter(item->BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("legacyoftheforce"))
                .sorted(Comparator.comparing(item->BuiltInRegistries.ITEM.getKey(item).getPath()))
                .forEach(item->samples.add(new Sample(BuiltInRegistries.ITEM.getKey(item).getPath(),new ItemStack(item))));
        for(var finish:SaberAppearance.Finish.values())for(int engraving=0;engraving<4;engraving++) {
            var appearance=SaberAppearance.original().withZone(SaberSlot.GRIP,finish,0x346e82).withEngraving(engraving);
            samples.add(new Sample("grip · "+finish.key()+" · "+engraving,
                    SaberFinishColors.part(SaberContent.id("grip_basic"),SaberSlot.GRIP,appearance)));
        }
        this.page=Math.floorMod(page,(samples.size()+5)/6);
        inspectAllModels();
    }

    @SubscribeEvent public static void commands(RegisterClientCommandsEvent event) {
        if(!Boolean.getBoolean("lotf.validation.itemDesign"))return;
        event.getDispatcher().register(Commands.literal("lotf_item_review")
                .executes(ctx->open(0,0))
                .then(Commands.argument("page",IntegerArgumentType.integer(0,100))
                        .executes(ctx->open(IntegerArgumentType.getInteger(ctx,"page"),0))));
    }
    private static int open(int page,int view) {
        var mc=Minecraft.getInstance();mc.execute(()->mc.setScreen(new PrecisionItemGalleryScreen(page,view)));return 1;
    }
    private void inspectAllModels() {
        var mc=Minecraft.getInstance();
        for(var sample:samples) {
            var model=mc.getItemRenderer().getModel(sample.stack(),mc.level,mc.player,0);
            if(model==mc.getModelManager().getMissingModel())throw new IllegalStateException("Missing review model: "+sample.label());
            var directions=new ArrayList<Direction>(Arrays.asList(Direction.values()));directions.add(null);
            for(var side:directions)for(var quad:model.getQuads(null,side,RandomSource.create(0)))
                if(quad.getSprite().contents().name().equals(MissingTextureAtlasSprite.getLocation()))
                    throw new IllegalStateException("Missing review texture: "+sample.label());
        }
    }
    @Override protected void init() {
        addRenderableWidget(Button.builder(Component.literal("←"),b->open(page-1,view)).bounds(8,height-25,35,20).build());
        addRenderableWidget(Button.builder(Component.literal("→"),b->open(page+1,view)).bounds(47,height-25,35,20).build());
        addRenderableWidget(Button.builder(Component.literal(CONTEXTS.get(view).name()),b->open(page,(view+1)%CONTEXTS.size()))
                .bounds(87,height-25,Math.min(235,width-140),20).build());
        addRenderableWidget(Button.builder(Component.literal("×"),b->onClose()).bounds(width-38,height-25,30,20).build());
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void renderBackground(GuiGraphics graphics,int mouseX,int mouseY,float partialTick) {
        // This review paints its own background before the models. The default
        // Screen background would blur the already rendered equipment.
    }
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partialTick) {
        graphics.fill(0,0,width,height,0xf00c121b);
        graphics.drawString(font,title,10,9,0xffd5e0e5);
        graphics.drawString(font,"PAGE "+page+" / "+((samples.size()+5)/6-1)+" · local previews",10,23,0xff8fa9b3);
        int cw=(width-16)/3,ch=(height-72)/2;
        var context=CONTEXTS.get(view);
        for(int i=0;i<6&&page*6+i<samples.size();i++) {
            var sample=samples.get(page*6+i);int x=8+i%3*cw,y=38+i/3*ch;
            graphics.fill(x+2,y+2,x+cw-2,y+ch-2,0xff1a252f);
            var pose=graphics.pose();pose.pushPose();
            try {
                pose.translate(x+cw/2f,y+(ch-22)/2f,150);
                if(context==ItemDisplayContext.GUI) {
                    float scale=Math.min(cw-16,ch-28)/21f;pose.scale(scale,scale,scale);graphics.renderItem(sample.stack(),-8,-8);
                } else {
                    float scale=Math.min(cw-20,ch-30);pose.scale(scale,-scale,scale);
                    pose.mulPose(Axis.XP.rotationDegrees(20));pose.mulPose(Axis.YP.rotationDegrees(-25));
                    Minecraft.getInstance().getItemRenderer().renderStatic(Minecraft.getInstance().player,sample.stack(),context,
                            context==ItemDisplayContext.FIRST_PERSON_LEFT_HAND,pose,graphics.bufferSource(),Minecraft.getInstance().level,
                            LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,0);
                    graphics.flush();
                }
            } finally {pose.popPose();}
            graphics.drawCenteredString(font,font.plainSubstrByWidth(sample.label(),cw-10),x+cw/2,y+ch-16,0xffd5e0e5);
        }
        super.render(graphics,mouseX,mouseY,partialTick);
    }
}
