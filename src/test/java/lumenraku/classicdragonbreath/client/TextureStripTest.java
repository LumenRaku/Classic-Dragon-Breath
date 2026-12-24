package lumenraku.classicdragonbreath.client;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class TextureStripTest {

    @Test
    void singleImageUsesTheWholeTexture() {
        TextureStrip strip = TextureStrip.of(8, 8, 1);
        assertEquals(1, strip.frames());
        assertEquals(0.0F, strip.v0(123L));
        assertEquals(1.0F, strip.v1(123L));
    }

    @Test
    void animatedStripDrawsOnlyOneFrame() {
        // Refined Torches flame: 16 x 512, 32 frames, 2 ticks per frame
        TextureStrip strip = TextureStrip.of(16, 512, 2);
        assertEquals(32, strip.frames());
        assertEquals(0.0F, strip.v0(0L), 1e-6);
        assertEquals(1.0F / 32.0F, strip.v1(0L), 1e-6);
    }

    @Test
    void animatedStripAdvancesEveryFrameTime() {
        TextureStrip strip = TextureStrip.of(16, 512, 2);
        assertEquals(0.0F, strip.v0(1L), 1e-6);
        assertEquals(1.0F / 32.0F, strip.v0(2L), 1e-6);
        assertEquals(31.0F / 32.0F, strip.v0(63L), 1e-6);
        assertEquals(0.0F, strip.v0(64L), 1e-6);
    }

    @Test
    void zeroFrameTimeIsTreatedAsOneTick() {
        TextureStrip strip = TextureStrip.of(16, 32, 0);
        assertEquals(0.5F, strip.v0(1L), 1e-6);
    }

    @Test
    void readsSizeFromPngHeader() throws IOException {
        byte[] header = new byte[24];
        byte[] sig = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 0, 0, 0, 13, 'I', 'H', 'D', 'R'};
        System.arraycopy(sig, 0, header, 0, sig.length);
        header[19] = 16;          // width 16
        header[22] = 2;           // height 512 = 0x0200
        int[] size = TextureStrip.pngSize(new ByteArrayInputStream(header));
        assertArrayEquals(new int[]{16, 512}, size);
    }

    @Test
    void rejectsNonPngData() {
        assertThrows(IOException.class, () -> TextureStrip.pngSize(new ByteArrayInputStream(new byte[24])));
    }
}
