package com.legacyoftheforce.lightsaber;

import com.legacyoftheforce.core.operation.VerifiedPlayerSaveBarrier;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("legacyoftheforce")
@PrefixGameTestTemplate(false)
public final class EquipmentDisplayGameTests {
    private record Fixture(ServerPlayer actor,EquipmentDisplayEntity display,ChestMenu menu){}
    private static Fixture fixture(GameTestHelper helper){
        var level=helper.getLevel();var pos=helper.absolutePos(new BlockPos(2,2,2));
        level.setBlock(pos,SaberContent.DISPLAY.get().defaultBlockState(),3);
        var display=(EquipmentDisplayEntity)level.getBlockEntity(pos);
        var profile=new GameProfile(UUID.randomUUID(),"DisplayTest");var actor=new ServerPlayer(level.getServer(),level,profile,ClientInformation.createDefault());
        actor.connection=new FakePlayer(level,profile).connection;actor.setPos(pos.getCenter());
        var menu=ChestMenu.threeRows(17,actor.getInventory(),display);actor.containerMenu=menu;return new Fixture(actor,display,menu);
    }
    private static ItemStack saber(){var stack=new ItemStack(SaberContent.SABER.get());stack.set(SaberContent.ASSEMBLY.get(),SaberData.create(UUID.randomUUID(),SaberContent.plan(0)));return stack;}
    private static boolean same(ItemStack a,ItemStack b){return a.getCount()==b.getCount()&&ItemStack.isSameItemSameComponents(a,b);}
    @GameTest(template="empty",batch="equipment_display",timeoutTicks=160)
    public static void nativeDisplayClicksCommitTheSameSaberAndDoNotExposeOtherSlots(GameTestHelper helper)throws Exception{
        var f=fixture(helper);var original=saber();f.display.setItem(0,original.copy());f.display.setItem(26,new ItemStack(Items.DIAMOND,7));
        helper.assertTrue(SaberStorageImages.supported(f.display)&&SaberStorageImages.endpoints(f.menu).size()==1,"Display must be an explicit native storage endpoint");
        var view=f.display.getUpdateTag(helper.getLevel().registryAccess());
        helper.assertTrue(view.getInt("schemaVersion")==1&&view.contains("display")&&!view.contains("Items")&&view.getAllKeys().size()==2,"Only the first display stack may be projected");
        helper.assertTrue(same(original,ItemStack.parseOptional(helper.getLevel().registryAccess(),view.getCompound("display"))),"Public preview must retain the actual first item components");
        f.menu.clicked(0,0,ClickType.PICKUP,f.actor);
        helper.assertTrue(same(f.menu.getCarried(),original)&&f.display.getItem(0).isEmpty()&&f.display.getItem(26).getCount()==7,"Withdrawal must really move one item and preserve private stock");
        helper.assertTrue(new VerifiedPlayerSaveBarrier().read(f.actor).getCompound("neoforge:attachments").getCompound(SaberStorageTransactions.RECEIPT).getLong("revision")==1,"Withdrawal must have a durable native receipt");
        helper.assertFalse(f.display.getUpdateTag(helper.getLevel().registryAccess()).contains("display"),"A withdrawn item must no longer be projected");
        helper.runAfterDelay(2,()->{try{
            f.menu.clicked(0,0,ClickType.PICKUP,f.actor);
            helper.assertTrue(f.menu.getCarried().isEmpty()&&same(f.display.getItem(0),original)&&f.display.getItem(26).getCount()==7,"Deposit must return the same identity once");
            var player=new VerifiedPlayerSaveBarrier().read(f.actor);
            helper.assertTrue(player.getCompound("neoforge:attachments").getCompound(SaberStorageTransactions.RECEIPT).getLong("revision")==2,"Deposit must commit a second native receipt");
            var pos=f.display.getBlockPos();var chunk=helper.getLevel().getChunkSource().chunkMap.read(new net.minecraft.world.level.ChunkPos(pos)).join().orElseThrow();CompoundTag stored=null;
            for(var raw:chunk.getList("block_entities",Tag.TAG_COMPOUND)){var tag=(CompoundTag)raw;if(tag.getInt("x")==pos.getX()&&tag.getInt("y")==pos.getY()&&tag.getInt("z")==pos.getZ())stored=tag;}
            helper.assertTrue(stored!=null&&stored.getString("id").equals("legacyoftheforce:equipment_display")&&stored.getInt("legacyoftheforce:display_schema")==1,"Native region must contain the real display type and schema");
            helper.assertTrue(stored.getList("Items",Tag.TAG_COMPOUND).equals(SaberStorageImages.items(f.display)),"Region inventory must equal the complete live endpoint after deposit");
            var reloaded=BlockEntity.loadStatic(pos,f.display.getBlockState(),stored,helper.getLevel().registryAccess());
            helper.assertTrue(reloaded instanceof EquipmentDisplayEntity display&&display.known()&&same(display.getItem(0),original)&&display.getItem(26).getCount()==7,"Native factory reload must preserve both public and private slots");
            helper.succeed();
        }catch(Exception failure){throw new RuntimeException(failure);}});
    }
    @GameTest(template="empty",batch="equipment_display",timeoutTicks=100)
    public static void futureOrMalformedInventoriesStayOpaqueInsteadOfBeingPartiallyLoaded(GameTestHelper helper){
        var f=fixture(helper);f.display.setItem(0,saber());var lookup=helper.getLevel().registryAccess();
        var original=f.display.saveWithFullMetadata(lookup);
        for(int variant=0;variant<4;variant++){
            var raw=original.copy();raw.putString("future_note","preserve");
            if(variant==0)raw.putInt("legacyoftheforce:display_schema",99);
            else if(variant==1)raw.remove("legacyoftheforce:display_schema");
            else if(variant==2){var list=new ListTag();list.add(IntTag.valueOf(4));raw.put("Items",list);}
            else raw.getList("Items",Tag.TAG_COMPOUND).getCompound(0).putByte("Slot",(byte)29);
            var future=new EquipmentDisplayEntity(f.display.getBlockPos(),f.display.getBlockState());future.setLevel(helper.getLevel());future.loadWithComponents(raw,lookup);
            helper.assertFalse(future.known(),"Unknown or malformed display must be unavailable");
            helper.assertTrue(SaberStorageTransactions.blocked(future),"Native access guards must reject unsupported display data");
            future.setItem(1,new ItemStack(Items.IRON_INGOT,3));
            var saved=future.saveWithFullMetadata(lookup);
            helper.assertTrue(saved.get("Items").equals(raw.get("Items"))&&saved.getString("future_note").equals("preserve"),"Opaque original inventory and unknown fields must survive a save and attempted write");
            helper.assertTrue(saved.contains("legacyoftheforce:display_schema")==raw.contains("legacyoftheforce:display_schema")&&saved.getInt("legacyoftheforce:display_schema")==raw.getInt("legacyoftheforce:display_schema"),"Missing/future schema must not be silently upgraded");
        }
        helper.succeed();
    }
    @GameTest(template="empty",batch="equipment_display",timeoutTicks=100)
    public static void occupiedDisplayCannotBeDestroyedAndItsPolicyLeavesOtherSubsystemsEnabled(GameTestHelper helper){
        var f=fixture(helper);var policy=new EquipmentDisplayProtection();var level=helper.getLevel();var pos=f.display.getBlockPos();
        f.display.setItem(0,saber());
        var event=new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(level,pos,f.display.getBlockState(),f.actor);policy.breaking(event);
        helper.assertTrue(event.isCanceled()&&!SaberContent.DISPLAY.get().canEntityDestroy(f.display.getBlockState(),level,pos,f.actor),"Occupied display must reject native player/entity destruction");
        helper.assertTrue(policy.allowsArrival(f.actor,level,pos.above())&&policy.allowsEntity(f.actor,f.actor,pos.above()),"A new display policy must not deny unrelated travel or Force targets globally");
        helper.assertTrue(level.getRecipeManager().byKey(SaberContent.id("equipment_display")).isPresent(),"The production recipe must load");
        f.display.removeItemNoUpdate(0);var empty=new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(level,pos,f.display.getBlockState(),f.actor);policy.breaking(empty);
        helper.assertFalse(empty.isCanceled(),"A healthy empty display must remain dismantlable");helper.succeed();
    }
}
