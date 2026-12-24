package lumenraku.classicdragonbreath.client;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClassicParticleTexturesTest {

    private static String path(ResourceLocation id) {
        return "assets/" + id.getNamespace() + "/" + id.getPath();
    }

    @Test
    void everyTextureIsAStandalonePngThatExists() {
        List<ResourceLocation> all = new ArrayList<>();
        all.add(ClassicParticleTextures.FLAME);
        all.addAll(ClassicParticleTextures.SNOWFLAKES);
        all.add(ClassicParticleTextures.SPARK);

        for (ResourceLocation id : all) {
            assertTrue(id.getPath().startsWith("textures/"), id + " must be a texture file path");
            assertTrue(id.getPath().endsWith(".png"), id + " must point at a png");
            assertNotNull(getClass().getClassLoader().getResource(path(id)), "missing texture file " + path(id));
        }
    }

    /** The official Ice and Fire has no lightning textures, so this mod must ship its own. */
    @Test
    void lightningTexturesAreBundledWithThisMod() {
        for (ResourceLocation id : List.of(ClassicLightningEffects.OUTER_TEXTURE, ClassicLightningEffects.INNER_TEXTURE)) {
            assertEquals("classicdragonbreath", id.getNamespace());
            assertNotNull(getClass().getClassLoader().getResource(path(id)), "missing texture file " + path(id));
        }
    }

    @Test
    void snowflakesHaveBothOriginalVariants() {
        assertEquals(2, ClassicParticleTextures.SNOWFLAKES.size());
    }
}
