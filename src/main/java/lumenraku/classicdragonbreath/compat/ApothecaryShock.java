package lumenraku.classicdragonbreath.compat;

import lumenraku.classicdragonbreath.config.BreathConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

/** The Shocked effect of Apothecary. Looked up by its registered name, so nothing happens without that mod. */
public final class ApothecaryShock {
    private static final ResourceLocation SHOCKED = new ResourceLocation("apothecary", "shocked");

    private ApothecaryShock() {
    }

    public static void apply(LivingEntity living, Entity source) {
        if (!BreathConfig.LIGHTNING_SHOCK.get()) {
            return;
        }
        MobEffect shocked = ForgeRegistries.MOB_EFFECTS.getValue(SHOCKED);
        if (shocked != null) {
            living.addEffect(new MobEffectInstance(shocked, BreathConfig.LIGHTNING_SHOCK_TICKS.get()), source);
        }
    }
}
