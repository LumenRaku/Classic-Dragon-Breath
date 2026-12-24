package lumenraku.classicdragonbreath.client;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Number of animation frames in a texture. Resource packs can replace a texture with a vertical strip
 * (such as 16 x 512 with 32 frames), and only the current frame should be drawn.
 */
public record TextureStrip(int frames, int frameTime) {
    public static final TextureStrip SINGLE = new TextureStrip(1, 1);

    /** A vertical strip of square frames. frameTime is in ticks, with a minimum of 1. */
    public static TextureStrip of(int width, int height, int frameTime) {
        int frames = width > 0 ? Math.max(1, height / width) : 1;
        return new TextureStrip(frames, Math.max(1, frameTime));
    }

    private int frame(long tick) {
        return (int) Math.floorMod(tick / frameTime, (long) frames);
    }

    public float v0(long tick) {
        return frame(tick) / (float) frames;
    }

    public float v1(long tick) {
        return (frame(tick) + 1) / (float) frames;
    }

    /** Reads only the width and height from the PNG header. */
    public static int[] pngSize(InputStream in) throws IOException {
        DataInputStream data = new DataInputStream(in);
        long signature = data.readLong();
        if (signature != 0x89504E470D0A1A0AL) {
            throw new IOException("not a PNG file");
        }
        data.readInt(); // IHDR chunk length
        if (data.readInt() != 0x49484452) {
            throw new IOException("PNG without IHDR");
        }
        return new int[]{data.readInt(), data.readInt()};
    }
}
