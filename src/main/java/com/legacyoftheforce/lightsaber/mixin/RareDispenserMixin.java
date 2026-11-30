package com.legacyoftheforce.lightsaber.mixin;
import com.legacyoftheforce.lightsaber.SaberItemTransfers;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin({DispenserBlock.class,DropperBlock.class})
public abstract class RareDispenserMixin {
    @WrapOperation(method="dispenseFrom",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/entity/DispenserBlockEntity;getRandomSlot(Lnet/minecraft/util/RandomSource;)I"))
    private int legacyoftheforce$keepSelectedRare(DispenserBlockEntity source,RandomSource random,Operation<Integer> original){int slot=original.call(source,random);return slot>=0&&SaberItemTransfers.relevant(source.getItem(slot))?-1:slot;}
}
