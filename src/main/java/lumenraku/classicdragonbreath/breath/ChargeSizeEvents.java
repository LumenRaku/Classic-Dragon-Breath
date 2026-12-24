package lumenraku.classicdragonbreath.breath;

import lumenraku.classicdragonbreath.ClassicDragonBreath;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Applies ChargeSize to the hitbox. */
@Mod.EventBusSubscriber(modid = ClassicDragonBreath.MODID)
public final class ChargeSizeEvents {
    private ChargeSizeEvents() {
    }

    @SuppressWarnings("removal") // Forge 1.20.1 still changes entity sizes through this event.
    @SubscribeEvent
    public static void onSize(EntityEvent.Size event) {
        if (event.getEntity() instanceof ChargeSize sized && sized.cdb$getSize() > 0) {
            float size = sized.cdb$getSize();
            event.setNewSize(EntityDimensions.scalable(size, size), true);
        }
    }
}
