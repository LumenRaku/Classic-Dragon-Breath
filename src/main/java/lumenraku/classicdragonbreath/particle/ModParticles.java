package lumenraku.classicdragonbreath.particle;

import lumenraku.classicdragonbreath.ClassicDragonBreath;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 1.12.2-style breath particles. Their looks are defined in the client package. */
public final class ModParticles {
    private static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, ClassicDragonBreath.MODID);

    /** Fire breath: a vanilla flame that starts large and shrinks within 3 ticks. */
    public static final RegistryObject<SimpleParticleType> CLASSIC_FLAME = PARTICLES.register("classic_flame", () -> new SimpleParticleType(false));
    /** Ice breath: snowflakes that rise and spread for 10 ticks. */
    public static final RegistryObject<SimpleParticleType> CLASSIC_FROST = PARTICLES.register("classic_frost", () -> new SimpleParticleType(false));
    /** Ice blast: snowflakes that scatter, then fall back toward the blast. */
    public static final RegistryObject<SimpleParticleType> CLASSIC_SNOWFLAKE = PARTICLES.register("classic_snowflake", () -> new SimpleParticleType(false));
    /** Lightning blast: sparks that scatter, then jitter back toward the blast. */
    public static final RegistryObject<SimpleParticleType> CLASSIC_SPARK = PARTICLES.register("classic_spark", () -> new SimpleParticleType(false));
    /** Draws nothing. Removes the smoke trail from lightning breath, as in 1.12.2. */
    public static final RegistryObject<SimpleParticleType> NONE = PARTICLES.register("none", () -> new SimpleParticleType(false));

    private ModParticles() {
    }

    public static void register(IEventBus modBus) {
        PARTICLES.register(modBus);
    }
}
