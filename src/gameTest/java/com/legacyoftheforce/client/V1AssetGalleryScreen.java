package com.legacyoftheforce.client;

import com.legacyoftheforce.bosses.BossKind;
import com.legacyoftheforce.bosses.IlumBossEntity;
import com.legacyoftheforce.lightsaber.*;
import com.mojang.math.Axis;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;

/** Native preview fixtures only: nothing is inserted into a level, inventory, attachment or network packet. */
final class V1AssetGalleryScreen extends Screen {
    static final int PAGES=17;
    static final List<String> STATIONS=List.of("galactic_terminal","saber_workshop","speeder_garage","crystal_inspector","speeder_charger","equipment_display","kinetic_receiver");
    static final List<String> MATERIALS=List.of("ilum_frost_alloy","tatooine_silica","endor_resin","mustafar_slag","dagobah_essence","jedha_relic_dust");
    private record Sample(String key,ItemStack stack){}
    private final int page;private final List<Sample> samples=new ArrayList<>();private final List<LivingEntity> bosses=new ArrayList<>();
    private final ItemDisplayContext context;private final CompoundTag observed=new CompoundTag();
    V1AssetGalleryScreen(int page){
        super(Component.literal("Legacy of the Force · asset review"));if(page<0||page>=PAGES)throw new IllegalArgumentException("Gallery page out of range");this.page=page;
        context=switch(page){case 0,1,2->ItemDisplayContext.GUI;case 6,9->ItemDisplayContext.GROUND;
            case 7,10->ItemDisplayContext.FIRST_PERSON_LEFT_HAND;case 8,11->ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;default->ItemDisplayContext.FIXED;};
        if(page==0||page==4)for(var name:STATIONS)samples.add(new Sample(name,item(name)));
        else if(page==2||page==6)for(var name:MATERIALS)samples.add(new Sample(name,item(name)));
        else if(Set.of(1,5,9,10,11).contains(page))for(int color=0;color<8;color++){var stack=new ItemStack(SaberContent.KYBER.get());stack.set(SaberContent.KYBER_DATA.get(),crystal(color,false));samples.add(new Sample(List.of("blue","yellow","green","orange","cyan","purple","red","white").get(color),stack));}
        else if(page==12||page==13){
            for(var kind:List.of(BossKind.GUARDIAN,BossKind.FROST_LORD)){
                var entity=BuiltInRegistries.ENTITY_TYPE.get(kind.id()).create(Minecraft.getInstance().level);
                if(!(entity instanceof IlumBossEntity living)||!(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(living) instanceof IlumBossRenderer))throw new IllegalStateException("Missing native boss renderer fixture");bosses.add(living);
            }
        }else for(var type:SaberType.values()){
            var data=SaberContent.defaultDesign(type);var tag=data.tag();tag.putUUID("saberId",new UUID(0,100+type.ordinal()));
            data=new SaberData(tag).withCrystal(crystal(type.ordinal(),true)).withActive(true);
            var stack=new ItemStack(SaberContent.SABER.get());stack.set(SaberContent.ASSEMBLY.get(),data);samples.add(new Sample(type.key(),stack));
        }
        inspectModels();
    }
    private static ItemStack item(String name){var item=BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("legacyoftheforce",name));if(item==Items.AIR)throw new IllegalStateException("Missing preview item "+name);return new ItemStack(item);}
    private static KyberData crystal(int color,boolean awakened){
        var data=KyberData.natural(KyberKind.values()[Math.min(color,5)],new UUID(0,1000+color),.9,.9);var tag=data.tag();
        if(awakened)tag.putInt("bondLevel",1);
        if(color>=6){
            tag.putString("state",color==6?"corrupted":"purified");tag.putString("visibleColor",color==6?"red":"white");
            var history=new CompoundTag();history.putInt("schemaVersion",1);history.putUUID("actor",new UUID(0,1));history.putLong("tick",0);history.putInt("corruptions",1);history.putInt("purifications",color==6?0:1);tag.put("ritualHistory",history);
        }
        var result=new KyberData(tag);if(result.state().isEmpty())throw new IllegalStateException("Invalid declared preview crystal");return result;
    }
    private void inspectModels(){
        var mc=Minecraft.getInstance();var rows=new ListTag();var crystalModels=Collections.newSetFromMap(new IdentityHashMap<net.minecraft.client.resources.model.BakedModel,Boolean>());
        for(var sample:samples){
            var model=mc.getItemRenderer().getModel(sample.stack(),mc.level,mc.player,0);
            if(model==mc.getModelManager().getMissingModel())throw new IllegalStateException("Missing baked model: "+sample.key());
            int quads=0;var directions=new ArrayList<Direction>(Arrays.asList(Direction.values()));directions.add(null);
            for(var direction:directions)for(var quad:model.getQuads(null,direction,RandomSource.create(0))){
                if(quad.getSprite().contents().name().equals(MissingTextureAtlasSprite.getLocation()))throw new IllegalStateException("Missing baked texture: "+sample.key());quads++;
            }
            if(sample.stack().is(SaberContent.KYBER.get()))crystalModels.add(model);
            var row=new CompoundTag();row.putString("key",sample.key());row.putString("item",BuiltInRegistries.ITEM.getKey(sample.stack().getItem()).toString());row.putString("bakedClass",model.getClass().getName());row.putInt("quads",quads);row.putBoolean("customRenderer",model.isCustomRenderer());rows.add(row);
        }
        if(!crystalModels.isEmpty()&&crystalModels.size()!=8)throw new IllegalStateException("Eight actual crystal override models required");
        observed.putInt("page",page);observed.putString("context",context.name());observed.put("models",rows);observed.putInt("bosses",bosses.size());
    }
    CompoundTag observed(){return observed.copy();}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partialTick){
        graphics.fill(0,0,width,height,0xff101c27);graphics.drawCenteredString(font,title,width/2,10,0xffdaeaf0);
        graphics.drawCenteredString(font,"Native models · "+context.name()+" · page "+page,width/2,24,0xff9bb9c5);
        if(!bosses.isEmpty()){
            for(int i=0;i<bosses.size();i++){
                int left=12+i*(width/2),right=(i+1)*(width/2)-12;
                InventoryScreen.renderEntityInInventoryFollowsAngle(graphics,left,50,right,height-35,(height-100)/3,.1f,page==13?.8f:0,0,bosses.get(i));
                graphics.drawCenteredString(font,bosses.get(i).getDisplayName(),(left+right)/2,height-30,0xffd5e6e9);
            }
        }else{
            int columns=4,rows=(samples.size()+columns-1)/columns,cellWidth=(width-24)/columns,cellHeight=(height-75)/rows;
            for(int i=0;i<samples.size();i++){
                int left=12+i%columns*cellWidth,top=43+i/columns*cellHeight,cx=left+cellWidth/2,cy=top+(cellHeight-30)/2;
                graphics.fill(left+2,top+2,left+cellWidth-2,top+cellHeight-2,0xff1a2a35);
                var sample=samples.get(i);var pose=graphics.pose();pose.pushPose();
                try{
                    pose.translate(cx,cy,150);
                    if(context==ItemDisplayContext.GUI){float scale=Math.min(cellWidth,cellHeight-28)/21f;pose.scale(scale,scale,scale);graphics.renderItem(sample.stack(),-8,-8);}
                    else{
                        float scale=sample.stack().is(SaberContent.SABER.get())?(cellHeight-30)/2.4f:cellHeight-35;
                        pose.scale(scale,-scale,scale);pose.mulPose(Axis.XP.rotationDegrees(20));pose.mulPose(Axis.YP.rotationDegrees(-25));
                        Minecraft.getInstance().getItemRenderer().renderStatic(Minecraft.getInstance().player,sample.stack(),context,
                                context==ItemDisplayContext.FIRST_PERSON_LEFT_HAND,pose,graphics.bufferSource(),Minecraft.getInstance().level,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,0);
                        graphics.flush();
                    }
                }finally{pose.popPose();}
                graphics.drawCenteredString(font,sample.key(),cx,top+cellHeight-25,0xffd5e6e9);
            }
        }
        graphics.drawCenteredString(font,"Preview fixtures only · no server items · "+ClientConfig.PROFILE.get(),width/2,height-13,0xff8aadb9);
    }
}
