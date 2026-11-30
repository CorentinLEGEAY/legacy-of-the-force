package com.legacyoftheforce.lightsaber.mixin;
import com.legacyoftheforce.lightsaber.SaberItemTransfers;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.raid.Raider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Every pinned native override owns its pickup body; inherited guards alone are insufficient. */
@Mixin({Mob.class,Dolphin.class,Panda.class,Raider.class,Fox.class,Allay.class,Pillager.class,Piglin.class,Villager.class})
public abstract class RareMobPickupMixin {
    @Inject(method="pickUpItem",at=@At("HEAD"),cancellable=true)
    private void legacyoftheforce$keepRareOnGround(ItemEntity source,CallbackInfo callback){if(SaberItemTransfers.relevant(source.getItem())||SaberItemTransfers.worldLocked(source))callback.cancel();}
}
