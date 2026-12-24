package lumenraku.classicdragonbreath.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/**
 * 1.12.2 ParticleDragonFrost: a random small or large Ice and Fire snowflake that drifts away
 * from its starting point and rises for 10 ticks. The radius stays at 0.45, as in the original.
 */
public class ClassicFrostParticle extends StandaloneTextureParticle {
    private final double initialX;
    private final double initialZ;

    protected ClassicFrostParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd,
                                   ResourceLocation texture) {
        super(level, x, y, z, xd, yd, zd, texture, true);
        this.xd = this.xd * 0.01D + xd;
        this.yd = this.yd * 0.01D + yd;
        this.zd = this.zd * 0.01D + zd;
        this.initialX = x;
        this.initialZ = z;
        this.lifetime = 11;
        this.friction = 0.96F;
        this.gravity = 0.0F;
        this.quadSize = 0.45F;
        this.roll = (float) (Math.PI / 2);
        this.oRoll = this.roll;
    }

    @Override
    public void tick() {
        super.tick();
        // 1.12.2 onUpdate: drifts away from the starting point and rises.
        this.xd += (this.x - this.initialX) * 0.01F * random.nextFloat();
        this.zd += (this.z - this.initialZ) * 0.01F * random.nextFloat();
        this.yd += 0.015F * random.nextFloat();
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level,
                                       double x, double y, double z, double xd, double yd, double zd) {
            ResourceLocation texture = ClassicParticleTextures.SNOWFLAKES.get(
                    level.random.nextInt(ClassicParticleTextures.SNOWFLAKES.size()));
            return new ClassicFrostParticle(level, x, y, z, xd, yd, zd, texture);
        }
    }
}
