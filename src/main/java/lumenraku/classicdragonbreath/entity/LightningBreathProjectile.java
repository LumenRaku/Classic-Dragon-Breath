package lumenraku.classicdragonbreath.entity;

import lumenraku.classicdragonbreath.breath.BreathElement;
import lumenraku.classicdragonbreath.client.ClassicLightningEffects;
import lumenraku.classicdragonbreath.particle.ModParticles;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Lightning breath projectile (1.12.2 EntityDragonLightning). */
public class LightningBreathProjectile extends DragonBreathProjectile {
    /** Client position in the previous tick, where the next bolt starts. */
    private @Nullable Vec3 lastTrailPos;

    public LightningBreathProjectile(EntityType<? extends DragonBreathProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    public BreathElement element() {
        return BreathElement.LIGHTNING;
    }

    /** 1.12.2: no particles, just a bolt from the previous position to the current one every tick. */
    @Override
    protected void spawnTrail() {
        Vec3 now = this.position();
        emitLightning(lastTrailPos, now);
        lastTrailPos = now;
    }

    /** 1.12.2: one more bolt from the last position to the point of impact. */
    @Override
    protected void onHit(@NotNull HitResult result) {
        if (this.level().isClientSide) {
            emitLightning(lastTrailPos, result.getLocation());
        }
        super.onHit(result);
    }

    private static void emitLightning(@Nullable Vec3 from, Vec3 to) {
        if (from == null || from.distanceToSqr(to) < 1.0E-4D) {
            return;
        }
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClassicLightningEffects.spawn(from, to));
    }

    @Override
    protected @NotNull ParticleOptions getTrailParticle() {
        return ModParticles.NONE.get();
    }
}
