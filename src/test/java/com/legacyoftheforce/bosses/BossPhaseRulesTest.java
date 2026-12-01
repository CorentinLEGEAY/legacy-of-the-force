package com.legacyoftheforce.bosses;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BossPhaseRulesTest {
    @Test void thresholdsAreValidatedTogetherIncludingOrderingAndFiniteNumbers() {
        var spec = (ModConfigSpec.ValueSpec) BossConfig.SPEC.getSpec().get("combat.phaseHealthFractions");
        assertTrue(spec.test(List.of(.7, .3)));
        assertTrue(spec.test(List.of(.85, .15)));
        for (var invalid : List.of(List.of(.3, .7), List.of(.7, .7), List.of(1d, .3),
                List.of(.7, 0d), List.of(.7), List.of(.7, .3, .1), List.of(Double.NaN, .3),
                List.of(.7, Double.POSITIVE_INFINITY), List.of("0.7", "0.3"))) {
            assertFalse(spec.test(invalid), invalid.toString());
            assertEquals(List.of(.7, .3), spec.correct(invalid));
        }
    }

    @Test void defaultPhasesKeepTheExactOriginalDoubleComparisonAtFloatBoundaries() {
        for (float maximum : new float[]{40, 220, 297, 418.5f, 1024}) {
            for (double threshold : new double[]{.3, .7}) {
                float boundary = (float) (maximum * threshold);
                for (float health : new float[]{0, Math.nextDown(boundary), boundary, Math.nextUp(boundary), maximum}) {
                    int original = health <= maximum * .3 ? 3 : health <= maximum * .7 ? 2 : 1;
                    assertEquals(original, BossPhaseRules.phase(health, maximum, .7, .3));
                }
            }
        }
        assertEquals(2, BossPhaseRules.phase(160, 200, .85, .15));
        assertEquals(3, BossPhaseRules.phase(30, 200, .85, .15));
        assertThrows(IllegalArgumentException.class, () -> BossPhaseRules.phase(Float.NaN, 200, .7, .3));
        assertThrows(IllegalArgumentException.class, () -> BossPhaseRules.phase(20, 0, .7, .3));
    }

    @Test void energyConfigurationCannotExceedTheExistingSaveSchemaSafetyLimit() {
        var spec = (ModConfigSpec.ValueSpec) BossConfig.SPEC.getSpec().get("combat.maximumEnergy");
        assertTrue(spec.test(1)); assertTrue(spec.test(100));
        assertFalse(spec.test(0)); assertFalse(spec.test(101));
    }
}
