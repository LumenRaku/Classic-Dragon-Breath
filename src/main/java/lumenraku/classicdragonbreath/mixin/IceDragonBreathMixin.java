package lumenraku.classicdragonbreath.mixin;

import com.github.alexthe666.iceandfire.entity.EntityIceDragon;
import lumenraku.classicdragonbreath.breath.BreathRedirects;
import lumenraku.classicdragonbreath.breath.ChargeRedirects;
import net.minecraft.sounds.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Turns the beam breath of ice dragons, including Black Frost, into 1.12.2 projectiles with the 1.12.2 sound. */
// Applied after Ice and Fire:Dragon fix, which overwrites the breath methods.
@Mixin(value = EntityIceDragon.class, remap = false, priority = 1500)
public abstract class IceDragonBreathMixin {

    @Redirect(method = "shootIceAtMob",
            at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/iceandfire/entity/EntityIceDragon;stimulateFire(DDDI)V", remap = false),
            remap = false, require = 0)
    private void cdb$redirectAttackBreath(EntityIceDragon self, double x, double y, double z, int syncType) {
        BreathRedirects.attack(self, x, y, z, syncType);
    }

    @Redirect(method = "riderShootFire",
            at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/iceandfire/entity/EntityIceDragon;stimulateFire(DDDI)V", remap = false),
            remap = false, require = 0)
    private void cdb$redirectRiderBreath(EntityIceDragon self, double x, double y, double z, int syncType) {
        BreathRedirects.rider(self, x, y, z, syncType);
    }

    /** The second playSound in each method is the breath sound. The first is the charge sound and stays. */
    @Redirect(method = {"shootIceAtMob", "riderShootFire"},
            at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/iceandfire/entity/EntityIceDragon;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V", ordinal = 1, remap = true),
            remap = false, require = 0)
    private void cdb$redirectBreathSound(EntityIceDragon self, SoundEvent sound, float volume, float pitch) {
        BreathRedirects.loopSound(self, sound, volume, pitch);
    }

    /** Ice and Fire already uses 15 here. This only matters when Dragon fix changes it to 20. */
    @ModifyConstant(method = {"shootIceAtMob", "riderShootFire"}, constant = @Constant(intValue = 20), remap = false, require = 0)
    private int cdb$redirectChargeTick(int tick) {
        return ChargeRedirects.fireTick(tick);
    }
}
