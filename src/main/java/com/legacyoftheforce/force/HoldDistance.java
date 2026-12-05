package com.legacyoftheforce.force;

/** A session's requested distance, bounded again whenever the actor's reach changes. */
final class HoldDistance {
    private HoldDistance() {}

    static double bound(double requested, double reach) {
        if (!Double.isFinite(requested) || !Double.isFinite(reach) || reach < 0)
            throw new IllegalArgumentException("Invalid hold distance or reach");
        double maximum = Math.max(0, reach - .5);
        return Math.max(Math.min(1, maximum), Math.min(maximum, requested));
    }

    static double adjust(double requested, boolean farther, double step, double reach) {
        if (!Double.isFinite(step) || step <= 0)
            throw new IllegalArgumentException("Invalid hold distance step");
        return bound(bound(requested, reach) + (farther ? step : -step), reach);
    }
}
