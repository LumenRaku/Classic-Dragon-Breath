package lumenraku.classicdragonbreath.client;

import lumenraku.classicdragonbreath.breath.BreathElement;
import lumenraku.classicdragonbreath.network.ExplosionParticlesPacket;
import lumenraku.classicdragonbreath.particle.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

import java.util.List;

/** Client-side packet handling. */
public final class ClientPacketHandlers {
    private ClientPacketHandlers() {
    }

    /**
     * 1.12 MessageParticleFX: one particle of each type at every position.
     * Breath blasts use flame + smoke, snowflake + cloud or spark + smoke.
     * Charge explosions use dragon flame + explosion, dragon frost + cloud or spark + explosion.
     */
    public static void explosionParticles(ExplosionParticlesPacket packet) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        float[] d = packet.data();
        int stride = ExplosionParticlesPacket.STRIDE;
        for (ParticleOptions type : types(packet.element(), packet.charge())) {
            for (int i = 0; i < packet.count() * stride; i += stride) {
                level.addParticle(type, true, d[i], d[i + 1], d[i + 2], d[i + 3], d[i + 4], d[i + 5]);
            }
        }
    }

    private static List<ParticleOptions> types(BreathElement element, boolean charge) {
        if (charge) {
            return switch (element) {
                case FIRE -> List.of(ModParticles.CLASSIC_FLAME.get(), ParticleTypes.POOF);
                case ICE -> List.of(ModParticles.CLASSIC_FROST.get(), ParticleTypes.CLOUD);
                case LIGHTNING -> List.of(ModParticles.CLASSIC_SPARK.get(), ParticleTypes.POOF);
            };
        }
        return switch (element) {
            case FIRE -> List.of(ParticleTypes.FLAME, ParticleTypes.SMOKE);
            case ICE -> List.of(ModParticles.CLASSIC_SNOWFLAKE.get(), ParticleTypes.CLOUD);
            case LIGHTNING -> List.of(ModParticles.CLASSIC_SPARK.get(), ParticleTypes.SMOKE);
        };
    }
}
