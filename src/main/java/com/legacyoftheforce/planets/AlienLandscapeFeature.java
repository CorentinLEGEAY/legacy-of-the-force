package com.legacyoftheforce.planets;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/** Fresh-generation decoration only. Every read/write stays inside the generation chunk. */
public final class AlienLandscapeFeature extends Feature<AlienLandscapeFeature.Settings> {
    private static final org.slf4j.Logger LOGGER=com.mojang.logging.LogUtils.getLogger();
    public record Settings(String planet,int landmarkChance,int maximumHeight,int detailAttempts,int structureChance,int foundationDepth) implements FeatureConfiguration {
        public Settings(String planet,int landmarkChance,int maximumHeight,int detailAttempts){this(planet,landmarkChance,maximumHeight,detailAttempts,18,8);}
        public Settings(String planet,int landmarkChance,int maximumHeight,int detailAttempts,int structureChance){this(planet,landmarkChance,maximumHeight,detailAttempts,structureChance,8);}
        public static final Codec<Settings> CODEC=RecordCodecBuilder.<Settings>create(instance->instance.group(
                Codec.STRING.validate(value->java.util.Arrays.stream(PlanetId.values()).anyMatch(p->p.key().equals(value))?
                        DataResult.success(value):DataResult.error(()->"Unknown planet: "+value)).fieldOf("planet").forGetter(Settings::planet),
                Codec.intRange(1,64).fieldOf("landmark_chance").forGetter(Settings::landmarkChance),
                Codec.intRange(8,36).fieldOf("maximum_height").forGetter(Settings::maximumHeight),
                Codec.intRange(0,32).fieldOf("detail_attempts").forGetter(Settings::detailAttempts),
                Codec.intRange(0,128).optionalFieldOf("structure_chance",18).forGetter(Settings::structureChance),
                Codec.intRange(1,16).optionalFieldOf("maximum_foundation_depth",8).forGetter(Settings::foundationDepth)).apply(instance,Settings::new));
    }
    public AlienLandscapeFeature(){super(Settings.CODEC);}
    @Override public boolean place(FeaturePlaceContext<Settings> context){
        var world=context.level();var chunk=new ChunkPos(context.origin());var cfg=context.config();var random=context.random();
        // /place feature also supplies a WorldGenLevel, backed by an existing ServerLevel.
        // Only a genuine generation region may rewrite the fresh terrain palette or terrace it.
        if(!(world instanceof net.minecraft.server.level.WorldGenRegion))return false;
        // Existing structure starts/references reserve their entire chunks. No neighbor loads.
        if(chunk.x==0&&chunk.z==0||!world.getChunk(chunk.x,chunk.z,ChunkStatus.STRUCTURE_REFERENCES).getAllReferences().isEmpty())return false;
        String planet=cfg.planet();int ox=chunk.getMinBlockX(),oz=chunk.getMinBlockZ();int[] ground=new int[256];
        String top=switch(planet){case "ilum"->"ilum_rime";case "tatooine"->"tatooine_dune_crust";case "endor"->"endor_forest_humus";
            case "mustafar"->"mustafar_ash_crust";case "dagobah"->"dagobah_peat";default->"jedha_windstone";};
        var pos=new BlockPos.MutableBlockPos();
        for(int x=0;x<16;x++)for(int z=0;z<16;z++){
            int height=world.getHeight(Heightmap.Types.WORLD_SURFACE_WG,ox+x,oz+z)-1;ground[x*16+z]=height;
            boolean floor=false;
            for(int y=height;y>=Math.max(world.getMinBuildHeight()+1,height-52);y--){
                pos.set(ox+x,y,oz+z);var state=world.getBlockState(pos);
                if(state.isAir())continue;
                if(state.is(BlockTags.LOGS)&& (planet.equals("endor")||planet.equals("dagobah"))){
                    var wood=PlanetTerrainBlocks.state(planet.equals("endor")?"endor_redwood":"dagobah_gnarled_wood");
                    if(state.hasProperty(RotatedPillarBlock.AXIS))wood=wood.setValue(RotatedPillarBlock.AXIS,state.getValue(RotatedPillarBlock.AXIS));
                    world.setBlock(pos,wood,2);continue;
                }
                if(state.is(BlockTags.LEAVES)&&(planet.equals("endor")||planet.equals("dagobah"))){
                    world.setBlock(pos,PlanetTerrainBlocks.state(planet+"_canopy"),2);continue;
                }
                if(state.canBeReplaced()&&!state.liquid())continue;
                if(!floor){
                    ground[x*16+z]=y;floor=true;
                    // Water/lava remain real fluids. Original soil supports existing tree features first.
                    if(state.is(BlockTags.DIRT)||state.is(BlockTags.SAND)||state.is(Blocks.SNOW_BLOCK)||state.is(Blocks.BASALT))
                        world.setBlock(pos,PlanetTerrainBlocks.state(top),2);
                }
                // Continue through the generated canopy/roots, not through the whole world.
                if(floor)break;
            }
        }
        for(int i=0;i<cfg.detailAttempts();i++){
            int x=random.nextInt(14)+1,z=random.nextInt(14)+1,y=ground[x*16+z]+1;pos.set(ox+x,y,oz+z);
            boolean swamp=planet.equals("dagobah");
            if(!(world.isEmptyBlock(pos)||swamp&&world.getBlockState(pos).is(Blocks.LILY_PAD)))continue;
            if(!swamp&&!world.getFluidState(pos.below()).isEmpty())continue;
            if(!world.getBlockState(pos.below()).isSolid()&&!(swamp&&world.getFluidState(pos.below()).is(net.minecraft.tags.FluidTags.WATER)))continue;
            String detail=switch(planet){case "ilum"->"ilum_glow_geode";case "endor"->"endor_lantern_fern";
                case "dagobah"->"dagobah_shelf_fungus";case "tatooine"->"tatooine_desert_spine";default->null;};
            if(detail!=null)world.setBlock(pos,PlanetTerrainBlocks.state(detail),2);
        }
        if(PlanetOutpostSites.selected(world.getSeed(),planet,chunk.x,chunk.z,cfg.structureChance())
                &&placeOutpost(context,chunk,ground))return true;
        if(random.nextInt(cfg.landmarkChance())!=0)return true;
        int cx=7+random.nextInt(2),cz=7+random.nextInt(2),base=ground[cx*16+cz]+1;
        if(base<world.getMinBuildHeight()+8||base+cfg.maximumHeight()+2>=world.getMaxBuildHeight())return true;
        if(!world.getFluidState(new BlockPos(ox+cx,base-1,oz+cz)).isEmpty())return true;
        // Reject steep foundations so monuments cannot float over a cliff or seal an arrival.
        for(int dx:new int[]{-5,0,5})for(int dz:new int[]{-5,0,5})
            if(Math.abs(ground[(cx+dx)*16+cz+dz]-(base-1))>5)return true;
        int height=8+random.nextInt(cfg.maximumHeight()-7);
        for(int dx=-6;dx<=6;dx++)for(int dz=-6;dz<=6;dz++)for(int dy=-5;dy<=height;dy++){
            boolean fill=false;String material=null;double r=Math.sqrt(dx*dx+dz*dz);
            switch(planet){
                case "ilum"->{double lean=dy*.09;fill=dy>=0&&Math.pow((dx-lean)/2.0,2)+Math.pow(dz/1.5,2)<Math.pow(1.7-dy/(double)height,2);
                    material=dy%7==0?"ilum_veined_ice":"ilum_rime";}
                case "tatooine"->{
                    double taper=2.8-1.6*Math.max(0,dy)/(double)height;
                    double a=Math.pow(dx+.35*Math.sin(dy*.22),2)+dz*dz;
                    double b=(dx-4)*(dx-4)+(dz+3)*(dz+3);
                    fill=dy<=height&&(a<=taper*taper||dy<height*2/3&&b<2.1);
                    material=Math.floorMod(base+dy,7)==0?"tatooine_ochre_rock":"tatooine_strata";}
                case "mustafar"->{int columnX=Math.floorDiv(dx,2),columnZ=Math.floorDiv(dz,2);
                    int h=3+Math.floorMod(columnX*columnX*13+columnZ*17,height-2);fill=r<5.5&&dy<=h;
                    material=dy==h&&Math.floorMod(dx+dz,5)==0?"mustafar_emberstone":"mustafar_obsidian_strata";}
                case "dagobah"->{fill=dy<=height&&(r<1.6||dy>height-3&&r<5.5);material=dy>height-3?"dagobah_canopy":"dagobah_gnarled_wood";}
                default->{fill=PlanetArchGeometry.contains(height,dx,dy,dz);
                    material=planet.equals("endor")?"endor_redwood":dy%5==0?"jedha_strata":"jedha_sacred_stone";}
            }
            if(!fill)continue;
            pos.set(ox+cx+dx,base+dy,oz+cz+dz);
            // Never replace a solid block, container, rare cluster or fluid with a landmark.
            if(world.isEmptyBlock(pos))world.setBlock(pos,PlanetTerrainBlocks.state(material),2);
        }
        return true;
    }
    private static boolean placeOutpost(FeaturePlaceContext<Settings> context,ChunkPos chunk,int[] ground){
        var world=context.level();var random=context.random();int low=Integer.MAX_VALUE,high=Integer.MIN_VALUE;
        for(int x=1;x<=13;x++)for(int z=1;z<=13;z++){int y=ground[x*16+z];low=Math.min(low,y);high=Math.max(high,y);}
        int rotation=random.nextInt(4),depth=context.config().foundationDepth();
        var entrance=PlanetOutpostGeometry.entrance(context.config().planet(),rotation);
        int base=ground[entrance.x()*16+entrance.z()]+1-entrance.y();
        if(high-base+1>depth||base-low>depth||base<world.getMinBuildHeight()+depth+1||base+13>=world.getMaxBuildHeight())
            return rejected(context,chunk,"terrain bounds",java.util.List.of(low,base,high,depth));
        var layout=PlanetOutpostGeometry.build(context.config().planet(),random.nextInt(3),rotation);
        var approach=PlanetOutpostGeometry.approach(context.config().planet(),rotation);
        var pos=new BlockPos.MutableBlockPos();int ox=chunk.getMinBlockX(),oz=chunk.getMinBlockZ();
        // Preflight all clearance before mutation. Ordinary fresh terrain can be terraced,
        // while trunks, ores, rare clusters and containers remain obstructions.
        for(int x=1;x<=13;x++)for(int z=1;z<=13;z++)for(int y=0;y<=12;y++){
            pos.set(ox+x,base+y,oz+z);var state=world.getBlockState(pos);
            boolean underStilts=context.config().planet().equals("dagobah")&&y<entrance.y()&&state.getFluidState().is(net.minecraft.tags.FluidTags.WATER);
            if(!state.getFluidState().isEmpty()&&!underStilts||state.hasBlockEntity()
                    ||!(underStilts||state.isAir()||state.canBeReplaced()||state.is(BlockTags.LEAVES)||isOutpostFlora(state)
                    ||y<depth&&isOutpostGround(state)))return rejected(context,chunk,"clearance",java.util.List.of(pos.immutable(),state));
        }
        // Extend the landing to this chunk's edge. Its floor and headroom undergo
        // the same preflight as the building, before any clearing or foundation write.
        for(var cell:approach){
            if(Math.abs(ground[cell.x()*16+cell.z()]-(base+cell.y()-1))>depth)
                return rejected(context,chunk,"approach slope",cell);
            for(int up=0;up<=3;up++){
                pos.set(ox+cell.x(),base+cell.y()+up,oz+cell.z());var state=world.getBlockState(pos);
                if(!state.getFluidState().isEmpty()||state.hasBlockEntity()
                        ||!(state.isAir()||state.canBeReplaced()||state.is(BlockTags.LEAVES)||isOutpostFlora(state)||up<depth&&isOutpostGround(state)))
                    return rejected(context,chunk,"approach clearance",java.util.List.of(pos.immutable(),state));
            }
        }
        for(var cell:layout)if(cell.y()==0||approach.contains(cell)){
            boolean supported=false;
            for(int down=1;down<=depth;down++){
                pos.set(ox+cell.x(),base+cell.y()-down,oz+cell.z());var state=world.getBlockState(pos);
                if(state.hasBlockEntity())return rejected(context,chunk,"foundation container",pos.immutable());
                if(state.isSolid()){supported=true;break;}
                if(!state.getFluidState().isEmpty()&&!(context.config().planet().equals("dagobah")&&state.getFluidState().is(net.minecraft.tags.FluidTags.WATER)))
                    return rejected(context,chunk,"foundation fluid",java.util.List.of(pos.immutable(),state));
            }
            if(!supported)return rejected(context,chunk,"foundation depth",pos.immutable());
        }
        for(int x=1;x<=13;x++)for(int z=1;z<=13;z++)for(int y=0;y<=12;y++){
            pos.set(ox+x,base+y,oz+z);
            if(!world.isEmptyBlock(pos)&&world.getFluidState(pos).isEmpty())world.setBlock(pos,Blocks.AIR.defaultBlockState(),2);
        }
        for(var cell:approach)for(int up=1;up<=3;up++)world.setBlock(pos.set(ox+cell.x(),base+cell.y()+up,oz+cell.z()),Blocks.AIR.defaultBlockState(),2);
        for(var cell:layout){
            var state=PlanetTerrainBlocks.state(cell.material());
            world.setBlock(pos.set(ox+cell.x(),base+cell.y(),oz+cell.z()),state,2);
            if(cell.y()==0||approach.contains(cell))for(int down=1;down<=depth;down++){
                pos.set(ox+cell.x(),base+cell.y()-down,oz+cell.z());
                if(world.getBlockState(pos).isSolid())break;
                world.setBlock(pos,state,2);
            }
        }
        return true;
    }
    private static boolean isOutpostFlora(net.minecraft.world.level.block.state.BlockState state){
        // These ordinary decorative plants were placed earlier in this same fresh-generation
        // pass. Treating them as solid obstructions prevented almost every outpost from spawning.
        return state.is(Blocks.LILY_PAD)||PlanetTerrainBlocks.is(state,"ilum_glow_geode")||PlanetTerrainBlocks.is(state,"endor_lantern_fern")
                ||PlanetTerrainBlocks.is(state,"dagobah_shelf_fungus")||PlanetTerrainBlocks.is(state,"tatooine_desert_spine");
    }
    private static boolean rejected(FeaturePlaceContext<Settings> context,ChunkPos chunk,String reason,Object detail){
        LOGGER.debug("Outpost {} chunk {} rejected: {} {}",context.config().planet(),chunk,reason,detail);
        return false;
    }
    private static final String[] OUTPOST_GROUND={"ilum_glacier_stone","ilum_rime","ilum_veined_ice","tatooine_dune_crust","tatooine_strata","tatooine_ochre_rock",
            "endor_forest_humus","endor_rootstone","mustafar_ash_crust","mustafar_obsidian_strata","mustafar_emberstone","dagobah_peat","dagobah_rootstone","jedha_sacred_stone","jedha_strata","jedha_windstone"};
    private static boolean isOutpostGround(net.minecraft.world.level.block.state.BlockState state){
        if(state.is(BlockTags.DIRT)||state.is(BlockTags.SAND)||state.is(BlockTags.STONE_ORE_REPLACEABLES)||state.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES)
                ||state.is(Blocks.SNOW_BLOCK)||state.is(Blocks.BASALT)||state.is(Blocks.POLISHED_BASALT)||state.is(Blocks.BLACKSTONE)
                ||state.is(Blocks.MAGMA_BLOCK)||state.is(Blocks.OBSIDIAN)||state.is(Blocks.SANDSTONE)||state.is(Blocks.RED_SANDSTONE))return true;
        for(var name:OUTPOST_GROUND)if(PlanetTerrainBlocks.is(state,name))return true;
        return false;
    }
}
