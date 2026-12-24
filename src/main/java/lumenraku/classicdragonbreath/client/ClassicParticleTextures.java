package lumenraku.classicdragonbreath.client;

import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Textures of the classic particles, bound one by one as in 1.12 instead of through the particle atlas.
 * Shader packs such as Complementary only detect glowing flames on small textures.
 */
public final class ClassicParticleTextures {
    public static final ResourceLocation FLAME = new ResourceLocation("minecraft", "textures/particle/flame.png");
    public static final List<ResourceLocation> SNOWFLAKES = List.of(
            new ResourceLocation("iceandfire", "textures/particles/snowflake_0.png"),
            new ResourceLocation("iceandfire", "textures/particles/snowflake_1.png"));
    public static final ResourceLocation SPARK = new ResourceLocation("classicdragonbreath", "textures/particle/spark.png");

    private ClassicParticleTextures() {
    }
}
