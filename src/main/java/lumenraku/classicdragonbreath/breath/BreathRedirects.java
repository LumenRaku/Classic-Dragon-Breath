package lumenraku.classicdragonbreath.breath;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import lumenraku.classicdragonbreath.config.BreathConfig;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Handles the stimulateFire calls redirected by the breath mixins.
 * Calls the original beam breath when the option is off.
 */
public final class BreathRedirects {
    private BreathRedirects() {
    }

    /** Attack breath: shoots at the target position. */
    public static void attack(EntityDragonBase dragon, double x, double y, double z, int syncType) {
        if (!BreathConfig.ENABLED.get()) {
            dragon.stimulateFire(x, y, z, syncType);
            return;
        }
        BreathShooter.fireAt(dragon, new Vec3(x, y, z));
    }

    /** Sweeping breath while flying. Ice and Fire moves the aim point from below the dragon to the target; 1.12.2 aims straight at it. */
    public static void scorch(EntityDragonBase dragon, double x, double y, double z, int syncType) {
        LivingEntity target = dragon.getTarget();
        if (!BreathConfig.ENABLED.get() || target == null) {
            dragon.stimulateFire(x, y, z, syncType);
            return;
        }
        BreathShooter.fireAt(dragon, target.position());
    }

    /**
     * Ridden breath: follows the look direction of the controlling player, then of the first passenger
     * (such as a Dread Queen on a Black Frost Dragon), then the original aim point.
     */
    public static void rider(EntityDragonBase dragon, double x, double y, double z, int syncType) {
        if (!BreathConfig.ENABLED.get()) {
            dragon.stimulateFire(x, y, z, syncType);
            return;
        }
        Entity rider = dragon.getControllingPassenger();
        if (rider == null) {
            rider = dragon.getFirstPassenger();
        }
        if (rider != null) {
            BreathShooter.fireAlong(dragon, rider.getLookAngle());
        } else {
            BreathShooter.fireAt(dragon, new Vec3(x, y, z));
        }
    }

    /** The 1.20 breath sound that plays every 5 ticks. Muted for projectiles, since BreathShooter plays one per shot. */
    public static void loopSound(EntityDragonBase dragon, SoundEvent sound, float volume, float pitch) {
        if (!BreathConfig.ENABLED.get()) {
            dragon.playSound(sound, volume, pitch);
        }
    }
}
