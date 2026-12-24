package lumenraku.classicdragonbreath.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/**
 * 1.12.2 Ice and Fire explosion particles (ice: ParticleSnowflake, lightning: ParticleSpark).
 * They appear within 1.25 blocks of the blast, then shrink while being pulled back for 25 ticks.
 * Snowflakes fall slowly, sparks jitter and spin.
 */
public class ClassicBurstParticle extends StandaloneTextureParticle {
    private static final int MAX_AGE = 25;
    /** 1.12 lightmap 240: block light 15, sky light 0. */
    private static final int BLOCK_LIGHT_FULL = 0xF0;

    private final double initialX;
    private final double initialZ;
    private final boolean spark;

    protected ClassicBurstParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, boolean spark,
                                   ResourceLocation texture) {
        super(level, x, y, z, xd, yd, zd, texture, true);
        this.spark = spark;
        // 1.12 ParticleFlame constructor: drops most of the default speed and adds the given one.
        this.xd = this.xd * 0.01D + xd;
        this.yd = this.yd * 0.01D + yd;
        this.zd = this.zd * 0.01D + zd;
        this.initialX = x;
        this.initialZ = z;
        this.setPos(x + (random.nextFloat() - random.nextFloat()) * 1.25F,
                y + 0.5D + (random.nextFloat() - random.nextFloat()) * 1.25F,
                z + (random.nextFloat() - random.nextFloat()) * 1.25F);
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.lifetime = MAX_AGE;
        this.friction = 0.96F;
        this.gravity = 0.0F;
        this.roll = (float) (Math.PI / 2);
        this.oRoll = this.roll;
    }

    @Override
    public void tick() {
        this.oRoll = this.roll;
        super.tick();
        this.xd += (this.initialX - this.x) * 0.1F * random.nextFloat();
        this.zd += (this.initialZ - this.z) * 0.1F * random.nextFloat();
        if (spark) {
            this.yd += 0.05F * (random.nextFloat() - random.nextFloat());
        } else {
            this.yd -= 0.015F * random.nextFloat();
        }
        this.zd += 0.05F * (random.nextFloat() - random.nextFloat());
        this.xd += 0.05F * (random.nextFloat() - random.nextFloat());
        if (spark) {
            this.roll += 0.25F * (random.nextFloat() - random.nextFloat());
        }
    }

    /** 1.12: 0.125 x (25 - age) x 0.09. Starts at a radius of about 0.28 and ends at 0. */
    @Override
    public float getQuadSize(float partialTicks) {
        return Math.max(0.0F, 0.125F * (MAX_AGE - (this.age + partialTicks)) * 0.09F);
    }

    @Override
    protected int getLightColor(float partialTicks) {
        return BLOCK_LIGHT_FULL;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final boolean spark;

        private Provider(boolean spark) {
            this.spark = spark;
        }

        public static Provider snowflake() {
            return new Provider(false);
        }

        public static Provider spark() {
            return new Provider(true);
        }

        @Override
        public Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level,
                                       double x, double y, double z, double xd, double yd, double zd) {
            ResourceLocation texture = spark ? ClassicParticleTextures.SPARK
                    : ClassicParticleTextures.SNOWFLAKES.get(level.random.nextInt(ClassicParticleTextures.SNOWFLAKES.size()));
            return new ClassicBurstParticle(level, x, y, z, xd, yd, zd, spark, texture);
        }
    }
}
