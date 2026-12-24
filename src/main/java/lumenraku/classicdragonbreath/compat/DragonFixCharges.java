package lumenraku.classicdragonbreath.compat;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonCharge;
import com.github.alexthe666.iceandfire.entity.EntityDragonFireCharge;
import com.github.alexthe666.iceandfire.entity.EntityDragonIceCharge;
import com.github.alexthe666.iceandfire.entity.EntityDragonLightningCharge;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import lumenraku.classicdragonbreath.ClassicDragonBreath;
import lumenraku.classicdragonbreath.breath.BreathElement;
import lumenraku.classicdragonbreath.config.BreathConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

/**
 * "Ice and Fire:Dragon fix" (iaf_dragons) fires its own charge projectiles, which the charge mixin does not reach.
 * Replaces them with Ice and Fire charges as they enter the world. ChargeRedirects handles speed, size and impact.
 */
@Mod.EventBusSubscriber(modid = ClassicDragonBreath.MODID)
public final class DragonFixCharges {
    private DragonFixCharges() {
    }

    static @Nullable BreathElement elementOf(ResourceLocation entityType) {
        if (!entityType.getNamespace().equals("iaf_dragons")) {
            return null;
        }
        return switch (entityType.getPath()) {
            case "fire_dragon_charge" -> BreathElement.FIRE;
            case "ice_dragon_charge" -> BreathElement.ICE;
            case "lightning_dragon_charge" -> BreathElement.LIGHTNING;
            default -> null;
        };
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        Level level = event.getLevel();
        if (level.isClientSide || event.loadedFromDisk() || !(event.getEntity() instanceof Projectile original)) {
            return;
        }
        BreathElement element = elementOf(EntityType.getKey(original.getType()));
        if (element == null || !BreathConfig.CHARGE_ENABLED.get() || !(original.getOwner() instanceof EntityDragonBase dragon)) {
            return;
        }
        Vec3 aim = original.getDeltaMovement();
        EntityDragonCharge charge = switch (element) {
            case FIRE -> new EntityDragonFireCharge(IafEntityRegistry.FIRE_DRAGON_CHARGE.get(), level, dragon, aim.x, aim.y, aim.z);
            case ICE -> new EntityDragonIceCharge(IafEntityRegistry.ICE_DRAGON_CHARGE.get(), level, dragon, aim.x, aim.y, aim.z);
            case LIGHTNING -> new EntityDragonLightningCharge(IafEntityRegistry.LIGHTNING_DRAGON_CHARGE.get(), level, dragon, aim.x, aim.y, aim.z);
        };
        charge.setPos(original.position());
        event.setCanceled(true);
        level.addFreshEntity(charge);
    }
}
