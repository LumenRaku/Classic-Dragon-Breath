package lumenraku.classicdragonbreath.mixin;

import com.github.alexthe666.iceandfire.api.ChainLightningUtils;
import lumenraku.classicdragonbreath.config.BreathConfig;
import lumenraku.classicdragonbreath.sound.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Restores the 1.12.2 chain lightning sound of lightning dragon weapons, arrows and armor.
 * Ice and Fire 1.20 plays the vanilla lightning impact at volume 0.5 instead.
 */
@Mixin(value = ChainLightningUtils.class, remap = false)
public abstract class ChainLightningSoundMixin {

    @Redirect(method = "createChainLightning(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;FZ)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V", remap = true),
            remap = false, require = 0)
    private static void cdb$redirectStrikeSound(LivingEntity target, SoundEvent sound, float volume, float pitch) {
        if (BreathConfig.CLASSIC_WEAPON_LIGHTNING.get()) {
            target.playSound(ModSounds.LIGHTNING_STRIKE.get(), 1.0F, 1.0F);
        } else {
            target.playSound(sound, volume, pitch);
        }
    }
}
