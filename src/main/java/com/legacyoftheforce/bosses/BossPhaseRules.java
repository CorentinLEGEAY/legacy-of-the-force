package com.legacyoftheforce.bosses;

/** Phase thresholds use doubles to preserve the original health comparisons. */
public final class BossPhaseRules {
    private BossPhaseRules() {}

    public static boolean validThresholds(Object candidate) {
        if (!(candidate instanceof java.util.List<?> values) || values.size() != 2
                || !(values.get(0) instanceof Number early) || !(values.get(1) instanceof Number late)) return false;
        double phaseTwo = early.doubleValue(), phaseThree = late.doubleValue();
        return validPair(phaseTwo, phaseThree);
    }

    private static boolean validPair(double phaseTwo, double phaseThree) {
        return Double.isFinite(phaseTwo) && Double.isFinite(phaseThree)
                && phaseThree > 0 && phaseThree < phaseTwo && phaseTwo < 1;
    }

    public static int phase(float health, float maximumHealth, double phaseTwo, double phaseThree) {
        if (!Float.isFinite(health) || !Float.isFinite(maximumHealth) || health < 0 || maximumHealth <= 0
                || !validPair(phaseTwo, phaseThree))
            throw new IllegalArgumentException("Invalid boss phase inputs");
        return health <= maximumHealth * phaseThree ? 3 : health <= maximumHealth * phaseTwo ? 2 : 1;
    }
}
