package com.legacyoftheforce.bosses;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class BossConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue DUEL_FOOTWORK;
    public static final ModConfigSpec.IntValue FOOTWORK_INTERVAL, RECOVERY_STILL_TICKS;
    public static final ModConfigSpec.DoubleValue FOOTWORK_SIDE, MOBILE_FOOTWORK_SIDE;
    public static final ModConfigSpec.IntValue FOOTWORK_ORBIT_PERIOD;
    public static final ModConfigSpec.DoubleValue HEALTH, DAMAGE, MIN_DAMAGE;
    public static final ModConfigSpec.ConfigValue<java.util.List<? extends Number>> PHASE_THRESHOLDS;
    public static final ModConfigSpec.IntValue MAX_ENERGY;
    public static final ModConfigSpec.IntValue ENERGY_RETRY, NOVA_SLOW_TICKS;
    public static final ModConfigSpec.DoubleValue CLOSE_APPROACH_SQUARED, RANGED_APPROACH_SQUARED, KNOCKBACK_RESISTANCE;
    public static final ModConfigSpec.IntValue CRYO_MATERIALS, CRYO_CRYSTAL_CHANCE;
    public static final ModConfigSpec.IntValue XP, REWARD_COOLDOWN, ARENA_COOLDOWN, RESET_DELAY, WINDUP, MAX_PLAYERS;
    public static final ModConfigSpec.DoubleValue SPEED, ENERGY_REGEN, GROUP_HEALTH, ICE_SPEED, ICE_HEALTH, PULL_SPEED, AIM_RADIUS, GUARD_FACTOR;
    public static final ModConfigSpec.IntValue ICE_LIFETIME, VULNERABILITY, CONTROL_IMMUNITY;
    public static final ModConfigSpec.IntValue INTRO, CREDIT_WINDOW;
    public static final ModConfigSpec.DoubleValue HIT_FRACTION;
    public static final ModConfigSpec.DoubleValue KNIGHT_HEALTH, EXILE_HEALTH, DESERT_DAMAGE, DESERT_STEP, SAND_PUSH;
    public static final ModConfigSpec.IntValue DESERT_XP, DESERT_COUNTER_WINDOW, SAND_DURATION, SAND_INTERVAL, SAND_WEAKNESS;
    public static final ModConfigSpec.IntValue DESERT_MATERIALS;
    public static final ModConfigSpec.IntValue DESERT_COVER_ENERGY;
    public static final ModConfigSpec.IntValue DESERT_CRYSTAL_CHANCE;
    public static final ModConfigSpec.DoubleValue NATURE_HEALTH, ASSASSIN_HEALTH, FOREST_DAMAGE, FOREST_STEP, FOREST_HEAL, FOREST_WARD;
    public static final ModConfigSpec.IntValue FOREST_XP, FOREST_MATERIALS, FOREST_CRYSTAL_CHANCE, ROOT_TICKS, ROOT_RECOVERY, ILLUSION_TICKS, FOREST_WARD_TICKS;
    public static final ModConfigSpec.DoubleValue PROTECTOR_HEALTH, FLAME_HEALTH, VOLCANIC_DAMAGE, VOLCANIC_STEP, BASTION_FACTOR, EMBER_SPEED;
    public static final ModConfigSpec.IntValue VOLCANIC_XP, VOLCANIC_MATERIALS, VOLCANIC_CRYSTAL_CHANCE, VOLCANIC_COUNTER, HEAT_ZONE_TICKS, HEAT_ZONE_INTERVAL, EMBER_BURN_SECONDS, BASTION_TICKS;
    public static final ModConfigSpec.DoubleValue HERMIT_HEALTH, ILLUSION_HEALTH, SWAMP_DAMAGE, SWAMP_STEP, SWAMP_PUSH, SWAMP_WARD, SWAMP_BOLT_SPEED;
    public static final ModConfigSpec.IntValue SWAMP_XP, SWAMP_MATERIALS, SWAMP_CRYSTAL_CHANCE, SWAMP_COUNTER, SWAMP_ILLUSION_TICKS, SWAMP_FEAR_TICKS, SWAMP_FEAR_RECOVERY, SWAMP_ORBIT_TICKS;
    public static final ModConfigSpec.DoubleValue SWAMP_ORBIT_RADIUS, SWAMP_ORBIT_SPEED, SWAMP_ORBIT_ANGLE;
    public static final ModConfigSpec.IntValue SWAMP_CHORUS_TICKS, SWAMP_CHORUS_INTERVAL;
    public static final ModConfigSpec.DoubleValue TEMPLE_HEALTH, RELIC_HEALTH, SACRED_DAMAGE, SACRED_WARD, SACRED_STEP, SACRED_PUSH, DRAIN_MAX_HEAL;
    public static final ModConfigSpec.IntValue SACRED_XP, SACRED_MATERIALS, SACRED_CRYSTAL_CHANCE, SACRED_WARD_TICKS, SACRED_COUNTER, LIGHTNING_TICKS, LIGHTNING_INTERVAL;
    private record AttackValues(ModConfigSpec.IntValue windup, ModConfigSpec.IntValue cooldown, ModConfigSpec.DoubleValue range, ModConfigSpec.DoubleValue damage, ModConfigSpec.IntValue energy) {}
    private static final java.util.Map<BossAttack, AttackValues> ATTACKS = new java.util.EnumMap<>(BossAttack.class);
    static {
        var b = new ModConfigSpec.Builder();
        DUEL_FOOTWORK = b.comment("Native pathfinding between attacks only; never moves a player or retargets a committed attack.")
                .define("combat.duelFootwork",true);
        FOOTWORK_INTERVAL = b.defineInRange("combat.footworkIntervalTicks",10,5,40);
        FOOTWORK_SIDE = b.defineInRange("combat.footworkLateralRatio",.32d,0,1.5);
        MOBILE_FOOTWORK_SIDE = b.defineInRange("combat.mobileFootworkLateralRatio",.65d,0,1.5);
        FOOTWORK_ORBIT_PERIOD = b.defineInRange("combat.footworkDirectionPeriodTicks",40,20,200);
        RECOVERY_STILL_TICKS = b.comment("Stop repositioning this many ticks before the next attack. Parried bosses remain stationary throughout vulnerability.")
                .defineInRange("combat.preAttackStillTicks",12,4,40);
        PHASE_THRESHOLDS = b.comment("Health fractions for phases 2 and 3, in descending order; both strictly between 0 and 1.")
                .define("combat.phaseHealthFractions", java.util.List.<Number>of(.7d, .3d), BossPhaseRules::validThresholds);
        MAX_ENERGY = b.comment("Initial and maximum arena energy. The schema safety limit remains 100; lowering this does not refill a saved boss.")
                .defineInRange("combat.maximumEnergy", 100, 1, 100);
        ENERGY_RETRY = b.defineInRange("combat.insufficientEnergyRetryTicks", 20, 1, 200);
        NOVA_SLOW_TICKS = b.defineInRange("ilum.novaSlownessTicks", 40, 0, 200);
        CLOSE_APPROACH_SQUARED = b.comment("Squared approach distances preserve the original comparisons exactly. 7 is about 2.65 blocks, 36 is 6 blocks.")
                .defineInRange("combat.closeApproachDistanceSquared", 7d, 1, 144);
        RANGED_APPROACH_SQUARED = b.defineInRange("combat.rangedApproachDistanceSquared", 36d, 1, 144);
        KNOCKBACK_RESISTANCE = b.defineInRange("combat.knockbackResistance", .7d, 0, 1);
        HEALTH = b.defineInRange("ilum.health", 220d, BossHealthRules.MIN_HEALTH, BossHealthRules.MAX_HEALTH); DAMAGE = b.defineInRange("ilum.baseDamage", 5d, 1, 40);
        MIN_DAMAGE = b.defineInRange("rewards.minimumContributionDamage", 2d, .1, 100);
        CRYO_CRYSTAL_CHANCE = b.defineInRange("ilum.expeditionCrystalChancePercent", 25, 0, 100);
        CRYO_MATERIALS = b.defineInRange("ilum.rewardFrostAlloy", 3, 1, 16);
        XP = b.defineInRange("ilum.rewardXp", 800, 1, 100000);
        REWARD_COOLDOWN = b.defineInRange("rewards.perPlayerBossCooldownTicks", 72000, 1200, 1728000);
        ARENA_COOLDOWN = b.defineInRange("arena.respawnCooldownTicks", 12000, 200, 1728000);
        RESET_DELAY = b.defineInRange("arena.noPlayersResetTicks", 100, 40, 1200);
        WINDUP = b.defineInRange("combat.minimumWindupTicks", 16, 10, 100);
        MAX_PLAYERS = b.defineInRange("arena.maximumParticipants", 4, 1, BossHealthRules.MAX_PARTICIPANTS);
        SPEED = b.defineInRange("combat.movementSpeed", .24d, .05, .5); ENERGY_REGEN = b.defineInRange("combat.energyRegenerationPerTick", .3d, .05, 2);
        GROUP_HEALTH = b.defineInRange("combat.extraHealthPerAdditionalParticipant", .35d, 0, 1);
        ICE_SPEED = b.defineInRange("ice.projectileSpeed", .28d, .05, .6); ICE_HEALTH = b.defineInRange("ice.health", 10d, 1, 40);
        PULL_SPEED = b.defineInRange("combat.pullSpeed", .2d, .05, .4); AIM_RADIUS = b.defineInRange("combat.lockedAimTolerance", 1.4d, .5, 3);
        GUARD_FACTOR = b.defineInRange("combat.guardedDamageMultiplier", .35d, .1, .9);
        ICE_LIFETIME = b.defineInRange("ice.lifetimeTicks", 160, 40, 400); VULNERABILITY = b.defineInRange("combat.parriedVulnerabilityTicks", 40, 20, 100);
        CONTROL_IMMUNITY = b.defineInRange("combat.forceControlImmunityTicks", 80, 40, 400);
        INTRO = b.defineInRange("combat.introductionTicks", 40, 10, 200); CREDIT_WINDOW = b.defineInRange("rewards.contributionWindowTicks", 600, 100, 2400);
        HIT_FRACTION = b.defineInRange("combat.maximumHealthFractionLostPerHit", .25d, .05, .3);
        KNIGHT_HEALTH = b.defineInRange("tatooine.knightHealth", 250d, BossHealthRules.MIN_HEALTH, BossHealthRules.MAX_HEALTH);
        EXILE_HEALTH = b.defineInRange("tatooine.exileHealth", 270d, BossHealthRules.MIN_HEALTH, BossHealthRules.MAX_HEALTH);
        DESERT_DAMAGE = b.defineInRange("tatooine.baseDamage", 5d, 1, 40);
        DESERT_XP = b.defineInRange("tatooine.rewardXp", 1100, 1, 100000);
        DESERT_MATERIALS = b.defineInRange("tatooine.rewardSilica", 3, 1, 16);
        DESERT_COVER_ENERGY = b.defineInRange("tatooine.coverEnergy", 12, 4, 40);
        DESERT_CRYSTAL_CHANCE = b.defineInRange("tatooine.expeditionCrystalChancePercent", 25, 0, 100);
        NATURE_HEALTH = b.defineInRange("endor.natureHealth", 265d, BossHealthRules.MIN_HEALTH, BossHealthRules.MAX_HEALTH);
        ASSASSIN_HEALTH = b.defineInRange("endor.assassinHealth", 245d, BossHealthRules.MIN_HEALTH, BossHealthRules.MAX_HEALTH);
        FOREST_DAMAGE = b.defineInRange("endor.baseDamage", 5d, 1, 40);
        FOREST_STEP = b.defineInRange("endor.maximumDashDistance", 2.2d, .5, 3);
        FOREST_HEAL = b.defineInRange("endor.renewalHealthFractionPerPhase", .04d, 0, .08);
        FOREST_WARD = b.defineInRange("endor.wardDamageMultiplier", .5d, .2, 1);
        FOREST_WARD_TICKS = b.defineInRange("endor.wardTicks", 50, 20, 80);
        FOREST_XP = b.defineInRange("endor.rewardXp", 1200, 1, 100000);
        FOREST_MATERIALS = b.defineInRange("endor.rewardResin", 3, 1, 16);
        FOREST_CRYSTAL_CHANCE = b.defineInRange("endor.expeditionCrystalChancePercent", 25, 0, 100);
        ROOT_TICKS = b.defineInRange("endor.rootSlowTicks", 24, 10, 40);
        ROOT_RECOVERY = b.defineInRange("endor.rootRecoveryTicks", 160, 80, 400);
        ILLUSION_TICKS = b.defineInRange("endor.illusionTicks", 80, 20, 120);
        PROTECTOR_HEALTH = b.defineInRange("mustafar.protectorHealth", 300d, BossHealthRules.MIN_HEALTH, BossHealthRules.MAX_HEALTH);
        FLAME_HEALTH = b.defineInRange("mustafar.flameLordHealth", 320d, BossHealthRules.MIN_HEALTH, BossHealthRules.MAX_HEALTH);
        VOLCANIC_DAMAGE = b.defineInRange("mustafar.baseDamage", 6d, 1, 40);
        VOLCANIC_STEP = b.defineInRange("mustafar.maximumStepDistance", 2.4d, .5, 3);
        BASTION_FACTOR = b.defineInRange("mustafar.bastionDamageMultiplier", .3d, .2, .8);
        BASTION_TICKS = b.defineInRange("mustafar.bastionTicks", 50, 20, 80);
        EMBER_SPEED = b.defineInRange("mustafar.emberSpeed", .32d, .12, .5);
        EMBER_BURN_SECONDS = b.defineInRange("mustafar.emberBurnSeconds", 1, 0, 2);
        VOLCANIC_XP = b.defineInRange("mustafar.rewardXp", 1500, 1, 100000);
        VOLCANIC_MATERIALS = b.defineInRange("mustafar.rewardSlag", 3, 1, 16);
        VOLCANIC_CRYSTAL_CHANCE = b.defineInRange("mustafar.expeditionCrystalChancePercent", 25, 0, 100);
        VOLCANIC_COUNTER = b.defineInRange("mustafar.counterWindowTicks", 140, 30, 200);
        HEAT_ZONE_TICKS = b.defineInRange("mustafar.heatZoneTicks", 60, 20, 100);
        HEAT_ZONE_INTERVAL = b.defineInRange("mustafar.heatPulseTicks", 20, 15, 40);
        HERMIT_HEALTH = b.defineInRange("dagobah.hermitHealth", 280d, BossHealthRules.MIN_HEALTH, BossHealthRules.MAX_HEALTH);
        ILLUSION_HEALTH = b.defineInRange("dagobah.illusionMasterHealth", 270d, BossHealthRules.MIN_HEALTH, BossHealthRules.MAX_HEALTH);
        SWAMP_DAMAGE = b.defineInRange("dagobah.baseDamage", 5d, 1, 40);
        SWAMP_STEP = b.defineInRange("dagobah.stepDistance", 1.8d, .5, 2.5);
        SWAMP_PUSH = b.defineInRange("dagobah.pushSpeed", .18d, .05, .3);
        SWAMP_WARD = b.defineInRange("dagobah.stoneWardDamageMultiplier", .5d, .3, 1);
        SWAMP_BOLT_SPEED = b.defineInRange("dagobah.boltSpeed", .24d, .1, .4);
        SWAMP_XP = b.defineInRange("dagobah.rewardXp", 1400, 1, 100000);
        SWAMP_MATERIALS = b.defineInRange("dagobah.rewardEssence", 3, 1, 16);
        SWAMP_CRYSTAL_CHANCE = b.defineInRange("dagobah.expeditionCrystalChancePercent", 25, 0, 100);
        SWAMP_COUNTER = b.defineInRange("dagobah.counterWindowTicks", 140, 40, 240);
        SWAMP_ILLUSION_TICKS = b.defineInRange("dagobah.illusionTicks", 100, 30, 120);
        SWAMP_FEAR_TICKS = b.defineInRange("dagobah.fearWeaknessTicks", 24, 10, 40);
        SWAMP_FEAR_RECOVERY = b.defineInRange("dagobah.fearRecoveryTicks", 160, 80, 400);
        SWAMP_ORBIT_TICKS = b.defineInRange("dagobah.stoneOrbitTicks", 100, 40, 160);
        SWAMP_ORBIT_RADIUS = b.defineInRange("dagobah.stoneOrbitRadius", 1.5d, .9, 2);
        SWAMP_ORBIT_SPEED = b.defineInRange("dagobah.stoneOrbitStep", .12d, .04, .2);
        SWAMP_ORBIT_ANGLE = b.defineInRange("dagobah.stoneOrbitRadiansPerTick", .04d, .01, .08);
        SWAMP_CHORUS_TICKS = b.defineInRange("dagobah.chorusTicks", 40, 20, 80);
        SWAMP_CHORUS_INTERVAL = b.defineInRange("dagobah.chorusPulseTicks", 20, 15, 40);
        DESERT_STEP = b.defineInRange("tatooine.stepDistance", 1.6d, .4, 2.5);
        SAND_PUSH = b.defineInRange("tatooine.pushSpeed", .24d, .05, .4);
        DESERT_COUNTER_WINDOW = b.defineInRange("tatooine.counterWindowTicks", 100, 20, 200);
        SAND_DURATION = b.defineInRange("tatooine.stormDurationTicks", 60, 20, 100);
        SAND_INTERVAL = b.defineInRange("tatooine.stormPulseTicks", 20, 15, 40);
        SAND_WEAKNESS = b.defineInRange("tatooine.stormWeaknessTicks", 30, 0, 60);
        TEMPLE_HEALTH = b.defineInRange("jedha.templeGuardianHealth", 310d, BossHealthRules.MIN_HEALTH, BossHealthRules.MAX_HEALTH);
        RELIC_HEALTH = b.defineInRange("jedha.relicLordHealth", 300d, BossHealthRules.MIN_HEALTH, BossHealthRules.MAX_HEALTH);
        SACRED_DAMAGE = b.defineInRange("jedha.baseDamage", 6d, 1, 40);
        SACRED_WARD = b.defineInRange("jedha.wardDamageMultiplier", .4d, .2, .9);
        SACRED_STEP = b.defineInRange("jedha.maximumStepDistance", 1.6d, .5, 2.5);
        SACRED_PUSH = b.defineInRange("jedha.pushSpeed", .2d, .05, .3);
        DRAIN_MAX_HEAL = b.defineInRange("jedha.maximumDrainHealPerPhase", 3d, 0, 6);
        SACRED_XP = b.defineInRange("jedha.rewardXp", 1700, 1, 100000);
        SACRED_MATERIALS = b.defineInRange("jedha.rewardRelicDust", 3, 1, 16);
        SACRED_CRYSTAL_CHANCE = b.defineInRange("jedha.expeditionCrystalChancePercent", 25, 0, 100);
        SACRED_WARD_TICKS = b.defineInRange("jedha.wardTicks", 60, 20, 100);
        SACRED_COUNTER = b.defineInRange("jedha.counterWindowTicks", 140, 40, 240);
        LIGHTNING_TICKS = b.defineInRange("jedha.lightningChannelTicks", 36, 24, 60);
        LIGHTNING_INTERVAL = b.defineInRange("jedha.lightningPulseTicks", 12, 10, 20);
        for (var a : BossAttack.values()) {
            String key = "attacks." + a.name().toLowerCase(java.util.Locale.ROOT) + ".";
            ATTACKS.put(a, new AttackValues(b.defineInRange(key + "windupTicks", a.windup, 10, 200), b.defineInRange(key + "cooldownTicks", a.cooldown, 10, 400),
                    b.defineInRange(key + "range", a.range, 1, 12), b.defineInRange(key + "damageMultiplier", a.damage, 0, 4), b.defineInRange(key + "energy", a.energy, 0, 100)));
        }
        SPEC = b.build();
    }
    private static final java.util.concurrent.atomic.AtomicBoolean INVALID_HEALTH_REPORTED=new java.util.concurrent.atomic.AtomicBoolean();
    private static final java.util.concurrent.atomic.AtomicBoolean INVALID_PHASES_REPORTED=new java.util.concurrent.atomic.AtomicBoolean();
    static int phase(float health, float maximumHealth) {
        var thresholds = PHASE_THRESHOLDS.get();
        if (!BossPhaseRules.validThresholds(thresholds)) {
            if (INVALID_PHASES_REPORTED.compareAndSet(false, true))
                com.legacyoftheforce.LegacyOfTheForce.LOGGER.warn("Invalid boss phase thresholds; using 0.7/0.3 until configuration is corrected");
            thresholds = java.util.List.of(.7d, .3d);
        }
        return BossPhaseRules.phase(health, maximumHealth, thresholds.get(0).doubleValue(), thresholds.get(1).doubleValue());
    }
    static double health(int participants) {
        double base=HEALTH.get(),extra=GROUP_HEALTH.get();
        if(!Double.isFinite(base) || !Double.isFinite(extra)) {
            if(INVALID_HEALTH_REPORTED.compareAndSet(false,true)) com.legacyoftheforce.LegacyOfTheForce.LOGGER.warn("Non-finite boss health configuration; using safe default for the invalid value");
            if(!Double.isFinite(base)) base=220;if(!Double.isFinite(extra)) extra=.35;
        }
        return BossHealthRules.scaled(Math.clamp(base,BossHealthRules.MIN_HEALTH,BossHealthRules.MAX_HEALTH),Math.clamp(extra,0,1),participants);
    }
    static int windup(BossAttack attack) { return Math.max(WINDUP.get(), ATTACKS.get(attack).windup.get()); }
    static double health(BossKind kind, int participants) {
        if (!kind.desert() && !kind.forest() && !kind.volcanic() && !kind.swamp() && !kind.sacred()) return health(participants);
        double base = switch (kind) { case WANDERING_KNIGHT -> KNIGHT_HEALTH.get(); case DESERT_EXILE -> EXILE_HEALTH.get(); case NATURE_KEEPER -> NATURE_HEALTH.get(); case NIGHT_ASSASSIN -> ASSASSIN_HEALTH.get(); case RUINS_PROTECTOR -> PROTECTOR_HEALTH.get(); case FLAME_LORD -> FLAME_HEALTH.get(); case FORCE_HERMIT -> HERMIT_HEALTH.get(); case ILLUSION_MASTER -> ILLUSION_HEALTH.get(); case TEMPLE_GUARDIAN -> TEMPLE_HEALTH.get(); default -> RELIC_HEALTH.get(); }, extra = GROUP_HEALTH.get();
        return BossHealthRules.scaled(Double.isFinite(base) ? Math.clamp(base, BossHealthRules.MIN_HEALTH, BossHealthRules.MAX_HEALTH) : 250,
                Double.isFinite(extra) ? Math.clamp(extra, 0, 1) : .35, participants);
    }
    static int xp(BossKind kind) { return kind.sacred() ? SACRED_XP.get() : kind.swamp() ? SWAMP_XP.get() : kind.volcanic() ? VOLCANIC_XP.get() : kind.forest() ? FOREST_XP.get() : kind.desert() ? DESERT_XP.get() : XP.get(); }
    static float damage(BossKind kind, BossAttack attack) { return kind.sacred() ? (float)(SACRED_DAMAGE.get() * ATTACKS.get(attack).damage.get()) : kind.swamp() ? (float)(SWAMP_DAMAGE.get() * ATTACKS.get(attack).damage.get()) : kind.volcanic() ? (float)(VOLCANIC_DAMAGE.get() * ATTACKS.get(attack).damage.get()) : kind.forest() ? (float)(FOREST_DAMAGE.get() * ATTACKS.get(attack).damage.get()) : kind.desert() ? (float)(DESERT_DAMAGE.get() * ATTACKS.get(attack).damage.get()) : damage(attack); }
    static int cooldown(BossAttack attack) { return ATTACKS.get(attack).cooldown.get(); }
    static double range(BossAttack attack) { return ATTACKS.get(attack).range.get(); }
    static float damage(BossAttack attack) { return (float)(DAMAGE.get() * ATTACKS.get(attack).damage.get()); }
    static int energy(BossAttack attack) { return ATTACKS.get(attack).energy.get(); }
    private BossConfig() {}
}
