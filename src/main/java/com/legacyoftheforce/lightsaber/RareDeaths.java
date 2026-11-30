package com.legacyoftheforce.lightsaber;

import com.legacyoftheforce.LegacyOfTheForce;
import com.legacyoftheforce.core.api.RareDeathCheckpoint;
import com.legacyoftheforce.core.operation.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.*;

/** Death owns one complete item batch; vanilla retains its damage, statistics, XP and respawn flow. */
public final class RareDeaths {
    static final String RECEIPT="legacyoftheforce:rare_death_receipt";
    private static final Map<MinecraftServer,Service> SERVICES=new IdentityHashMap<>();
    private static RareDeathReceipt receipt(ServerPlayer actor){return actor.getData(SaberContent.DEATH_RECEIPT);}
    public static boolean pending(ServerPlayer actor){var service=SERVICES.get(actor.server);var value=receipt(actor);return !value.supported()||value.admitted()||value.hasRetained()||service!=null&&(service.owners.containsKey(actor.getUUID())||service.failed.contains(actor.getUUID()));}
    public static boolean blockRespawn(ServerPlayer actor){var service=SERVICES.get(actor.server);return !receipt(actor).supported()||receipt(actor).admitted()||service!=null&&(service.owners.containsKey(actor.getUUID())||service.failed.contains(actor.getUUID()));}
    public static boolean protectMenus(ServerPlayer actor){return actor.isDeadOrDying()&&pending(actor);}
    public static boolean holdEquipment(ServerPlayer actor){var service=SERVICES.get(actor.server);return service!=null&&service.failed.contains(actor.getUUID());}
    public static boolean keepAtDeath(ServerPlayer actor,boolean vanilla){var service=SERVICES.get(actor.server);var record=service==null?null:service.active.get(actor.getUUID());return record==null?vanilla:record.keep();}
    public static boolean keepOnRespawn(ServerPlayer previous,boolean vanilla){var value=receipt(previous);return previous.isDeadOrDying()&&value.supported()&&value.settled()&&!value.admitted()&&value.revision()>0?value.keep():vanilla;}
    public static boolean worldLocked(ItemEntity item){
        if(!(item.level() instanceof ServerLevel level))return false;if(!level.getServer().isSameThread())return true;
        var service=SERVICES.get(level.getServer());if(service==null)return false;if(!service.healthy)return true;
        return service.entityLocks.contains(item.getUUID())||RareItemIdentity.inspect(item.getItem()).map(value->value.keys().stream().anyMatch(service.identityLocks::contains)).orElse(false);
    }
    /** Invoked after the completed, non-cancelled native LivingDeathEvent. */
    public static void admit(ServerPlayer actor){
        if(actor.isFakePlayer())return;var service=SERVICES.get(actor.server);if(service==null)return;
        try{
            if(!receipt(actor).supported())throw new IOException("Unsupported death receipt retained");
            if(receipt(actor).hasRetained())service.releaseMenu(actor);
            if(!receipt(actor).admitted()&&!hasRare(actor)){actor.setData(SaberContent.DEATH_RECEIPT,receipt(actor).forgetDeath());return;}
            boolean keep=receipt(actor).admitted()?receipt(actor).keep():actor.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY);
            actor.setData(SaberContent.DEATH_RECEIPT,receipt(actor).admit(keep));
            if(service.owners.containsKey(actor.getUUID())||RareEnderStorage.busy(actor)||SaberItemTransfers.pending(actor)||SaberStorageTransactions.busy(actor)||!SaberMenuState.ready(actor))throw new IOException("Earlier item ownership operation unresolved");
            service.begin(actor);
        }catch(IOException|RuntimeException failure){service.fail(actor,failure);}
    }
    private static boolean hasRare(ServerPlayer actor){for(int slot=0;slot<actor.getInventory().getContainerSize();slot++)if(RareItemIdentity.relevant(actor.getInventory().getItem(slot)))return true;for(var raw:SaberMenuState.validate(SaberMenuState.capture(actor)))if(RareItemIdentity.encodedRelevant((CompoundTag)raw))return true;return false;}
    public static void addMenuDrops(ServerPlayer actor,Collection<ItemEntity> drops){var service=SERVICES.get(actor.server);var record=service==null?null:service.active.get(actor.getUUID());if(record==null)return;for(var raw:record.entities()){var entry=(CompoundTag)raw;if(entry.getBoolean("menu"))drops.add(service.decode(actor.serverLevel(),entry.getCompound("data")));}}
    /** True tells vanilla not to publish the same captured collection a second time. */
    public static boolean finishDrops(ServerPlayer actor,Collection<ItemEntity> drops,boolean canceled){
        var service=SERVICES.get(actor.server);if(service==null)return canceled;
        var record=service.active.remove(actor.getUUID());if(record==null)return service.failed.contains(actor.getUUID())||canceled;
        try{service.seal(actor,record,drops,canceled);service.completeOnline(actor);}
        catch(IOException|RuntimeException failure){service.fail(actor,failure);}return true;
    }
    public static void afterRespawn(ServerPlayer actor){var service=SERVICES.get(actor.server);if(service==null)return;try{service.releaseMenu(actor);}catch(IOException|RuntimeException failure){service.fail(actor,failure);}}
    @SubscribeEvent public void start(ServerStartedEvent event){var server=event.getServer();try{SERVICES.put(server,new Service(server,server.getWorldPath(LevelResource.ROOT).resolve("data/legacyoftheforce/rare_deaths")));}catch(IOException|RuntimeException failure){SERVICES.put(server,new Service(server));LegacyOfTheForce.LOGGER.error("Rare death recovery unavailable; item publication held",failure);}}
    @SubscribeEvent public void stop(ServerStoppedEvent event){var service=SERVICES.remove(event.getServer());if(service!=null)service.releaseLease();}
    @SubscribeEvent public void stopping(ServerStoppingEvent event){var service=SERVICES.get(event.getServer());if(service!=null)service.releaseLease();}
    @SubscribeEvent(priority=EventPriority.LOWEST) public void login(PlayerEvent.PlayerLoggedInEvent event){if(!(event.getEntity() instanceof ServerPlayer actor)||actor.hasDisconnected())return;var service=SERVICES.get(actor.server);if(service==null)return;try{
        if(!SaberMenuState.restore(actor))throw new IOException("Personal menu recovery unresolved");
        if(service.owners.containsKey(actor.getUUID()))service.completeOnline(actor);
        else if(actor.isDeadOrDying()&&(receipt(actor).admitted()||hasRare(actor))){admit(actor);service.active.remove(actor.getUUID());if(service.owners.containsKey(actor.getUUID()))service.completeOnline(actor);}
        if(!actor.isDeadOrDying())service.releaseMenu(actor);
    }catch(IOException|RuntimeException failure){service.fail(actor,failure);}}
    @SubscribeEvent public void logout(PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer actor){var service=SERVICES.get(actor.server);if(service!=null){service.failed.remove(actor.getUUID());service.disconnect.remove(actor.getUUID());service.active.remove(actor.getUUID());}}}
    @SubscribeEvent public void tick(ServerTickEvent.Post event){var service=SERVICES.get(event.getServer());if(service!=null)service.retry();}
    @SubscribeEvent public void itemTick(EntityTickEvent.Pre event){if(event.getEntity() instanceof ItemEntity item&&worldLocked(item))event.setCanceled(true);}

    private static final class Service {
        private static final TicketType<UUID> TICKET=TicketType.create("legacyoftheforce:rare_death",UUID::compareTo);
        final MinecraftServer server;final DurableOperationStore store;final Map<UUID,StoredOperation> pending=new LinkedHashMap<>();final Map<UUID,UUID> owners=new HashMap<>();final Map<UUID,RareDeathRecord> active=new HashMap<>();
        final Set<UUID> failed=new HashSet<>(),disconnect=new HashSet<>(),entityLocks=new HashSet<>();final Set<RareItemIdentity.Key> identityLocks=new HashSet<>();
        final VerifiedPlayerSaveBarrier players=new VerifiedPlayerSaveBarrier();final VerifiedEntitySaveBarrier entities=new VerifiedEntitySaveBarrier();
        boolean healthy;long nextRetry,nextWarning;ServerLevel leaseLevel;ChunkPos leaseChunk;UUID leaseOperation;long leaseUntil;
        Service(MinecraftServer server){this.server=server;store=null;healthy=false;}
        Service(MinecraftServer server,Path path)throws IOException{this.server=server;store=new DurableOperationStore(path,32);healthy=true;for(var entry:store.list())remember(entry);}
        CompoundTag image(ServerPlayer actor){var t=new CompoundTag();t.put("Inventory",actor.getInventory().save(new ListTag()));t.put(SaberMenuState.KEY,SaberMenuState.capture(actor));t.put("receipt",receipt(actor).tag());RareDeathRecord.image(t);return t;}
        CompoundTag image(CompoundTag player){var t=new CompoundTag();t.put("Inventory",player.getList("Inventory",Tag.TAG_COMPOUND).copy());t.put(SaberMenuState.KEY,player.contains(SaberMenuState.KEY)?player.getCompound(SaberMenuState.KEY).copy():RareDeathReceipt.emptyMenu());var attachments=player.getCompound("neoforge:attachments");t.put("receipt",attachments.contains(RECEIPT)?attachments.getCompound(RECEIPT).copy():RareDeathReceipt.empty().tag());RareDeathRecord.image(t);return t;}
        boolean sameStock(CompoundTag a,CompoundTag b){return a.get("Inventory").equals(b.get("Inventory"))&&a.get(SaberMenuState.KEY).equals(b.get(SaberMenuState.KEY));}
        boolean betweenStock(CompoundTag actual,CompoundTag before,CompoundTag after){return between(actual.getList("Inventory",Tag.TAG_COMPOUND),before.getList("Inventory",Tag.TAG_COMPOUND),after.getList("Inventory",Tag.TAG_COMPOUND))&&between(SaberMenuState.validate(actual.getCompound(SaberMenuState.KEY)),SaberMenuState.validate(before.getCompound(SaberMenuState.KEY)),SaberMenuState.validate(after.getCompound(SaberMenuState.KEY)));}
        boolean between(ListTag actual,ListTag before,ListTag after){
            var a=slots(actual);var b=slots(before);var c=slots(after);var ids=new HashSet<Integer>(a.keySet());ids.addAll(b.keySet());ids.addAll(c.keySet());
            for(var id:ids)if(!Objects.equals(a.get(id),b.get(id))&&!Objects.equals(a.get(id),c.get(id)))return false;return true;
        }
        Map<Integer,CompoundTag> slots(ListTag list){var result=new HashMap<Integer,CompoundTag>();for(var raw:list){var entry=(CompoundTag)raw;result.put(entry.getByte("Slot")&255,entry);}return result;}
        Set<RareItemIdentity.Key> keys(CompoundTag image){var values=image.getList("Inventory",Tag.TAG_COMPOUND).copy();values.addAll(SaberMenuState.validate(image.getCompound(SaberMenuState.KEY)));var counts=RareItemIdentity.counts(values,server.registryAccess());if(counts.values().stream().anyMatch(n->n!=1))throw new IllegalArgumentException("Duplicate rare death identities");return counts.keySet();}
        void remember(StoredOperation entry)throws IOException{
            if(!entry.supported()||!Set.of("PREPARED","HELD","DESTINATION_STAGED","COMMITTED","CLOSED").contains(entry.phase()))throw new IOException("Unsupported death journal retained");var record=new RareDeathRecord(entry.payload());if(!entry.id().equals(record.operation()))throw new IOException("Death operation differs");
            var previous=owners.get(record.owner());if(previous!=null&&!previous.equals(entry.id()))throw new IOException("Two death journals own one player");
            for(var key:keys(record.before()))if(identityLocks.contains(key)&&previous==null)throw new IOException("Conflicting death identities");
            validateSources(record);
            owners.put(record.owner(),entry.id());pending.put(entry.id(),entry);reindex();
        }
        void validateSources(RareDeathRecord record)throws IOException{
            var expected=new HashMap<CompoundTag,Integer>();var actual=new HashMap<CompoundTag,Integer>();
            if(!record.keep()&&!record.tag().getBoolean("cancelled")){
                var all=record.before().getList("Inventory",Tag.TAG_COMPOUND).copy();all.addAll(SaberMenuState.validate(record.before().getCompound(SaberMenuState.KEY)));
                for(var raw:all){var item=((CompoundTag)raw).copy();item.remove("Slot");var stack=ItemStack.parse(server.registryAccess(),item).orElseThrow(()->new IOException("Unreadable death source"));if(EnchantmentHelper.has(stack,EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP))continue;stock(expected,(CompoundTag)stack.save(server.registryAccess()));}
            }
            for(var raw:record.entities()){var encoded=((CompoundTag)raw).getCompound("data").getCompound("Item");var stack=ItemStack.parse(server.registryAccess(),encoded).orElseThrow(()->new IOException("Unreadable death destination"));if(stack.isEmpty()||stack.getCount()>stack.getMaxStackSize())throw new IOException("Invalid death destination count");stock(actual,(CompoundTag)stack.save(server.registryAccess()));}
            if(!expected.equals(actual))throw new IOException("Death record changes owned stock");
        }
        void stock(Map<CompoundTag,Integer> stock,CompoundTag item){var key=item.copy();int count=key.contains("count")?key.getInt("count"):1;if(count<1||count>99)throw new IllegalArgumentException("Invalid death stock count");key.remove("count");stock.merge(key,count,Math::addExact);}
        void reindex(){identityLocks.clear();entityLocks.clear();for(var entry:pending.values()){var record=new RareDeathRecord(entry.payload());identityLocks.addAll(keys(record.before()));for(var raw:record.entities())entityLocks.add(((CompoundTag)raw).getCompound("data").getUUID("UUID"));}}
        void checkpoint(RareDeathRecord record,RareDeathCheckpoint.Stage stage){NeoForge.EVENT_BUS.post(new RareDeathCheckpoint(stage,record.owner(),record.operation()));}
        StoredOperation advance(StoredOperation entry,OperationPhase phase,RareDeathRecord record)throws IOException{var next=store.transition(entry.id(),OperationPhase.valueOf(entry.phase()),phase,record.tag());remember(next);return next;}
        void fail(ServerPlayer actor,Exception failure){failed.add(actor.getUUID());disconnect.add(actor.getUUID());if(server.overworld().getGameTime()>=nextWarning){nextWarning=server.overworld().getGameTime()+200;LegacyOfTheForce.LOGGER.error("Death item ownership held for native recovery",failure);}}
        void begin(ServerPlayer actor)throws IOException{
            if(!healthy||pending.size()>=32)throw new IOException("Death journal unavailable or full");var before=image(actor);keys(before);var saved=players.persist(actor);if(!image(saved).equals(before)||!image(actor).equals(before))throw new IOException("Death baseline differs");
            UUID op=UUID.randomUUID();boolean keep=receipt(actor).keep();var after=before.copy();after.put("Inventory",keep?before.getList("Inventory",Tag.TAG_COMPOUND).copy():new ListTag());after.put(SaberMenuState.KEY,RareDeathReceipt.emptyMenu());after.put("receipt",receipt(actor).next(op,keep,before.getCompound(SaberMenuState.KEY)).tag());
            var sources=new ListTag();if(!keep){plan(actor,before.getList("Inventory",Tag.TAG_COMPOUND),false,op,sources);plan(actor,SaberMenuState.validate(before.getCompound(SaberMenuState.KEY)),true,op,sources);}
            var t=new CompoundTag();t.putInt("schemaVersion",1);t.putUUID("actor",actor.getUUID());t.putUUID("operation",op);t.putBoolean("keep",keep);t.putBoolean("cancelled",false);t.putString("dimension",actor.serverLevel().dimension().location().toString());t.put("before",before);t.put("after",after);t.put("entities",sources);var record=new RareDeathRecord(t);
            var provisional=new StoredOperation(op,1,"PREPARED",record.tag());remember(provisional);var prepared=store.prepare(op,record.tag());remember(prepared);checkpoint(record,RareDeathCheckpoint.Stage.PREPARED);
            SaberMenuState.apply(actor,RareDeathReceipt.emptyMenu());active.put(actor.getUUID(),record);
        }
        void plan(ServerPlayer actor,ListTag items,boolean menu,UUID op,ListTag result){for(var raw:items){var encoded=((CompoundTag)raw).copy();int slot=encoded.getByte("Slot")&255;encoded.remove("Slot");var stack=ItemStack.parse(actor.registryAccess(),encoded).orElseThrow();if(EnchantmentHelper.has(stack,EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP))continue;
            var item=new ItemEntity(actor.serverLevel(),actor.getX(),actor.getEyeY()-.3,actor.getZ(),stack);item.setUUID(UUID.nameUUIDFromBytes((op+"/"+menu+"/"+slot).getBytes(java.nio.charset.StandardCharsets.UTF_8)));item.setPickUpDelay(40);var random=new Random(item.getUUID().getLeastSignificantBits());double angle=random.nextDouble()*Math.PI*2,speed=random.nextDouble()*.5;item.setDeltaMovement(-Math.sin(angle)*speed,.2,Math.cos(angle)*speed);var entry=new CompoundTag();entry.putBoolean("menu",menu);entry.put("data",item.saveWithoutId(new CompoundTag()));result.add(entry);
        }}
        ItemEntity decode(ServerLevel level,CompoundTag data){var tag=data.copy();tag.putString("id","minecraft:item");var entity=EntityType.loadEntityRecursive(tag,level,value->value);if(!(entity instanceof ItemEntity item))throw new IllegalArgumentException("Invalid death item");return item;}
        void seal(ServerPlayer actor,RareDeathRecord record,Collection<ItemEntity> drops,boolean canceled)throws IOException{
            var sources=new ListTag();if(!canceled){var available=new HashMap<CompoundTag,ArrayDeque<CompoundTag>>();for(var raw:record.entities()){var entry=(CompoundTag)raw;available.computeIfAbsent(entry.getCompound("data").getCompound("Item"),k->new ArrayDeque<>()).add(entry);}
                for(var item:drops){var fingerprint=(CompoundTag)item.getItem().save(server.registryAccess());var matches=available.get(fingerprint);if(matches==null||matches.isEmpty()||item.level()!=actor.level())throw new IOException("Death handler changed owned item stock; adapter required");var source=matches.removeFirst();item.setUUID(source.getCompound("data").getUUID("UUID"));var entry=source.copy();entry.put("data",item.saveWithoutId(new CompoundTag()));sources.add(entry);}
                if(available.values().stream().anyMatch(values->!values.isEmpty()))throw new IOException("Death handler removed owned stock without cancellation");
            }
            var sealed=record.sources(sources,canceled);var entry=pending.get(record.operation());advance(entry,OperationPhase.HELD,sealed);checkpoint(sealed,RareDeathCheckpoint.Stage.DROPS_SEALED);
        }
        StoredOperation current(UUID op)throws IOException{StoredOperation entry;try{entry=store.read(op);}catch(NoSuchFileException absent){var remembered=pending.get(op);if(remembered!=null&&remembered.phase().equals("CLOSED"))entry=remembered;else{if(remembered==null||!remembered.phase().equals("PREPARED"))throw absent;entry=store.prepare(op,remembered.payload());}}remember(entry);return entry;}
        void completeOnline(ServerPlayer actor)throws IOException{
            if(!server.isSameThread()||actor.server!=server||actor.isFakePlayer()||server.getPlayerList().getPlayer(actor.getUUID())!=actor||!actor.isDeadOrDying())throw new IOException("Death recovery requires the bound dead native player");
            UUID op=owners.get(actor.getUUID());if(op==null)return;var entry=current(op);var record=new RareDeathRecord(entry.payload());
            if(entry.phase().equals("PREPARED")){entry=advance(entry,OperationPhase.HELD,record);checkpoint(record,RareDeathCheckpoint.Stage.DROPS_SEALED);}
            if(entry.phase().equals("HELD")){
                var live=image(actor);boolean before=live.get("receipt").equals(record.before().get("receipt")),after=live.get("receipt").equals(record.after().get("receipt"));
                if((!before&&!after)||(before?!betweenStock(live,record.before(),record.after()):!sameStock(live,record.after())))throw new IOException("Death item precondition differs; no inventory rewind allowed");
                actor.getInventory().load(record.after().getList("Inventory",Tag.TAG_COMPOUND));SaberMenuState.apply(actor,record.after().getCompound(SaberMenuState.KEY));actor.setData(SaberContent.DEATH_RECEIPT,new RareDeathReceipt(record.after().getCompound("receipt")));actor.getInventory().setChanged();
                var saved=players.persist(actor);if(!image(saved).equals(record.after())||!image(actor).equals(record.after()))throw new IOException("Death ownership payment differs");checkpoint(record,RareDeathCheckpoint.Stage.PLAYER_DURABLE);entry=advance(entry,OperationPhase.DESTINATION_STAGED,record);
            }
            if(!image(actor).equals(record.after()))throw new IOException("Paid death profile changed before world publication");
            finishWorld(entry);
        }
        void releaseLease(){if(leaseLevel!=null)leaseLevel.getChunkSource().removeRegionTicket(TICKET,leaseChunk,2,leaseOperation);leaseLevel=null;leaseChunk=null;leaseOperation=null;}
        boolean loaded(ServerLevel level,ChunkPos chunk,UUID op)throws IOException{
            if(leaseLevel!=null&&(!op.equals(leaseOperation)||level!=leaseLevel||!chunk.equals(leaseChunk)))releaseLease();
            if(leaseLevel==null){leaseLevel=level;leaseChunk=chunk;leaseOperation=op;leaseUntil=server.overworld().getGameTime()+200;level.getChunkSource().addRegionTicket(TICKET,chunk,2,op);}
            level.getChunk(chunk.x,chunk.z);if(server.overworld().getGameTime()>=leaseUntil){releaseLease();throw new IOException("Death entity load lease timed out");}return level.entityManager.areEntitiesLoaded(chunk.toLong());
        }
        void finishWorld(StoredOperation entry)throws IOException{
            var record=new RareDeathRecord(entry.payload());
            if(entry.phase().equals("DESTINATION_STAGED")){
                var level=server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,record.dimension()));if(level==null)throw new IOException("Death dimension unavailable");var batch=new ArrayList<ItemEntity>();
                for(var raw:record.entities()){
                    var data=((CompoundTag)raw).getCompound("data");var pos=data.getList("Pos",Tag.TAG_DOUBLE);var chunk=new ChunkPos(BlockPos.containing(pos.getDouble(0),pos.getDouble(1),pos.getDouble(2)));if(!loaded(level,chunk,entry.id()))return;
                    var existing=level.getEntity(data.getUUID("UUID"));ItemEntity item;if(existing==null){item=decode(level,data);if(!level.addFreshEntity(item))throw new IOException("Death item publication refused");}else if(existing instanceof ItemEntity candidate)item=candidate;else throw new IOException("Death entity UUID conflict");
                    if(!item.getItem().save(server.registryAccess()).equals(data.get("Item"))||!item.chunkPosition().equals(chunk))throw new IOException("Death item source changed; original retained");batch.add(item);
                }
                entities.persistAll(batch);checkpoint(record,RareDeathCheckpoint.Stage.ENTITY_DURABLE);entry=advance(entry,OperationPhase.COMMITTED,record);checkpoint(record,RareDeathCheckpoint.Stage.COMMITTED);
            }
            if(entry.phase().equals("COMMITTED"))entry=advance(entry,OperationPhase.CLOSED,record);
            if(entry.phase().equals("CLOSED")){checkpoint(record,RareDeathCheckpoint.Stage.CLOSED);try{store.removeClosed(entry.id());}catch(NoSuchFileException alreadyRemoved){/* CLOSED already proved both native owners before deletion. */}pending.remove(entry.id());owners.remove(record.owner());failed.remove(record.owner());active.remove(record.owner());reindex();releaseLease();}
        }
        void releaseMenu(ServerPlayer actor)throws IOException{
            var value=receipt(actor);if(!value.supported())throw new IOException("Unsupported retained death menu");if(!value.hasRetained())return;if(value.admitted()||owners.containsKey(actor.getUUID()))throw new IOException("Death ownership unresolved");
            var menu=SaberMenuState.capture(actor);var target=value.retained();boolean empty=SaberMenuState.validate(menu).isEmpty();if(!empty&&!menu.equals(target))throw new IOException("Respawn menu is occupied; retained source preserved");
            var inventory=actor.getInventory().save(new ListTag());inventory.addAll(RareEnderStorage.items(actor));var held=RareItemIdentity.counts(inventory,server.registryAccess());var retained=RareItemIdentity.counts(SaberMenuState.validate(target),server.registryAccess());if(held.values().stream().anyMatch(n->n!=1)||retained.values().stream().anyMatch(n->n!=1))throw new IOException("Duplicate retained death identities");for(var key:retained.keySet())if(held.containsKey(key))throw new IOException("Retained crystal already exists in inventory");
            if(empty)SaberMenuState.apply(actor,target);
            actor.setData(SaberContent.DEATH_RECEIPT,value.release());var expected=image(actor);var saved=players.persist(actor);if(!image(saved).equals(expected)||!image(actor).equals(expected))throw new IOException("Retained menu release differs");NeoForge.EVENT_BUS.post(new RareDeathCheckpoint(RareDeathCheckpoint.Stage.MENU_RELEASED,actor.getUUID(),value.tag().getUUID("operation")));
            actor.inventoryMenu.broadcastFullState();
        }
        void retry(){
            for(var id:List.copyOf(disconnect)){var actor=server.getPlayerList().getPlayer(id);if(actor!=null)actor.connection.disconnect(Component.translatable("saber.legacyoftheforce.death_pending"));disconnect.remove(id);}
            if(!healthy||pending.isEmpty()||server.overworld().getGameTime()<nextRetry)return;nextRetry=server.overworld().getGameTime()+20;
            var id=pending.keySet().iterator().next();try{
                var entry=current(id);var record=new RareDeathRecord(entry.payload());var actor=server.getPlayerList().getPlayer(record.owner());
                if(actor!=null){if(!actor.hasDisconnected()&&actor.isDeadOrDying())completeOnline(actor);}
                else{
                    var player=AtomicNbtFile.read(server.getWorldPath(LevelResource.PLAYER_DATA_DIR).resolve(record.owner()+".dat"),4194304);var actual=image(player);
                    if(actual.equals(record.after())){while(entry.phase().equals("PREPARED")||entry.phase().equals("HELD"))entry=advance(entry,entry.phase().equals("PREPARED")?OperationPhase.HELD:OperationPhase.DESTINATION_STAGED,record);finishWorld(entry);}
                    else if(!Set.of("PREPARED","HELD").contains(entry.phase())||!actual.get("receipt").equals(record.before().get("receipt"))||!betweenStock(actual,record.before(),record.after()))throw new IOException("Offline death ownership conflicts; journal retained");
                }
            }catch(IOException|RuntimeException failure){releaseLease();if(server.overworld().getGameTime()>=nextWarning){nextWarning=server.overworld().getGameTime()+200;LegacyOfTheForce.LOGGER.error("Death recovery waiting; no old player image restored",failure);}}
            if(pending.containsKey(id)){var value=pending.remove(id);pending.put(id,value);}
        }
    }
    public RareDeaths(){}
}
