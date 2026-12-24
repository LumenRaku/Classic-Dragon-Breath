package lumenraku.classicdragonbreath.client;

import lumenraku.classicdragonbreath.ClassicDragonBreath;
import lumenraku.classicdragonbreath.entity.ModEntities;
import lumenraku.classicdragonbreath.particle.ModParticles;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Fire and ice projectiles have no model, only particles. Lightning is drawn by ClassicLightningEffects. */
@Mod.EventBusSubscriber(modid = ClassicDragonBreath.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.FIRE_BREATH.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.ICE_BREATH.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.LIGHTNING_BREATH.get(), NoopRenderer::new);
    }

    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> TextureStrips.clear());
    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpecial(ModParticles.CLASSIC_FLAME.get(), new ClassicFlameParticle.Provider());
        event.registerSpecial(ModParticles.CLASSIC_FROST.get(), new ClassicFrostParticle.Provider());
        event.registerSpecial(ModParticles.CLASSIC_SNOWFLAKE.get(), ClassicBurstParticle.Provider.snowflake());
        event.registerSpecial(ModParticles.CLASSIC_SPARK.get(), ClassicBurstParticle.Provider.spark());
        event.registerSpecial(ModParticles.NONE.get(), (type, level, x, y, z, xd, yd, zd) -> null);
    }
}
