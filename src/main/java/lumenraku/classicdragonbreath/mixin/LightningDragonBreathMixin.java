package lumenraku.classicdragonbreath.mixin;

import com.github.alexthe666.iceandfire.entity.EntityLightningDragon;
import lumenraku.classicdragonbreath.breath.BreathRedirects;
import lumenraku.classicdragonbreath.breath.ChargeRedirects;
import net.minecraft.sounds.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Turns the beam breath of lightning dragons into 1.12.2 projectiles, with the 1.12.2 sound and charge timing. */
// Applied after Ice and Fire:Dragon fix, which overwrites the breath methods.
@Mixin(value = EntityLightningDragon.class, remap = false, priority = 1500)
public abstract class LightningDragonBreathMixin {

    @Redirect(method = "shootFireAtMob",
            at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/iceandfire/entity/EntityLightningDragon;stimulateFire(DDDI)V", remap = false),
            remap = false, require = 0)
    private void cdb$redirectAttackBreath(EntityLightningDragon self, double x, double y, double z, int syncType) {
        BreathRedirects.attack(self, x, y, z, syncType);
    }

    @Redirect(method = "riderShootFire",
            at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/iceandfire/entity/EntityLightningDragon;stimulateFire(DDDI)V", remap = false),
            remap = false, require = 0)
    private void cdb$redirectRiderBreath(EntityLightningDragon self, double x, double y, double z, int syncType) {
        BreathRedirects.rider(self, x, y, z, syncType);
    }

    /** The second playSound in each method is the breath sound. The first is the charge sound and stays. */
    @Redirect(method = {"shootFireAtMob", "riderShootFire"},
            at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/iceandfire/entity/EntityLightningDragon;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V", ordinal = 1, remap = true),
            remap = false, require = 0)
    private void cdb$redirectBreathSound(EntityLightningDragon self, SoundEvent sound, float volume, float pitch) {
        BreathRedirects.loopSound(self, sound, volume, pitch);
    }

    /** The 20 in getAnimationTick() == 20. */
    @ModifyConstant(method = {"shootFireAtMob", "riderShootFire"}, constant = @Constant(intValue = 20), remap = false, require = 0)
    private int cdb$redirectChargeTick(int tick) {
        return ChargeRedirects.fireTick(tick);
    }
}
