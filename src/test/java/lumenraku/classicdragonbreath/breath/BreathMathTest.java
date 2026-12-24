package lumenraku.classicdragonbreath.breath;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BreathMathTest {
    @Test
    void accelerationGroundIsTenthOfUnit() {
        double[] a = BreathMath.acceleration(3, 0, 4, false, 4);
        assertArrayEquals(new double[]{0.06, 0, 0.08}, a, 1e-9);
    }

    @Test
    void accelerationFlyingScalesByFourTimesStage() {
        double[] a = BreathMath.acceleration(0, -2, 0, true, 3);
        assertArrayEquals(new double[]{0, -1.2, 0}, a, 1e-9);
    }

    @Test
    void firesEveryThirdTick() {
        assertTrue(BreathMath.shouldFire(9, 3));
        assertFalse(BreathMath.shouldFire(10, 3));
    }

    @Test
    void explosionPowerIsStageTimesFactor() {
        assertEquals(12.5f, BreathMath.explosionPower(5, 2.5), 1e-6);
    }

    @Test
    void projectileSizeByAge() {
        assertEquals(0.4f, BreathMath.projectileSize(true, false));
        assertEquals(1.3f, BreathMath.projectileSize(false, true));
        assertEquals(0.8f, BreathMath.projectileSize(false, false));
    }

    @Test
    void zeroDirectionGivesZeroAcceleration() {
        assertArrayEquals(new double[]{0, 0, 0}, BreathMath.acceleration(0, 0, 0, true, 5), 1e-9);
    }

    /** 1.12.2 ice and lightning blasts: vanilla formula divided by 6 for the owner's side, by 3 for others. */
    @Test
    void blastDamageDividesBySixForOwnerSide() {
        // impact 0.5, factor 7, radius 4: (0.25 + 0.5) / 2 * 7 * 4 + 1 = 11.5 -> 11
        assertEquals(11f / 3, BreathMath.blastDamage(0.5, 7, 4, false), 1e-5);
        assertEquals(11f / 6, BreathMath.blastDamage(0.5, 7, 4, true), 1e-5);
    }

    @Test
    void explosionParticleFliesOutward() {
        // dist 2, size 4: 0.5 / (2 / 4 + 0.1) = 0.8333, times (0.5 * 0.5 + 0.3) = 0.55
        double[] v = BreathMath.explosionParticleVelocity(0, 2, 0, 4F, 0.5F, 0.5F);
        assertEquals(0, v[0], 1e-9);
        assertEquals(0.5 / 0.6 * 0.55, v[1], 1e-6);
        assertEquals(0, v[2], 1e-9);
    }

    @Test
    void explosionParticleAtCenterStaysStill() {
        assertArrayEquals(new double[]{0, 0, 0}, BreathMath.explosionParticleVelocity(0, 0, 0, 4F, 1F, 1F));
    }
}
