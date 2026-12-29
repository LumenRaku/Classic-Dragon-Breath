package lumenraku.classicdragonbreath.mixin;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import lumenraku.classicdragonbreath.client.ParticleBatches;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.texture.TextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Start and end of ParticleRenderType.CUSTOM. If this does not apply, classic particles are drawn one by one. */
@Mixin(targets = "net.minecraft.client.particle.ParticleRenderType$5")
public abstract class ParticleBatchMixin {

    @Inject(method = "begin", at = @At("HEAD"), require = 0)
    private void cdb$openBatches(BufferBuilder builder, TextureManager textures, CallbackInfo ci) {
        if ((Object) this == ParticleRenderType.CUSTOM) {
            ParticleBatches.open();
        }
    }

    @Inject(method = "end", at = @At("HEAD"), require = 0)
    private void cdb$flushBatches(Tesselator tesselator, CallbackInfo ci) {
        if ((Object) this == ParticleRenderType.CUSTOM) {
            ParticleBatches.flush();
        }
    }
}
