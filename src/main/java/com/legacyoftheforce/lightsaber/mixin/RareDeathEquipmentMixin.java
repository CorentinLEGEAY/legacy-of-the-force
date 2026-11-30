package com.legacyoftheforce.lightsaber.mixin;
import com.legacyoftheforce.lightsaber.RareDeaths;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public abstract class RareDeathEquipmentMixin {
    @WrapMethod(method="dropEquipment")
    private void legacyoftheforce$holdUnpaidDeath(Operation<Void> original){if((Object)this instanceof ServerPlayer actor&&RareDeaths.holdEquipment(actor))return;original.call();}
    @WrapOperation(method="dropEquipment",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"))
    private boolean legacyoftheforce$admittedRule(GameRules rules,GameRules.Key<GameRules.BooleanValue> key,Operation<Boolean> original){boolean value=original.call(rules,key);return (Object)this instanceof ServerPlayer actor&&key==GameRules.RULE_KEEPINVENTORY?RareDeaths.keepAtDeath(actor,value):value;}
}
