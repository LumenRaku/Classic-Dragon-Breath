package lumenraku.classicdragonbreath.breath;

/**
 * Breath math, based on the 1.12.2 RLCraft (Ice and Fire 2.2.9) values.
 * Uses no Minecraft classes so it can be unit tested.
 */
public final class BreathMath {
    private BreathMath() {
    }

    /** Normalized direction x 0.1 x (4 x stage when flying, otherwise 1). A zero direction gives a zero vector. */
    public static double[] acceleration(double dx, double dy, double dz, boolean flying, int stage) {
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length == 0) {
            return new double[]{0, 0, 0};
        }
        double scale = 0.1D * (flying ? 4 * stage : 1) / length;
        return new double[]{dx * scale, dy * scale, dz * scale};
    }

    /** True once every intervalTicks ticks. */
    public static boolean shouldFire(int tickCount, int intervalTicks) {
        return tickCount % intervalTicks == 0;
    }

    /** Blast power = stage x perStage. */
    public static float explosionPower(int stage, double perStage) {
        return (float) (stage * perStage);
    }

    /** Projectile size: 0.4 for babies, 1.3 for adults, 0.8 otherwise. */
    public static float projectileSize(boolean baby, boolean adult) {
        return baby ? 0.4F : adult ? 1.3F : 0.8F;
    }

    /**
     * 1.12.2 ice and lightning blast damage: the vanilla formula (impact^2 + impact) / 2 x factor x radius + 1, truncated,
     * then divided by 6 for the owner and pets of the same owner, or by 3 for anyone else.
     */
    public static float blastDamage(double impact, double factor, double radius, boolean ownerSide) {
        float damage = (float) (int) ((impact * impact + impact) / 2.0D * factor * radius + 1.0D);
        return damage / (ownerSide ? 6 : 3);
    }

    /**
     * Speed of 1.12 explosion particles. (dx, dy, dz) goes from the blast center to the particle, r1 and r2 are random in 0..1.
     * Closer particles are faster: 0.5 / (distance / power + 0.1) x (r1 x r2 + 0.3).
     */
    public static double[] explosionParticleVelocity(double dx, double dy, double dz, float size, float r1, float r2) {
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist < 1.0E-6D) {
            return new double[]{0, 0, 0};
        }
        double speed = 0.5D / (dist / size + 0.1D) * (r1 * r2 + 0.3F);
        return new double[]{dx / dist * speed, dy / dist * speed, dz / dist * speed};
    }
}
