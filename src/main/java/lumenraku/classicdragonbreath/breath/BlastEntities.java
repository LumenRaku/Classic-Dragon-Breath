package lumenraku.classicdragonbreath.breath;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonPart;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.ProtectionEnchantment;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.List;
import java.util.function.Predicate;

/**
 * Entity part of the 1.12.2 explosions: finds entities within size x 2, computes the impact, lets hit deal the damage and pushes them away.
 * Shared by charge explosions and ice and lightning breath blasts. Skips the shooting dragon, its parts and blast-immune entities.
 */
public final class BlastEntities {
    private BlastEntities() {
    }

    /** impact = (1 - distance / radius) x exposure. */
    @FunctionalInterface
    public interface Hit {
        void apply(Entity entity, double impact);
    }

    public static void affect(ServerLevel level, EntityDragonBase dragon, Explosion explosion, Vec3 center, float size,
                              Predicate<Entity> skip, Hit hit) {
        float radius = size * 2.0F;
        AABB box = new AABB(Mth.floor(center.x - radius - 1.0D), Mth.floor(center.y - radius - 1.0D), Mth.floor(center.z - radius - 1.0D),
                Mth.floor(center.x + radius + 1.0D), Mth.floor(center.y + radius + 1.0D), Mth.floor(center.z + radius + 1.0D));
        List<Entity> list = level.getEntities(dragon, box);
        ForgeEventFactory.onExplosionDetonate(level, explosion, list, radius);
        for (Entity entity : list) {
            if (entity.ignoreExplosion() || entity instanceof EntityDragonPart part && dragon.getUUID().equals(part.getParentId())
                    || skip.test(entity)) {
                continue;
            }
            double distance = Math.sqrt(entity.distanceToSqr(center)) / radius;
            if (distance > 1.0D) {
                continue;
            }
            double dx = entity.getX() - center.x;
            double dy = entity.getEyeY() - center.y;
            double dz = entity.getZ() - center.z;
            double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (length == 0.0D) {
                continue;
            }
            dx /= length;
            dy /= length;
            dz /= length;
            double impact = (1.0D - distance) * Explosion.getSeenPercent(center, entity);
            hit.apply(entity, impact);
            // 1.12 gives entities that are not living a full knockback of 1.
            double knockback = entity instanceof LivingEntity living
                    ? ProtectionEnchantment.getExplosionKnockbackAfterDampener(living, impact) : 1.0D;
            if (entity instanceof Player player && (player.isSpectator() || player.isCreative() && player.getAbilities().flying)) {
                continue;
            }
            entity.setDeltaMovement(entity.getDeltaMovement().add(dx * knockback, dy * knockback, dz * knockback));
            if (entity instanceof Player) {
                entity.hurtMarked = true;
            }
        }
    }
}
