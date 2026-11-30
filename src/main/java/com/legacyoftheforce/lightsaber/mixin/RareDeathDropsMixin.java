package com.legacyoftheforce.lightsaber.mixin;
import com.legacyoftheforce.lightsaber.RareDeaths;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import java.util.Collection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class RareDeathDropsMixin {
    @WrapOperation(method="dropAllDeathLoot",at=@At(value="INVOKE",target="Lnet/neoforged/neoforge/common/CommonHooks;onLivingDrops(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;Ljava/util/Collection;Z)Z"))
    private boolean legacyoftheforce$publishOwnedBatch(LivingEntity entity,DamageSource source,Collection<ItemEntity> drops,boolean recent,Operation<Boolean> original){
        if(entity instanceof ServerPlayer actor)RareDeaths.addMenuDrops(actor,drops);
        boolean canceled=original.call(entity,source,drops,recent);
        return entity instanceof ServerPlayer actor?RareDeaths.finishDrops(actor,drops,canceled):canceled;
    }
}
