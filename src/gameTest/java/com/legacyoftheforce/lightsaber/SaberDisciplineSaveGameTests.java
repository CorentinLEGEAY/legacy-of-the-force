package com.legacyoftheforce.lightsaber;

import com.legacyoftheforce.core.operation.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.function.Consumer;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("legacyoftheforce")
@PrefixGameTestTemplate(false)
public final class SaberDisciplineSaveGameTests {
    @GameTest(template="empty",timeoutTicks=100)
    public static void teachingAndSelectionRefuseMissingNativeFieldsDespiteAValidCheckpoint(GameTestHelper helper)throws Exception{
        for(boolean teaching:List.of(true,false))for(var field:List.of("Inventory","EnderItems","discipline")){
            var profile=new GameProfile(UUID.randomUUID(),"DisciplineTest");var player=new ServerPlayer(helper.getLevel().getServer(),helper.getLevel(),profile,ClientInformation.createDefault());
            player.connection=new FakePlayer(helper.getLevel(),profile).connection;
            player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            for(int tick=0;tick<61;tick++)player.tick();
            player.setPos(helper.absolutePos(new net.minecraft.core.BlockPos(1,1,1)).getCenter());
            player.getInventory().setItem(0,SaberContent.holocron("precision"));player.getInventory().setItem(1,new ItemStack(Items.QUARTZ,7));player.getEnderChestInventory().setItem(0,new ItemStack(Items.DIAMOND,3));
            if(!teaching)player.getData(SaberContent.DISCIPLINE).learn(SaberForm.PRECISION);
            var changed=new AtomicBoolean();var error=new AtomicReference<Exception>();
            Consumer<PlayerEvent.SaveToFile> strip=event->{
                if(event.getEntity()!=player||changed.get())return;
                try{
                    var path=event.getPlayerDirectory().toPath().resolve(event.getPlayerUUID()+".dat");var raw=AtomicNbtFile.read(path,4*1024*1024);
                    if(field.equals("discipline"))raw.getCompound("neoforge:attachments").remove("legacyoftheforce:saber_discipline");else raw.put(field,new ListTag());
                    AtomicNbtFile.write(path,raw,4*1024*1024);changed.set(true);
                }catch(Exception failure){error.set(failure);}
            };
            boolean accepted;NeoForge.EVENT_BUS.addListener(strip);
            try{
                if(teaching){var item=player.getMainHandItem().getItem();accepted=item.use(player.level(),player,InteractionHand.MAIN_HAND).getResult()!=InteractionResult.FAIL;}
                else accepted=SaberForms.select(player,SaberForm.BASIC);
            }finally{NeoForge.EVENT_BUS.unregister(strip);}
            helper.assertTrue(changed.get()&&error.get()==null&&!accepted,"The actual producer must reject missing "+field+" after "+(teaching?"teaching":"selection"));
            var stored=new VerifiedPlayerSaveBarrier().read(player);var checkpoint=new PlayerSaveCheckpoint(stored.getCompound("neoforge:attachments").getCompound(PlayerSaveCheckpoint.ID));
            helper.assertTrue(checkpoint.generation()==player.getData(PlayerSaveCheckpoint.TYPE.get()).generation(),"The genuine native checkpoint must remain valid");
            helper.assertTrue(player.getData(SaberContent.DISCIPLINE).knows(SaberForm.PRECISION),"Do not roll back live learned knowledge after uncertain IO");
            helper.assertTrue(teaching==player.getMainHandItem().isEmpty(),"Only actual teaching consumes the one device; selection does not invent an inventory rollback");
            SaberDisciplineSave.persist(player);
        }
        helper.succeed();
    }
    private SaberDisciplineSaveGameTests(){}
}
