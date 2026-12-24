package lumenraku.classicdragonbreath.network;

import lumenraku.classicdragonbreath.breath.BreathElement;
import lumenraku.classicdragonbreath.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * All particles of one explosion in a single packet, as in 1.12.2.
 * Sending them one by one would take hundreds of packets for an adult dragon.
 * @param charge true for charge explosions, which use different particles
 * @param data   x, y, z and velocity x, y, z of each particle in a row
 */
public record ExplosionParticlesPacket(BreathElement element, boolean charge, float[] data) {
    /** x, y, z and velocity x, y, z. */
    public static final int STRIDE = 6;
    /** Limits the packet size. */
    public static final int MAX_PARTICLES = 4096;

    public int count() {
        return Math.min(data.length / STRIDE, MAX_PARTICLES);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(element);
        buf.writeBoolean(charge);
        int count = count();
        buf.writeVarInt(count);
        for (int i = 0; i < count * STRIDE; i++) {
            buf.writeFloat(data[i]);
        }
    }

    public static ExplosionParticlesPacket decode(FriendlyByteBuf buf) {
        BreathElement element = buf.readEnum(BreathElement.class);
        boolean charge = buf.readBoolean();
        int count = Math.min(buf.readVarInt(), MAX_PARTICLES);
        float[] data = new float[count * STRIDE];
        for (int i = 0; i < data.length; i++) {
            data[i] = buf.readFloat();
        }
        return new ExplosionParticlesPacket(element, charge, data);
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandlers.explosionParticles(this)));
        context.get().setPacketHandled(true);
    }
}
