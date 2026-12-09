package com.legacyoftheforce.planets;

import java.util.*;
import java.util.function.Supplier;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** Ordinary, mineable construction materials; decorative geodes are never rare kyber. */
public final class PlanetTerrainBlocks {
    private static final Map<String,Supplier<? extends Block>> BLOCKS=new LinkedHashMap<>();
    private static final List<Supplier<BlockItem>> ITEMS=new ArrayList<>();
    static {
        for(String name:List.of("ilum_glacier_stone","ilum_rime","ilum_veined_ice",
                "tatooine_dune_crust","tatooine_strata","tatooine_ochre_rock",
                "endor_forest_humus","endor_rootstone","mustafar_ash_crust","mustafar_obsidian_strata",
                "mustafar_emberstone","dagobah_peat","dagobah_rootstone","jedha_sacred_stone",
                "jedha_strata","jedha_windstone")) add(name,false,false,false);
        add("endor_redwood",true,false,false);add("dagobah_gnarled_wood",true,false,false);
        add("endor_canopy",false,true,false);add("dagobah_canopy",false,true,false);
        for(String name:List.of("ilum_glow_geode","endor_lantern_fern","dagobah_shelf_fungus","tatooine_desert_spine"))
            add(name,false,false,true);
    }
    private static void add(String name,boolean wood,boolean leaves,boolean detail){
        var properties=BlockBehaviour.Properties.of().strength(leaves||detail?.3f:wood?2.5f:2f)
                .sound(leaves||detail?SoundType.AZALEA_LEAVES:wood?SoundType.WOOD:SoundType.STONE);
        if(leaves||detail)properties.noOcclusion();
        if(!leaves&&!detail&&!wood&&!name.endsWith("crust")&&!name.endsWith("humus")&&!name.endsWith("peat"))properties.requiresCorrectToolForDrops();
        if(name.equals("ilum_veined_ice"))properties.friction(.98f);
        if(detail)properties.noCollission().lightLevel(state->name.contains("spine")?0:5);
        if(name.equals("mustafar_emberstone"))properties.lightLevel(state->3);
        Supplier<? extends Block> block=wood?PlanetContent.BLOCKS.register(name,()->new RotatedPillarBlock(properties)):
                leaves?PlanetContent.BLOCKS.register(name,()->new CanopyBlock(properties)):
                PlanetContent.BLOCKS.register(name,()->new Block(properties));
        BLOCKS.put(name,block);
        ITEMS.add(PlanetContent.ITEMS.register(name,()->new BlockItem(block.get(),new Item.Properties())));
    }
    public static BlockState state(String name){return BLOCKS.get(name).get().defaultBlockState();}
    public static boolean is(BlockState state,String name){return state.is(BLOCKS.get(name).get());}
    public static void bootstrap(){} // Forces registration before the deferred registers bind.
    public static void creative(net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent event){
        if(event.getTabKey().equals(CreativeModeTabs.NATURAL_BLOCKS))ITEMS.forEach(item->event.accept(item.get()));
    }
    private static final class CanopyBlock extends Block {
        CanopyBlock(BlockBehaviour.Properties properties){super(properties);}
        @Override public boolean skipRendering(BlockState state,BlockState adjacent,net.minecraft.core.Direction side){
            return adjacent.is(this)||super.skipRendering(state,adjacent,side);
        }
    }
    private PlanetTerrainBlocks(){}
}
