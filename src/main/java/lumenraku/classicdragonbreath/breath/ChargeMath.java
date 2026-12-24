package lumenraku.classicdragonbreath.breath;

/**
 * Charge attack math, based on the 1.12.2 RLCraft (Ice and Fire 2.2.9) charges and FireChargeExplosion.
 * Uses no Minecraft classes so it can be unit tested.
 */
public final class ChargeMath {
    private ChargeMath() {
    }

    /**
     * Charge acceleration of 0.07, the 1.12.2 fire and ice value.
     * Original lightning charges use 0.1 x 4 x stage in flight and hit almost instantly, so lightning uses 0.07 here as well.
     */
    public static double chargeSpeed() {
        return 0.07D;
    }

    /** Size of the elemental blast of a charge: 2 + stage for fire and ice, stage x 2.5 for lightning. */
    public static float breathBlastSize(boolean lightning, int stage) {
        return lightning ? stage * 2.5F : 2 + stage;
    }

    /** Size of the block-breaking charge explosion: 2 + stage. */
    public static float chargeBlastSize(int stage) {
        return 2 + stage;
    }

    /**
     * Vanilla explosion damage with factor in place of 7. impact = (1 - distance / radius) x exposure, radius = size x 2.
     * One third for the owner's side.
     */
    public static float explosionDamage(double impact, double factor, double radius, boolean ally) {
        float damage = (float) (int) ((impact * impact + impact) / 2.0D * factor * radius + 1.0D);
        return ally ? damage / 3 : damage;
    }
}
