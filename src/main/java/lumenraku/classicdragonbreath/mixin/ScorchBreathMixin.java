package lumenraku.classicdragonbreath.mixin;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import lumenraku.classicdragonbreath.breath.BreathRedirects;
import net.minecraft.sounds.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Turns the sweeping breath in flight (tryScorchTarget), shared by all dragons, into projectiles.
 * Used by air attacks in the official mod. RLCraft Modern has the method but never calls it.
 */
// Higher than Ice and Fire:Dragon fix, which redirects the same call.
@Mixin(value = EntityDragonBase.class, remap = false, priority = 1500)
public abstract class ScorchBreathMixin {

    @Redirect(method = "tryScorchTarget",
            at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/iceandfire/entity/EntityDragonBase;stimulateFire(DDDI)V", remap = false),
            remap = false, require = 0)
    private void cdb$redirectScorchBreath(EntityDragonBase self, double x, double y, double z, int syncType) {
        BreathRedirects.scorch(self, x, y, z, syncType);
    }

    /** The original plays the fire dragon sound for every dragon. */
    @Redirect(method = "tryScorchTarget",
            at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/iceandfire/entity/EntityDragonBase;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V", remap = true),
            remap = false, require = 0)
    private void cdb$redirectBreathSound(EntityDragonBase self, SoundEvent sound, float volume, float pitch) {
        BreathRedirects.loopSound(self, sound, volume, pitch);
    }
}
