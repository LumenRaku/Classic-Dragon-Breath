package lumenraku.classicdragonbreath.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Draws classic particles with the same texture in one go. Collects them while the particle engine renders the CUSTOM type.
 * A new ParticleRenderType is not used because Oculus draws unknown types twice, in the opaque and the translucent pass.
 */
public final class ParticleBatches {
    private record Key(ResourceLocation texture, boolean translucent) {
    }

    private static final Map<Key, BufferBuilder> BATCHES = new LinkedHashMap<>();
    private static boolean open;

    private ParticleBatches() {
    }

    /** Called when the particle engine starts the CUSTOM type. */
    public static void open() {
        open = true;
    }

    /** The buffer for this texture while collecting, or null if the particle must draw itself. */
    static @Nullable BufferBuilder buffer(ResourceLocation texture, boolean translucent) {
        if (!open || !RenderSystem.isOnRenderThread()) {
            return null;
        }
        BufferBuilder buffer = BATCHES.computeIfAbsent(new Key(texture, translucent), key -> new BufferBuilder(8192));
        if (!buffer.building()) {
            begin(buffer);
        }
        return buffer;
    }

    /** Called when the particle engine ends the CUSTOM type. Draws each batch once. */
    public static void flush() {
        open = false;
        for (Map.Entry<Key, BufferBuilder> entry : BATCHES.entrySet()) {
            if (entry.getValue().building()) {
                draw(entry.getValue(), entry.getKey().texture(), entry.getKey().translucent());
            }
        }
    }

    static void begin(BufferBuilder buffer) {
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
    }

    static void draw(BufferBuilder buffer, ResourceLocation texture, boolean translucent) {
        if (translucent) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
        } else {
            RenderSystem.disableBlend();
        }
        RenderSystem.depthMask(true);
        RenderSystem.setShader(GameRenderer::getParticleShader);
        RenderSystem.setShaderTexture(0, texture);
        BufferUploader.drawWithShader(buffer.end());
    }
}
