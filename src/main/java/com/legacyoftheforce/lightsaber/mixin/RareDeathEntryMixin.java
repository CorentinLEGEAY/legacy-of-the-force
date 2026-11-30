package com.legacyoftheforce.lightsaber.mixin;
import com.legacyoftheforce.lightsaber.RareDeaths;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerPlayer.class)
public abstract class RareDeathEntryMixin {
    @WrapOperation(method="die",at=@At(value="INVOKE",target="Lnet/neoforged/neoforge/common/CommonHooks;onLivingDeath(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;)Z"))
    private boolean legacyoftheforce$admitDeath(LivingEntity entity,DamageSource source,Operation<Boolean> original){boolean canceled=original.call(entity,source);if(!canceled)RareDeaths.admit((ServerPlayer)entity);return canceled;}
    @WrapOperation(method="restoreFrom",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"))
    private boolean legacyoftheforce$deathTimeRule(GameRules rules,GameRules.Key<GameRules.BooleanValue> key,Operation<Boolean> original,@Local(argsOnly=true) ServerPlayer previous){boolean value=original.call(rules,key);return key==GameRules.RULE_KEEPINVENTORY?RareDeaths.keepOnRespawn(previous,value):value;}
}
