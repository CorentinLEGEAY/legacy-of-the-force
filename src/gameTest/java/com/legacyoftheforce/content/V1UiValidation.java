package com.legacyoftheforce.content;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.operation.*;
import com.legacyoftheforce.lightsaber.*;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** Test-only empty station fixtures. Never grants equipment, resources, progression, health or position. */
@EventBusSubscriber(modid="legacyoftheforce")
public final class V1UiValidation {
    private static final boolean ENABLED=Boolean.getBoolean("lotf.validation.uiCampaign");
    private static final Map<MinecraftServer,Session> SESSIONS=new IdentityHashMap<>();
    private static final class Session {
        final CompoundTag[] before=new CompoundTag[2];final ItemStack[] sabers=new ItemStack[2];
        final Set<Integer> displayed=new HashSet<>(),finished=new HashSet<>();final ListTag snapshots=new ListTag();
    }
    public static BlockPos stand(int role){return AdventureRoute.camp(role).east().south();}
    private static void require(boolean value,String why){if(!value)throw new IllegalStateException(why);}
    public static void prepare(MinecraftServer server)throws Exception{
        if(!ENABLED)return;require(!SESSIONS.containsKey(server),"UI fixtures must only be prepared once");var s=new Session();
        for(int role=0;role<2;role++){
            var actor=server.getPlayerList().getPlayerByName(AdventureRoute.NAMES.get(role));require(actor!=null&&!actor.isFakePlayer()&&!actor.connection.getConnection().isMemoryConnection(),"Real original sockets required");
            s.before[role]=new VerifiedPlayerSaveBarrier().read(actor);
            for(var stack:actor.getInventory().items)if(stack.is(SaberContent.SABER.get())){require(s.sabers[role]==null,"Exactly one original paid saber required");s.sabers[role]=stack.copy();}
            require(s.sabers[role]!=null&&s.sabers[role].getCount()==1,"Original identified saber required");
            var pos=stand(role);require(server.overworld().hasChunkAt(pos)&&server.overworld().isEmptyBlock(pos),"Station fixture may only occupy air");
            require(server.overworld().setBlock(pos,SaberContent.DISPLAY.get().defaultBlockState(),3),"Empty test stand must place");
        }
        new VerifiedChunkSaveBarrier().persist(server.overworld(),Set.of(stand(0),stand(1)));SESSIONS.put(server,s);
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){
        var root=Commands.literal("lotf_ui_gallery").requires(source->ENABLED&&source.getEntity() instanceof ServerPlayer actor&&AdventureRoute.NAMES.contains(actor.getGameProfile().getName()));
        for(String phase:List.of("displayed","finished"))root.then(Commands.literal(phase).executes(ctx->record(ctx.getSource().getPlayerOrException(),phase)));
        event.getDispatcher().register(root);
    }
    private static int record(ServerPlayer actor,String phase){
        var server=actor.server;var s=SESSIONS.get(server);int role=AdventureRoute.NAMES.indexOf(actor.getGameProfile().getName());
        try{
            require(s!=null&&role>=0&&actor.serverLevel()==server.overworld()&&actor.isAlive()&&!actor.isFakePlayer()&&!actor.connection.getConnection().isMemoryConnection(),"Live original UI actor required");
            var endpoint=server.overworld().getBlockEntity(stand(role));require(endpoint instanceof EquipmentDisplayEntity,"Actual station endpoint required");var display=(EquipmentDisplayEntity)endpoint;
            var seen=phase.equals("displayed")?s.displayed:s.finished;if(!seen.add(role))return 0;
            var image=new VerifiedPlayerSaveBarrier().persist(actor);
            if(phase.equals("displayed")){
                require(ItemStack.isSameItemSameComponents(display.getItem(0),s.sabers[role])&&display.getItem(0).getCount()==1,"Only the original paid saber may be shown");
                require(display.getItem(26).is(Items.GLASS)&&display.getItem(26).getCount()==1,"A real private stack is needed for the non-disclosure check");
                require(stock(s.before[role].getList("Inventory",Tag.TAG_COMPOUND),new ListTag()).equals(stock(image.getList("Inventory",Tag.TAG_COMPOUND),display.saveWithoutMetadata(server.registryAccess()).getList("Items",Tag.TAG_COMPOUND))),"Deposit cannot add/remove/alter any inventory component");
            }else{
                require(s.displayed.size()==2&&display.isEmpty()&&image.get("Inventory").equals(s.before[role].get("Inventory")),"Final UI inventory must be restored exactly and stand emptied");
                require(image.get("Pos").equals(s.before[role].get("Pos")),"UI case must not move or teleport the player");
            }
            for(String key:List.of("player_progress","travel_state","speeder_assembly_receipt","speeder_recharge_receipt","boss_loot_receipt"))require(image.getCompound("neoforge:attachments").get("legacyoftheforce:"+key).equals(s.before[role].getCompound("neoforge:attachments").get("legacyoftheforce:"+key)),"UI case cannot grant progression or rewrite route receipts: "+key);
            new VerifiedChunkSaveBarrier().persist(server.overworld(),Set.of(stand(role)));
            var snapshot=new CompoundTag();snapshot.putString("phase",phase);snapshot.putInt("role",role);snapshot.put("player",image);snapshot.put("display",display.saveWithFullMetadata(server.registryAccess()));s.snapshots.add(snapshot);
            if(seen.size()==2){
                var proof=new CompoundTag();proof.putInt("schemaVersion",1);proof.putLong("pid",ProcessHandle.current().pid());proof.putString("scope","two_sockets_original_paid_inventory_empty_station_fixtures");proof.put("snapshots",s.snapshots);
                var originals=new ListTag();for(var before:s.before)originals.add(before.copy());proof.put("before",originals);
                AtomicNbtFile.write(server.getWorldPath(LevelResource.ROOT).resolve("validation/v1-ui-server.nbt"),proof,4194304);
                for(var name:AdventureRoute.NAMES)server.getPlayerList().getPlayerByName(name).sendSystemMessage(Component.literal(phase.equals("displayed")?"LOTF_UI_STANDS_READY":"LOTF_UI_FINISHED"));
                LegacyOfTheForce.LOGGER.info("V1_UI_SERVER_{}",phase.toUpperCase(Locale.ROOT));
            }
            return 1;
        }catch(Exception failure){LegacyOfTheForce.LOGGER.error("V1_UI_SERVER_FAILED",failure);actor.sendSystemMessage(Component.literal("LOTF_UI_FAILED"));return 0;}
    }
    private static Map<CompoundTag,Integer> stock(ListTag player,ListTag container){
        var result=new HashMap<CompoundTag,Integer>();for(var list:List.of(player,container))for(var raw:list){var tag=((CompoundTag)raw).copy();tag.remove("Slot");int count=tag.getInt("count");tag.remove("count");result.merge(tag,count,Integer::sum);}return result;
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){SESSIONS.remove(event.getServer());}
}
