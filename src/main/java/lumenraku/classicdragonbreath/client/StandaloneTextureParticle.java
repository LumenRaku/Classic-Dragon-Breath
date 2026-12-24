package lumenraku.classicdragonbreath.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/**
 * A particle drawn with its own texture, like Ice and Fire's particles, instead of the particle atlas.
 * Shape, size and light come from the vanilla SingleQuadParticle.
 */
public abstract class StandaloneTextureParticle extends SingleQuadParticle {
    private final ResourceLocation texture;
    private final boolean translucent;
    private TextureStrip strip = TextureStrip.SINGLE;
    private long frameTick;

    protected StandaloneTextureParticle(ClientLevel level, double x, double y, double z,
                                        double xd, double yd, double zd,
                                        ResourceLocation texture, boolean translucent) {
        super(level, x, y, z, xd, yd, zd);
        this.texture = texture;
        this.translucent = translucent;
    }

    @Override
    public void render(@NotNull VertexConsumer ignored, @NotNull Camera camera, float partialTicks) {
        if (translucent) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
        } else {
            RenderSystem.disableBlend();
        }
        RenderSystem.depthMask(true);
        RenderSystem.setShader(GameRenderer::getParticleShader);
        RenderSystem.setShaderTexture(0, texture);
        // A resource pack may replace the texture with an animation strip, so only draw the current frame.
        strip = TextureStrips.get(texture);
        frameTick = level.getGameTime();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        super.render(buffer, camera, partialTicks);
        Tesselator.getInstance().end();
    }

    @Override
    protected float getU0() {
        return 0.0F;
    }

    @Override
    protected float getU1() {
        return 1.0F;
    }

    @Override
    protected float getV0() {
        return strip.v0(frameTick);
    }

    @Override
    protected float getV1() {
        return strip.v1(frameTick);
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.CUSTOM;
    }
}
