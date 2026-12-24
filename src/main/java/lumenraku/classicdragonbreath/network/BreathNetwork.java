package lumenraku.classicdragonbreath.network;

import lumenraku.classicdragonbreath.ClassicDragonBreath;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

/** Network channel. The server and client need the same protocol version. */
public final class BreathNetwork {
    private static final String PROTOCOL = "1";
    /** Particle range: the vanilla 32 blocks plus the blast radius. */
    private static final double PARTICLE_RANGE = 64.0D;

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ClassicDragonBreath.MODID, "main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private BreathNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(0, ExplosionParticlesPacket.class, ExplosionParticlesPacket::encode,
                ExplosionParticlesPacket::decode, ExplosionParticlesPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sendExplosionParticles(ServerLevel level, Vec3 center, ExplosionParticlesPacket packet) {
        CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
                center.x, center.y, center.z, PARTICLE_RANGE, level.dimension())), packet);
    }
}
