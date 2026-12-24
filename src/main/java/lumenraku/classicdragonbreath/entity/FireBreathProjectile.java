package lumenraku.classicdragonbreath.entity;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.enums.EnumParticles;
import lumenraku.classicdragonbreath.breath.BreathElement;
import lumenraku.classicdragonbreath.config.BreathConfig;
import lumenraku.classicdragonbreath.particle.ModParticles;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

/** Fire breath projectile (1.12.2 EntityDragonFire). */
public class FireBreathProjectile extends DragonBreathProjectile {
    public FireBreathProjectile(EntityType<? extends DragonBreathProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    public BreathElement element() {
        return BreathElement.FIRE;
    }

    /**
     * 6 particles per tick. force(true) keeps the classic ones visible beyond the vanilla limit of 32 blocks.
     * The modern ones go straight to the particle engine and have no limit.
     */
    @Override
    protected void spawnTrail() {
        boolean modern = BreathConfig.RENDER_STYLE.get() == BreathConfig.BreathRenderStyle.MODERN;
        for (int i = 0; i < 6; ++i) {
            if (modern) {
                IceAndFire.PROXY.spawnParticle(EnumParticles.DragonFire, getX(), getY(), getZ(), 0, 0, 0, getBbWidth());
            } else {
                level().addParticle(ModParticles.CLASSIC_FLAME.get(), true, getX(), getY(), getZ(), 0, 0, 0);
            }
        }
    }

    @Override
    public @NotNull ParticleOptions getTrailParticle() {
        return BreathConfig.RENDER_STYLE.get() == BreathConfig.BreathRenderStyle.MODERN ? ParticleTypes.SMOKE : ParticleTypes.SMOKE;
    }
}
