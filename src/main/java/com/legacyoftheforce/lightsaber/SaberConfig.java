package com.legacyoftheforce.lightsaber;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class SaberConfig {
    public static final ModConfigSpec.IntValue HUD_INTERVAL;
    public static final ModConfigSpec.IntValue CORRUPT_LEVEL,PURIFY_LEVEL,CORRUPT_ALIGNMENT,PURIFY_ALIGNMENT,CORRUPT_REAGENT,PURIFY_REAGENT,CORRUPT_BLAZE,PURIFY_AMETHYST,FOCUS_REAGENT;
    public static final ModConfigSpec.DoubleValue CORRUPTED_DAMAGE,PURIFIED_PARRY;
    public static final ModConfigSpec.DoubleValue DEFENSIVE_DAMAGE,AGGRESSIVE_DAMAGE,DEFENSIVE_ATTACK_COST,AGGRESSIVE_ATTACK_COST,DEFENSIVE_GUARD_COST,AGGRESSIVE_GUARD_COST,DEFENSIVE_PARRY,AGGRESSIVE_PARRY;
    public static final ModConfigSpec.DoubleValue COUNTER_COST,COUNTER_BONUS,COMBO_BONUS,COMBO_COST,COMBO_MIN_DAMAGE,MELEE_DAMAGE_CAP,DODGE_COST,DODGE_DISTANCE,DEFLECT_COST,DEFLECT_SPEED,DEFLECT_RETENTION,DEFLECT_DAMAGE_CAP;
    public static final ModConfigSpec.IntValue STYLE_INTERVAL,COUNTER_WINDOW,COMBO_WINDOW,COMBO_HITS,DODGE_COOLDOWN,DEFLECT_GRACE,TECHNIQUE_PATH_CELLS;
    public record FormValues(ModConfigSpec.IntValue level,ModConfigSpec.DoubleValue damage,ModConfigSpec.DoubleValue attackCost,ModConfigSpec.DoubleValue guardCost,ModConfigSpec.DoubleValue parry) {}
    public static final java.util.Map<SaberForm,FormValues> FORMS=new java.util.EnumMap<>(SaberForm.class);
    public static final ModConfigSpec.IntValue FORM_INTERVAL;
    public static final ModConfigSpec.DoubleValue TWIN_OFFHAND_COST,TWIN_OFFHAND_DAMAGE;
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue MINED_PURITY_MIN, MINED_PURITY_MAX, MINED_STABILITY_MIN, MINED_STABILITY_MAX;
    public static final ModConfigSpec.IntValue CRAFT_INTERVAL, TRANSFER_BUDGET, TRANSFER_RETRY, TRANSFER_LOAD_TIMEOUT;
    public static final ModConfigSpec.IntValue STORAGE_INTERVAL,TRANSFER_INTERVAL;
    public static final ModConfigSpec.IntValue ACTIVATION_INTERVAL;
    public static final ModConfigSpec.IntValue WEAR_PER_ATTACK, MAINTENANCE_IRON, MAINTENANCE_REDSTONE;
    public static final ModConfigSpec.DoubleValue DISMANTLE_RETURN, MINIMUM_CONDITION_DAMAGE;
    public static final ModConfigSpec.IntValue PARRY_WINDOW, PARRY_COOLDOWN, RECOVERY_DELAY;
    public static final ModConfigSpec.DoubleValue ATTACK_COST, PARRY_COST, ENDURANCE_RECOVERY, PARRY_REDUCTION;
    public static final ModConfigSpec.IntValue BOND_2, BOND_3, BOND_4, BOND_WINDOW, BOND_CAP, BOND_COOLDOWN, BOND_AMETHYST, BOND_LAPIS;
    public static final ModConfigSpec.DoubleValue BOND_BONUS, BOND_MIN_HEALTH, BOND_MIN_DAMAGE;
    public static final ModConfigSpec.DoubleValue CRYSTAL_PURITY, CRYSTAL_STABILITY, BASE_DAMAGE, PURITY_DAMAGE, ATTACKS_PER_SECOND, BLUE_PARRY_BONUS, SOUND_VOLUME;
    static {
        var builder = new ModConfigSpec.Builder();
        HUD_INTERVAL=builder.defineInRange("combat.hudSnapshotIntervalTicks",5,2,40);
        FORM_INTERVAL=builder.defineInRange("forms.changeIntervalTicks",80,20,400);
        TWIN_OFFHAND_COST=builder.defineInRange("forms.twin.offhandCostMultiplier",1.6,1.2,2.5);
        TWIN_OFFHAND_DAMAGE=builder.defineInRange("forms.twin.offhandDamageMultiplier",1.1,1,1.3);
        for(var form:SaberForm.values())if(form!=SaberForm.BASIC){String key="forms."+form.key()+".";FORMS.put(form,new FormValues(
                builder.defineInRange(key+"requiredLevel",form.level,1,100),builder.defineInRange(key+"damageMultiplier",form.damage,.5,1.3),
                builder.defineInRange(key+"attackCostMultiplier",form.attackCost,.7,2),builder.defineInRange(key+"guardCostMultiplier",form.guardCost,.6,2),
                builder.defineInRange(key+"parryBonus",form.parry,-.1,.1)));}
        CORRUPT_LEVEL=builder.defineInRange("ritual.corruptionMinimumLevel",35,1,100);
        PURIFY_LEVEL=builder.defineInRange("ritual.purificationMinimumLevel",35,1,100);
        CORRUPT_ALIGNMENT=builder.defineInRange("ritual.corruptionMaximumAlignmentTenths",-500,-1000,-1);
        PURIFY_ALIGNMENT=builder.defineInRange("ritual.purificationMinimumAlignmentTenths",500,1,1000);
        CORRUPT_REAGENT=builder.defineInRange("ritual.mustafarSlagCost",3,1,64);
        PURIFY_REAGENT=builder.defineInRange("ritual.jedhaRelicDustCost",3,1,64);
        CORRUPT_BLAZE=builder.defineInRange("ritual.corruptionBlazePowder",2,1,64);
        PURIFY_AMETHYST=builder.defineInRange("ritual.purificationAmethyst",4,1,64);
        FOCUS_REAGENT=builder.defineInRange("ritual.focusDagobahEssenceCost",1,1,64);
        CORRUPTED_DAMAGE=builder.defineInRange("ritual.corruptedDamageBonus",.25,0,1);
        PURIFIED_PARRY=builder.defineInRange("ritual.purifiedParryBonus",.02,0,.1);
        DEFENSIVE_DAMAGE=builder.defineInRange("style.defensiveDamageMultiplier",.85,.5,1);
        AGGRESSIVE_DAMAGE=builder.defineInRange("style.aggressiveDamageMultiplier",1.15,1,1.5);
        DEFENSIVE_ATTACK_COST=builder.defineInRange("style.defensiveAttackCostMultiplier",.9,.5,1.5);
        AGGRESSIVE_ATTACK_COST=builder.defineInRange("style.aggressiveAttackCostMultiplier",1.25,1,2);
        DEFENSIVE_GUARD_COST=builder.defineInRange("style.defensiveGuardCostMultiplier",.8,.5,1);
        AGGRESSIVE_GUARD_COST=builder.defineInRange("style.aggressiveGuardCostMultiplier",1.25,1,2);
        DEFENSIVE_PARRY=builder.defineInRange("style.defensiveParryBonus",.1,0,.2);
        AGGRESSIVE_PARRY=builder.defineInRange("style.aggressiveParryBonus",-.15,-.3,0);
        STYLE_INTERVAL=builder.defineInRange("style.switchIntervalTicks",20,1,1200);
        TECHNIQUE_PATH_CELLS=builder.defineInRange("combat.maximumTechniquePathCells",512,32,2048);
        COUNTER_WINDOW=builder.defineInRange("combat.counterWindowTicks",12,1,40);
        COUNTER_COST=builder.defineInRange("combat.counterExtraEndurance",6.0,0,50);
        COUNTER_BONUS=builder.defineInRange("combat.counterDamageBonus",.2,0,.5);
        COMBO_WINDOW=builder.defineInRange("combat.comboWindowTicks",24,5,60);
        COMBO_HITS=builder.defineInRange("combat.maximumComboHits",3,2,5);
        COMBO_BONUS=builder.defineInRange("combat.comboDamageBonusPerStep",.05,0,.1);
        COMBO_COST=builder.defineInRange("combat.comboExtraEndurancePerStep",.1,0,.25);
        COMBO_MIN_DAMAGE=builder.defineInRange("combat.minimumComboHealthDamage",1.0,.1,20);
        MELEE_DAMAGE_CAP=builder.defineInRange("combat.maximumTechniqueHitDamage",40.0,1,100);
        DODGE_COST=builder.defineInRange("combat.dodgeEndurance",18.0,1,100);
        DODGE_DISTANCE=builder.defineInRange("combat.dodgeDistance",1.25,.25,2);
        DODGE_COOLDOWN=builder.defineInRange("combat.dodgeCooldownTicks",40,10,1200);
        DEFLECT_COST=builder.defineInRange("combat.deflectExtraEndurance",4.0,0,50);
        DEFLECT_SPEED=builder.defineInRange("combat.maximumReflectedArrowSpeed",1.5,.1,2);
        DEFLECT_RETENTION=builder.defineInRange("combat.reflectedArrowRetainedSpeed",.8,.1,1);
        DEFLECT_DAMAGE_CAP=builder.defineInRange("combat.maximumReflectedArrowBaseDamage",8.0,1,20);
        DEFLECT_GRACE=builder.defineInRange("combat.reflectedArrowOwnerGraceTicks",5,1,10);
        WEAR_PER_ATTACK = builder.defineInRange("maintenance.wearPerAttack",1,0,5);
        MAINTENANCE_IRON = builder.defineInRange("maintenance.ironCost",2,0,64);
        MAINTENANCE_REDSTONE = builder.defineInRange("maintenance.redstoneCost",1,0,64);
        DISMANTLE_RETURN = builder.defineInRange("workshop.dismantleReturnRatio",1.0,0.0,1.0);
        MINIMUM_CONDITION_DAMAGE = builder.defineInRange("maintenance.minimumDamageMultiplier",.65,.1,1.0);
        TRANSFER_BUDGET = builder.worldRestart().defineInRange("transfer.maximumPending", 256, 1, 1024);
        TRANSFER_RETRY = builder.defineInRange("transfer.retryTicks", 20, 1, 1200);
        TRANSFER_LOAD_TIMEOUT = builder.defineInRange("transfer.chunkLoadTimeoutTicks", 200, 20, 2400);
        STORAGE_INTERVAL = builder.defineInRange("storage.minimumClickTicks",1,1,20);
        MINED_PURITY_MIN = builder.defineInRange("ilum.minedPurityMinimum", .55, 0, 1);
        MINED_PURITY_MAX = builder.defineInRange("ilum.minedPurityMaximum", .90, 0, 1);
        MINED_STABILITY_MIN = builder.defineInRange("ilum.minedStabilityMinimum", .60, 0, 1);
        MINED_STABILITY_MAX = builder.defineInRange("ilum.minedStabilityMaximum", .95, 0, 1);
        BOND_2 = builder.defineInRange("bond.harmonizedThreshold", 30, 1, 999998);
        BOND_3 = builder.defineInRange("bond.resonantThreshold", 90, 2, 999999);
        BOND_4 = builder.defineInRange("bond.legendaryThreshold", 180, 3, 1000000);
        BOND_WINDOW = builder.defineInRange("bond.practiceWindowTicks", 1200, 20, 72000);
        BOND_CAP = builder.defineInRange("bond.practiceWindowCap", 20, 1, 64);
        BOND_COOLDOWN = builder.defineInRange("bond.practiceCooldownTicks", 20, 1, 1200);
        BOND_AMETHYST = builder.defineInRange("bond.ritualAmethyst", 4, 1, 64);
        BOND_LAPIS = builder.defineInRange("bond.ritualLapis", 2, 1, 64);
        BOND_BONUS = builder.defineInRange("bond.parryBonusPerLevel", .05, 0, .05);
        BOND_MIN_HEALTH = builder.defineInRange("bond.minimumEnemyMaxHealth", 10.0, 1.0, 200.0);
        BOND_MIN_DAMAGE = builder.defineInRange("bond.minimumParryIncomingDamage", 1.0, 0.1, 100.0);
        CRAFT_INTERVAL = builder.defineInRange("craftIntervalTicks", 10, 1, 1200);
        ACTIVATION_INTERVAL = builder.defineInRange("activationIntervalTicks", 10, 1, 1200);
        PARRY_WINDOW = builder.defineInRange("combat.parryWindowTicks", 6, 1, 10);
        PARRY_COOLDOWN = builder.defineInRange("combat.parryCooldownTicks", 24, 11, 1200);
        RECOVERY_DELAY = builder.defineInRange("combat.recoveryDelayTicks", 20, 1, 1200);
        ATTACK_COST = builder.defineInRange("combat.attackEndurance", 8.0, 1.0, 100.0);
        PARRY_COST = builder.defineInRange("combat.parryEndurance", 12.0, 1.0, 100.0);
        ENDURANCE_RECOVERY = builder.defineInRange("combat.endurancePerTick", 0.25, 0.01, 2.0);
        PARRY_REDUCTION = builder.defineInRange("combat.parryReduction", 0.65, 0.0, 0.85);
        CRYSTAL_PURITY = builder.defineInRange("ilum.initialPurity", 0.75, 0.0, 1.0);
        CRYSTAL_STABILITY = builder.defineInRange("ilum.initialStability", 0.85, 0.0, 1.0);
        BASE_DAMAGE = builder.defineInRange("combat.baseDamage", 6.0, 1.0, 30.0);
        PURITY_DAMAGE = builder.defineInRange("combat.purityDamageBonus", 2.0, 0.0, 10.0);
        ATTACKS_PER_SECOND = builder.defineInRange("combat.attacksPerSecond", 1.6, 0.1, 4.0);
        BLUE_PARRY_BONUS = builder.defineInRange("ilum.parryBonus", 0.1, 0.0, 0.3);
        SOUND_VOLUME = builder.defineInRange("soundVolume", 0.5, 0.0, 1.0);
        TRANSFER_INTERVAL=builder.defineInRange("transfer.minimumActionIntervalTicks",10,1,1200);
        SPEC = builder.build();
    }
    private SaberConfig() {}
    public static KyberBond.Rules bondRules() { return new KyberBond.Rules(BOND_2.get(), BOND_3.get(), BOND_4.get(), BOND_WINDOW.get(), BOND_CAP.get(), BOND_COOLDOWN.get()); }
}
