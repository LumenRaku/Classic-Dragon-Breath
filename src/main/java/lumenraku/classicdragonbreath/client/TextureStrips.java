package lumenraku.classicdragonbreath.client;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Caches the animation frames of each particle texture until resources reload. */
public final class TextureStrips {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<ResourceLocation, TextureStrip> CACHE = new ConcurrentHashMap<>();

    private TextureStrips() {
    }

    public static TextureStrip get(ResourceLocation texture) {
        return CACHE.computeIfAbsent(texture, TextureStrips::load);
    }

    public static void clear() {
        CACHE.clear();
    }

    private static TextureStrip load(ResourceLocation texture) {
        Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(texture);
        if (resource.isEmpty()) {
            return TextureStrip.SINGLE;
        }
        try {
            Optional<AnimationMetadataSection> animation =
                    resource.get().metadata().getSection(AnimationMetadataSection.SERIALIZER);
            if (animation.isEmpty()) {
                return TextureStrip.SINGLE;
            }
            int[] size;
            try (InputStream in = resource.get().open()) {
                size = TextureStrip.pngSize(in);
            }
            return TextureStrip.of(size[0], size[1], animation.get().getDefaultFrameTime());
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not read animation of particle texture {}", texture, e);
            return TextureStrip.SINGLE;
        }
    }
}
