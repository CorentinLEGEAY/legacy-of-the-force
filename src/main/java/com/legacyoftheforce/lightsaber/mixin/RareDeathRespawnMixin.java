package com.legacyoftheforce.lightsaber.mixin;
import com.legacyoftheforce.lightsaber.RareDeaths;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PlayerList.class)
public abstract class RareDeathRespawnMixin {
    @WrapMethod(method="respawn")
    private ServerPlayer legacyoftheforce$settleDeath(ServerPlayer previous,boolean dimensionReturn,Entity.RemovalReason reason,Operation<ServerPlayer> original){
        if(!dimensionReturn&&RareDeaths.blockRespawn(previous)){previous.connection.disconnect(Component.translatable("saber.legacyoftheforce.death_pending"));return previous;}
        var current=original.call(previous,dimensionReturn,reason);if(!dimensionReturn)RareDeaths.afterRespawn(current);return current;
    }
}
