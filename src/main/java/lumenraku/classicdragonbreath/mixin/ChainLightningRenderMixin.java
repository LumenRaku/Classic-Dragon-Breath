package lumenraku.classicdragonbreath.mixin;

import com.github.alexthe666.iceandfire.client.render.ChainLightningRender;
import lumenraku.classicdragonbreath.client.ClassicLightningEffects;
import lumenraku.classicdragonbreath.config.BreathConfig;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Draws chain lightning from lightning dragon weapons, arrows and armor in the 1.12.2 style. Client side only.
 * 1.12.2 used the same ParticleLightning for this and for breath.
 */
@Mixin(value = ChainLightningRender.class, remap = false)
public abstract class ChainLightningRenderMixin {

    @Inject(method = "spawnChainLightning", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void cdb$redirectChainLightning(List<Vec3> positions, CallbackInfo ci) {
        if (!BreathConfig.CLASSIC_WEAPON_LIGHTNING.get()) {
            return;
        }
        for (int i = 0; i + 1 < positions.size(); i++) {
            ClassicLightningEffects.spawn(positions.get(i), positions.get(i + 1));
        }
        ci.cancel();
    }
}
