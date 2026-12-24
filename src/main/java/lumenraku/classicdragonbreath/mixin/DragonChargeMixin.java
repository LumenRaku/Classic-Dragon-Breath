package lumenraku.classicdragonbreath.mixin;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonCharge;
import lumenraku.classicdragonbreath.breath.ChargeRedirects;
import lumenraku.classicdragonbreath.breath.ChargeSize;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Changes the speed and impact of dragon charges to the 1.12.2 behavior.
 * onHit overrides a Minecraft method, so its runtime name m_6532_ is listed too.
 */
@Mixin(value = EntityDragonCharge.class, remap = false)
public abstract class DragonChargeMixin implements ChargeSize {
    @Unique
    private float cdb$size;

    @Override
    public float cdb$getSize() {
        return this.cdb$size;
    }

    @Override
    public void cdb$setSize(float size) {
        this.cdb$size = size;
    }

    @Inject(method = {"onHit", "m_6532_"}, at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void cdb$redirectChargeImpact(HitResult hit, CallbackInfo ci) {
        if (ChargeRedirects.impact((EntityDragonCharge) (Object) this, hit)) {
            ci.cancel();
        }
    }

    @Inject(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;Lcom/github/alexthe666/iceandfire/entity/EntityDragonBase;DDD)V",
            at = @At("TAIL"), remap = false, require = 0)
    private void cdb$redirectChargeSpeed(EntityType<?> type, Level level, EntityDragonBase shooter, double ax, double ay, double az, CallbackInfo ci) {
        ChargeRedirects.speed((EntityDragonCharge) (Object) this, shooter, ax, ay, az);
    }
}
