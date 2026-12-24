package lumenraku.classicdragonbreath.breath;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChargeMathTest {
    @Test
    void everyChargeAcceleratesAtSevenHundredths() {
        // Lightning uses the fire and ice speed instead of the near-instant 1.12.2 one.
        assertEquals(0.07D, ChargeMath.chargeSpeed(), 1e-9);
    }

    @Test
    void breathBlastIsTwoPlusStageExceptLightning() {
        assertEquals(5F, ChargeMath.breathBlastSize(false, 3), 1e-6);
        assertEquals(7.5F, ChargeMath.breathBlastSize(true, 3), 1e-6);
        assertEquals(6F, ChargeMath.chargeBlastSize(4), 1e-6);
    }

    @Test
    void explosionDamageFollowsVanillaFormula() {
        // impact 1 (center, fully exposed): (1 + 1) / 2 x 7 x 10 + 1 = 71
        assertEquals(71F, ChargeMath.explosionDamage(1.0D, 7.0D, 10.0D, false), 1e-6);
        // impact 0.5: (0.25 + 0.5) / 2 x 6 x 8 + 1 = 19, rounded down
        assertEquals(19F, ChargeMath.explosionDamage(0.5D, 6.0D, 8.0D, false), 1e-6);
    }

    @Test
    void alliesTakeAThird() {
        assertEquals(71F / 3F, ChargeMath.explosionDamage(1.0D, 7.0D, 10.0D, true), 1e-5);
    }
}
