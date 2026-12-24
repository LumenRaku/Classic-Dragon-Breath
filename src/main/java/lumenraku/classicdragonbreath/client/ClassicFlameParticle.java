package lumenraku.classicdragonbreath.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.NotNull;

/**
 * 1.12.2 ParticleDragonFlame: the vanilla flame texture, living 3 ticks and shrinking by 0.1 x 2.6 x (3 - age).
 * Always fully lit.
 */
public class ClassicFlameParticle extends StandaloneTextureParticle {
    private static final int MAX_AGE = 3;
    private static final int FULL_BRIGHT = 0xF000F0;

    protected ClassicFlameParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
        super(level, x, y, z, xd, yd, zd, ClassicParticleTextures.FLAME, false);
        // 1.12.2 ParticleFlame constructor: drops most of the default speed and shifts the position slightly.
        this.xd = this.xd * 0.01D + xd;
        this.yd = this.yd * 0.01D + yd;
        this.zd = this.zd * 0.01D + zd;
        this.setPos(x + (random.nextFloat() - random.nextFloat()) * 0.05F,
                y + (random.nextFloat() - random.nextFloat()) * 0.05F,
                z + (random.nextFloat() - random.nextFloat()) * 0.05F);
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.lifetime = MAX_AGE;
        this.friction = 0.96F;
        this.gravity = 0.0F;
    }

    @Override
    public float getQuadSize(float partialTicks) {
        return Math.max(0.0F, 0.26F * (MAX_AGE - (this.age + partialTicks)));
    }

    @Override
    protected int getLightColor(float partialTicks) {
        return FULL_BRIGHT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level,
                                       double x, double y, double z, double xd, double yd, double zd) {
            return new ClassicFlameParticle(level, x, y, z, xd, yd, zd);
        }
    }
}
