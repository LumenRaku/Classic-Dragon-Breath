package lumenraku.classicdragonbreath.network;

import io.netty.buffer.Unpooled;
import lumenraku.classicdragonbreath.breath.BreathElement;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExplosionParticlesPacketTest {
    @Test
    void roundTripKeepsElementAndPositions() {
        ExplosionParticlesPacket sent = new ExplosionParticlesPacket(BreathElement.ICE, true,
                new float[]{1.5F, 64.25F, -3.0F, 0.1F, 0.2F, -0.3F, 10F, 20F, 30F, 0F, 0F, 0F});
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        sent.encode(buf);
        ExplosionParticlesPacket got = ExplosionParticlesPacket.decode(buf);
        assertEquals(BreathElement.ICE, got.element());
        assertTrue(got.charge());
        assertArrayEquals(sent.data(), got.data());
        assertEquals(2, got.count());
        assertEquals(0, buf.readableBytes());
    }

    @Test
    void tooManyPositionsAreCapped() {
        float[] many = new float[(ExplosionParticlesPacket.MAX_PARTICLES + 10) * ExplosionParticlesPacket.STRIDE];
        ExplosionParticlesPacket packet = new ExplosionParticlesPacket(BreathElement.FIRE, false, many);
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        packet.encode(buf);
        assertEquals(ExplosionParticlesPacket.MAX_PARTICLES, ExplosionParticlesPacket.decode(buf).count());
    }
}
