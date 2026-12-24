package lumenraku.classicdragonbreath.breath;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonCharge;
import com.github.alexthe666.iceandfire.entity.EntityDragonFireCharge;
import com.github.alexthe666.iceandfire.entity.EntityDragonIceCharge;
import com.github.alexthe666.iceandfire.entity.EntityDragonLightningCharge;
import com.github.alexthe666.iceandfire.entity.EntityDragonPart;
import com.github.alexthe666.iceandfire.entity.util.DragonUtils;
import com.github.alexthe666.iceandfire.entity.util.IDragonProjectile;
import lumenraku.classicdragonbreath.compat.IafCompat;
import lumenraku.classicdragonbreath.config.BreathConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Mixin handlers that make fire, ice and lightning charges work as in 1.12.2. Other charges are left alone. */
public final class ChargeRedirects {
    private ChargeRedirects() {
    }

    static @Nullable BreathElement elementOf(EntityDragonCharge charge) {
        if (charge instanceof EntityDragonFireCharge) {
            return BreathElement.FIRE;
        } else if (charge instanceof EntityDragonIceCharge) {
            return BreathElement.ICE;
        } else if (charge instanceof EntityDragonLightningCharge) {
            return BreathElement.LIGHTNING;
        }
        return null;
    }

    /** Sets the charge acceleration to 0.07 and its size to match the dragon's age. */
    public static void speed(EntityDragonCharge charge, EntityDragonBase shooter, double ax, double ay, double az) {
        BreathElement element = elementOf(charge);
        if (element == null || !BreathConfig.CHARGE_ENABLED.get()) {
            return;
        }
        double length = Math.sqrt(ax * ax + ay * ay + az * az);
        if (length == 0) {
            return;
        }
        double scale = ChargeMath.chargeSpeed() / length;
        IafCompat.get().setChargePower(charge, ax * scale, ay * scale, az * scale);
        // Applied by ChargeSizeEvents.
        if (charge instanceof ChargeSize sized) {
            sized.cdb$setSize(BreathMath.projectileSize(shooter.isBaby(), shooter.getDragonStage() >= 4));
            charge.refreshDimensions();
        }
    }

    /** Animation tick at which a charge is fired. Ice and Fire 1.20 uses 20 for fire and lightning, 1.12.2 uses 15. */
    public static int fireTick(int original) {
        return BreathConfig.CHARGE_ENABLED.get() ? 15 : original;
    }

    /**
     * 1.12.2 EntityDragon*Charge.onImpact. Returns true to skip the original onHit.
     * Every charge makes an elemental blast and a block-breaking explosion. A direct hit with a fire charge also deals
     * contact damage, burns for 5 seconds and adds a small elemental blast and a vanilla explosion of power 4.
     */
    public static boolean impact(EntityDragonCharge charge, HitResult hit) {
        BreathElement element = elementOf(charge);
        if (element == null || !BreathConfig.CHARGE_ENABLED.get() || !(charge.getOwner() instanceof EntityDragonBase dragon)) {
            return false;
        }
        if (!(charge.level() instanceof ServerLevel level)) {
            return true;
        }
        Entity target = hit instanceof EntityHitResult entityHit ? entityHit.getEntity() : null;
        if (target instanceof IDragonProjectile) {
            return true;
        }
        if (target != null && (target == dragon || dragon.isAlliedTo(target)
                || target instanceof EntityDragonPart part && dragon.getUUID().equals(part.getParentId()))) {
            charge.discard();
            return true;
        }

        Vec3 center = charge.position();
        int stage = dragon.getDragonStage();
        ClassicDragonExplosion.explode(level, dragon, element, center, ChargeMath.breathBlastSize(element == BreathElement.LIGHTNING, stage));
        ClassicChargeExplosion.explode(level, dragon, element, center, ChargeMath.chargeBlastSize(stage));

        if (target != null && element == BreathElement.FIRE) {
            float damage = IafCompat.get().chargeHitDamage(charge, stage);
            Player rider = dragon.getRidingPlayer();
            target.hurt(charge.causeDamage(rider != null ? rider : dragon), damage);
            if (target instanceof LivingEntity living && living.getHealth() <= 0) {
                dragon.randomizeAttacks();
            }
            target.setSecondsOnFire(5);
            if (target instanceof Player player) {
                IafCompat.get().fillBottle(player, dragon);
            }
            ClassicDragonExplosion.explode(level, dragon, BreathElement.FIRE, center, 2.0F);
            level.explode(charge, center.x, center.y, center.z, 4.0F,
                    DragonUtils.canGrief(dragon) ? Level.ExplosionInteraction.MOB : Level.ExplosionInteraction.NONE);
        }
        charge.discard();
        return true;
    }
}
