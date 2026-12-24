package lumenraku.classicdragonbreath.breath;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import lumenraku.classicdragonbreath.config.BreathConfig;
import lumenraku.classicdragonbreath.entity.DragonBreathProjectile;
import lumenraku.classicdragonbreath.entity.ModEntities;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Shoots breath projectiles from the dragon's head (the continuous breath part of 1.12.2 shootFireAtMob / riderShootFire).
 * Safe to call every tick: fires once per FIRE_INTERVAL_TICKS, server side only.
 */
public final class BreathShooter {
    private static final double INACCURACY = 0.007499999832361937D;

    private BreathShooter() {
    }

    /** Shoots from the head toward target. Returns null if nothing was fired. */
    public static @Nullable DragonBreathProjectile fireAt(EntityDragonBase dragon, Vec3 target) {
        return fire(dragon, target.subtract(dragon.getHeadPosition()));
    }

    /** Shoots from the head along direction. Returns null if nothing was fired. */
    public static @Nullable DragonBreathProjectile fireAlong(EntityDragonBase dragon, Vec3 direction) {
        return fire(dragon, direction);
    }

    private static @Nullable DragonBreathProjectile fire(EntityDragonBase dragon, Vec3 direction) {
        if (dragon.level().isClientSide) {
            return null;
        }
        BreathElement element = BreathElement.of(dragon);
        if (element == null || !BreathMath.shouldFire(dragon.tickCount, BreathConfig.FIRE_INTERVAL_TICKS.get())) {
            return null;
        }
        EntityType<? extends DragonBreathProjectile> type = switch (element) {
            case FIRE -> ModEntities.FIRE_BREATH.get();
            case ICE -> ModEntities.ICE_BREATH.get();
            case LIGHTNING -> ModEntities.LIGHTNING_BREATH.get();
        };
        DragonBreathProjectile projectile = type.create(dragon.level());
        if (projectile == null) {
            return null;
        }
        RandomSource random = dragon.getRandom();
        double dx = direction.x + random.nextGaussian() * INACCURACY;
        double dy = direction.y + random.nextGaussian() * INACCURACY;
        double dz = direction.z + random.nextGaussian() * INACCURACY;
        projectile.setup(dragon, dragon.getHeadPosition(),
                BreathMath.acceleration(dx, dy, dz, dragon.isFlying(), dragon.getDragonStage()));
        projectile.setSize(BreathMath.projectileSize(dragon.isBaby(), dragon.getDragonStage() >= 4));
        dragon.level().addFreshEntity(projectile);
        // 1.12.2 plays the breath sound at the head for every shot.
        if (!dragon.isSilent()) {
            Vec3 head = dragon.getHeadPosition();
            dragon.level().playSound(null, head.x, head.y, head.z, element.breathSound(), SoundSource.NEUTRAL, 4.0F, 1.0F);
        }
        return projectile;
    }
}
