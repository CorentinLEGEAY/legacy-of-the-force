package com.legacyoftheforce.rpg;

import com.legacyoftheforce.core.operation.AtomicNbtFile;
import com.legacyoftheforce.core.operation.PlayerSaveCheckpoint;
import com.legacyoftheforce.core.operation.VerifiedPlayerSaveBarrier;
import com.mojang.authlib.GameProfile;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Native save fault injection, prepared for the final batch; no network/gameplay progression claim. */
@GameTestHolder("legacyoftheforce")
@PrefixGameTestTemplate(false)
public final class RpgPlayerSaveGameTests {
    @GameTest(template="empty",timeoutTicks=40)
    public static void skillDebitKnowledgeAndPracticeRoundTripTogether(GameTestHelper helper) throws Exception {
        var actor=actor(helper);RpgPlayerSave.persist(actor);
        var saved=new VerifiedPlayerSaveBarrier().read(actor);
        var attachments=saved.getCompound("neoforge:attachments");
        var progress=new PlayerProgress();progress.deserializeNBT(actor.registryAccess(),attachments.getCompound("legacyoftheforce:player_progress"));
        var learned=new LearnedPowers();learned.deserializeNBT(actor.registryAccess(),attachments.getCompound("legacyoftheforce:learned_powers"));
        var mastery=new PowerMastery();mastery.deserializeNBT(actor.registryAccess(),attachments.getCompound("legacyoftheforce:power_mastery"));
        helper.assertTrue(progress.snapshot().skillPoints()==2&&learned.knows("legacyoftheforce:debris_shield")
                &&mastery.snapshot("legacyoftheforce:debris_shield").significantUses()==1,"Native profile must keep the fixture's debit, knowledge and one practice together");
        helper.assertTrue(saved.getList("Inventory",Tag.TAG_COMPOUND).size()==1&&actor.getInventory().getItem(0).getCount()==4,"An unrelated inventory must survive the same native save");
        helper.succeed();
    }

    @GameTest(template="empty",timeoutTicks=40)
    public static void aValidCheckpointCannotHideAMissingRpgAttachment(GameTestHelper helper) throws Exception {
        for(var field:java.util.List.of("player_progress","learned_powers","power_mastery")) {
            var actor=actor(helper);var fired=new AtomicBoolean();var error=new AtomicReference<Exception>();
            Consumer<PlayerEvent.SaveToFile> sabotage=event->{
                if(event.getEntity()!=actor)return;
                try {
                    var path=event.getPlayerDirectory().toPath().resolve(event.getPlayerUUID()+".dat");
                    var image=AtomicNbtFile.read(path,4*1024*1024);
                    image.getCompound("neoforge:attachments").remove("legacyoftheforce:"+field);
                    AtomicNbtFile.write(path,image,4*1024*1024);fired.set(true);
                } catch(Exception failure) {error.set(failure);}
            };
            boolean refused=false;NeoForge.EVENT_BUS.addListener(sabotage);
            try {RpgPlayerSave.persist(actor);}catch(IOException expected){refused=true;}
            finally {NeoForge.EVENT_BUS.unregister(sabotage);}
            if(error.get()!=null)throw error.get();
            helper.assertTrue(fired.get()&&refused,"A saved generation without "+field+" must never confirm success");
            var saved=new VerifiedPlayerSaveBarrier().read(actor);
            var checkpoint=new PlayerSaveCheckpoint(saved.getCompound("neoforge:attachments").getCompound(PlayerSaveCheckpoint.ID));
            helper.assertTrue(checkpoint.generation()>0,"The fixture must preserve the genuinely written native checkpoint");
            helper.assertTrue(actor.getData(ProgressAttachments.LEARNED_POWERS).knows("legacyoftheforce:debris_shield")
                    &&actor.getData(ProgressAttachments.PLAYER_PROGRESS).snapshot().skillPoints()==2,"Uncertain saves must not restore an older live profile");
        }
        helper.succeed();
    }

    @GameTest(template="empty",timeoutTicks=40)
    public static void liveChangesDuringTheNativeSaveAreNotConfirmedOrRolledBack(GameTestHelper helper) throws Exception {
        var actor=actor(helper);var changed=new AtomicBoolean();
        Consumer<PlayerEvent.SaveToFile> drift=event->{if(event.getEntity()==actor)changed.set(actor.getData(ProgressAttachments.PLAYER_PROGRESS).trySpendSkillPoints(1));};
        boolean refused=false;NeoForge.EVENT_BUS.addListener(drift);
        try {RpgPlayerSave.persist(actor);}catch(IOException expected){refused=true;}
        finally {NeoForge.EVENT_BUS.unregister(drift);}
        helper.assertTrue(changed.get()&&refused,"A live drift after the native write must fail verification");
        var saved=new VerifiedPlayerSaveBarrier().read(actor);
        helper.assertTrue(saved.getCompound("neoforge:attachments").getCompound("legacyoftheforce:player_progress").getInt("skillPoints")==2
                &&actor.getData(ProgressAttachments.PLAYER_PROGRESS).snapshot().skillPoints()==1,"Both evidence images must remain intact; no rollback is allowed");
        helper.succeed();
    }

    private static ServerPlayer actor(GameTestHelper helper) {
        var level=helper.getLevel();var profile=new GameProfile(UUID.randomUUID(),"RpgSaveTest");
        var actor=new ServerPlayer(level.getServer(),level,profile,ClientInformation.createDefault());
        actor.connection=new FakePlayer(level,profile).connection;
        // Explicit acceptance fixture, not an earned progression or a client connection.
        var progress=actor.getData(ProgressAttachments.PLAYER_PROGRESS);
        var tag=progress.serializeNBT(actor.registryAccess());tag.putInt("skillPoints",3);progress.deserializeNBT(actor.registryAccess(),tag);
        if(!progress.trySpendSkillPoints(1))throw new IllegalStateException("Fixture point debit failed");
        actor.getData(ProgressAttachments.LEARNED_POWERS).learn("legacyoftheforce:debris_shield");
        if(!actor.getData(ProgressAttachments.POWER_MASTERY).credit("legacyoftheforce:debris_shield",UUID.randomUUID(),level.getServer().overworld().getGameTime()))
            throw new IllegalStateException("Fixture practice failed");
        actor.getInventory().setItem(0,new ItemStack(Items.IRON_INGOT,4));
        return actor;
    }
}
