package com.legacyoftheforce.client;

import com.legacyoftheforce.lightsaber.*;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.math.Axis;
import java.util.*;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import com.google.gson.JsonObject;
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
    private final int page,view,turn,zoom,packedLight;
    private int frames,minFps=Integer.MAX_VALUE,maxFps;
    private long drawNanos;

    private PrecisionItemGalleryScreen(int page,int view) {
        this(page,view,0,0);
    }
    private PrecisionItemGalleryScreen(int page,int view,int turn,int zoom) {
        this(page,view,turn,zoom,LightTexture.FULL_BRIGHT);
    }
    private PrecisionItemGalleryScreen(int page,int view,int turn,int zoom,int packedLight) {
        super(Component.literal("LOTF · precision item review"));
        this.view=view;this.turn=turn;this.zoom=zoom;this.packedLight=packedLight;samples=new ArrayList<>();
        BuiltInRegistries.ITEM.stream().filter(item->BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("legacyoftheforce"))
                .sorted(Comparator.comparing(item->BuiltInRegistries.ITEM.getKey(item).getPath()))
                .forEach(item->samples.add(new Sample(BuiltInRegistries.ITEM.getKey(item).getPath(),new ItemStack(item))));
        for(int color=0;color<8;color++) {
            var crystal=KyberData.natural(KyberKind.values()[Math.min(color,5)],new UUID(0,2000+color),.9,.9);
            if(color>=6) {
                var tag=crystal.tag();tag.putString("state",color==6?"corrupted":"purified");tag.putString("visibleColor",color==6?"red":"white");
                var history=new net.minecraft.nbt.CompoundTag();history.putInt("schemaVersion",1);history.putUUID("actor",new UUID(0,1));
                history.putLong("tick",0);history.putInt("corruptions",1);history.putInt("purifications",color==6?0:1);tag.put("ritualHistory",history);
                crystal=new KyberData(tag);
            }
            if(crystal.state().isEmpty())throw new IllegalStateException("Invalid review crystal fixture");
            var stack=new ItemStack(SaberContent.KYBER.get());stack.set(SaberContent.KYBER_DATA.get(),crystal);
            samples.add(new Sample("kyber · "+List.of("blue","yellow","green","orange","cyan","purple","red","white").get(color),stack));
        }
        for(var finish:SaberAppearance.Finish.values())for(int engraving=0;engraving<4;engraving++) {
            var appearance=SaberAppearance.original().withZone(SaberSlot.GRIP,finish,0x346e82).withEngraving(engraving);
            samples.add(new Sample("grip · "+finish.key()+" · "+engraving,
                    SaberFinishColors.part(SaberContent.id("grip_basic"),SaberSlot.GRIP,appearance)));
        }
        this.page=Math.floorMod(page,(samples.size()+perPage()-1)/perPage());
        inspectAllModels();
    }

    @SubscribeEvent public static void commands(RegisterClientCommandsEvent event) {
        if(!Boolean.getBoolean("lotf.validation.itemDesign"))return;
        event.getDispatcher().register(Commands.literal("lotf_item_review")
                .executes(ctx->open(0,0))
                .then(Commands.argument("page",IntegerArgumentType.integer(0,1024))
                        .executes(ctx->open(IntegerArgumentType.getInteger(ctx,"page"),0))));
    }
    private static int open(int page,int view) {
        var mc=Minecraft.getInstance();mc.execute(()->mc.setScreen(new PrecisionItemGalleryScreen(page,view)));return 1;
    }
    private static void open(int page,int view,int turn,int zoom) {
        var mc=Minecraft.getInstance();mc.execute(()->mc.setScreen(new PrecisionItemGalleryScreen(page,view,turn,zoom)));
    }
    private int perPage(){return zoom==0?6:1;}
    static PrecisionItemGalleryScreen review(int page,int view,int turn,int zoom){return new PrecisionItemGalleryScreen(page,view,turn,zoom);}
    static PrecisionItemGalleryScreen reviewLighting(int page,int view,int turn,int zoom,int light){return new PrecisionItemGalleryScreen(page,view,turn,zoom,light);}
    int totalPages(){return (samples.size()+5)/6;}
    int renderedFrames(){return frames;}
    int sampleIndex(String label){
        for(int i=0;i<samples.size();i++)if(samples.get(i).label().equals(label))return i;
        throw new IllegalArgumentException("Missing review sample: "+label);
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
        addRenderableWidget(Button.builder(Component.literal("←"),b->open(page-1,view,turn,zoom)).bounds(8,height-25,35,20).build());
        addRenderableWidget(Button.builder(Component.literal("→"),b->open(page+1,view,turn,zoom)).bounds(47,height-25,35,20).build());
        addRenderableWidget(Button.builder(Component.literal(CONTEXTS.get(view).name()),b->open(page,(view+1)%CONTEXTS.size(),turn,zoom))
                .bounds(87,height-25,Math.min(235,width-140),20).build());
        addRenderableWidget(Button.builder(Component.literal("Orbit +45°"),b->open(page,view,(turn+1)%8,zoom)).bounds(width-164,6,76,20).build());
        addRenderableWidget(Button.builder(Component.literal(zoom==0?"Detail":"Grid"),b->open(zoom==0?page*6:page/6,view,turn,1-zoom)).bounds(width-84,6,76,20).build());
        addRenderableWidget(Button.builder(Component.literal("×"),b->onClose()).bounds(width-38,height-25,30,20).build());
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void renderBackground(GuiGraphics graphics,int mouseX,int mouseY,float partialTick) {
        // This review paints its own background before the models. The default
        // Screen background would blur the already rendered equipment.
    }
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partialTick) {
        long start=System.nanoTime();
        graphics.fill(0,0,width,height,0xf00c121b);
        graphics.drawString(font,title,10,9,0xffd5e0e5);
        graphics.drawString(font,"PAGE "+page+" / "+((samples.size()+perPage()-1)/perPage()-1)+" · "+Minecraft.getInstance().getFps()+" FPS · previews",10,23,0xff8fa9b3);
        int columns=zoom==0?3:1,rows=zoom==0?2:1;
        int cw=(width-16)/columns,ch=(height-72)/rows;
        var context=CONTEXTS.get(view);
        for(int i=0;i<perPage()&&page*perPage()+i<samples.size();i++) {
            var sample=samples.get(page*perPage()+i);int x=8+i%columns*cw,y=38+i/columns*ch;
            graphics.fill(x+2,y+2,x+cw-2,y+ch-2,0xff1a252f);
            var pose=graphics.pose();pose.pushPose();
            try {
                pose.translate(x+cw/2f,y+(ch-22)/2f,150);
                pose.mulPose(Axis.YP.rotationDegrees(turn*45));
                if(context==ItemDisplayContext.GUI) {
                    float scale=Math.min(cw-16,ch-28)/21f;pose.scale(scale,scale,scale);graphics.renderItem(sample.stack(),-8,-8);
                } else {
                    float scale=Math.min(cw-20,ch-30);pose.scale(scale,-scale,scale);
                    pose.mulPose(Axis.XP.rotationDegrees(20));pose.mulPose(Axis.YP.rotationDegrees(-25));
                    Minecraft.getInstance().getItemRenderer().renderStatic(Minecraft.getInstance().player,sample.stack(),context,
                            context==ItemDisplayContext.FIRST_PERSON_LEFT_HAND,pose,graphics.bufferSource(),Minecraft.getInstance().level,
                            packedLight,OverlayTexture.NO_OVERLAY,0);
                    graphics.flush();
                }
            } finally {pose.popPose();}
            graphics.drawCenteredString(font,font.plainSubstrByWidth(sample.label(),cw-10),x+cw/2,y+ch-16,0xffd5e0e5);
        }
        super.render(graphics,mouseX,mouseY,partialTick);
        graphics.flush();drawNanos+=System.nanoTime()-start;frames++;
        int fps=Minecraft.getInstance().getFps();minFps=Math.min(minFps,fps);maxFps=Math.max(maxFps,fps);
        if(frames==240)writeMetrics();
    }
    private void writeMetrics() {
        var report=new JsonObject();report.addProperty("scope","240 native gallery frames; CPU submission, not GPU benchmark or gameplay validation");
        report.addProperty("page",page);report.addProperty("context",CONTEXTS.get(view).name());report.addProperty("orbitDegrees",turn*45);
        report.addProperty("detail",zoom!=0);report.addProperty("frames",frames);report.addProperty("minDisplayedFps",minFps);report.addProperty("maxDisplayedFps",maxFps);
        report.addProperty("packedLight",packedLight);report.addProperty("profile",ClientConfig.PROFILE.get().name());
        report.addProperty("meanCpuSubmissionMs",drawNanos/1e6/frames);
        try {
            var path=Minecraft.getInstance().gameDirectory.toPath().resolve("validation/item-review-metrics.jsonl");
            Files.createDirectories(path.getParent());Files.writeString(path,report+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        } catch(java.io.IOException error){throw new IllegalStateException("Cannot persist review metrics",error);}
    }
}
