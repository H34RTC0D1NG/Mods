package com.maintheme;

import com.mojang.blaze3d.platform.NativeImage;

/** Copia pixeles a un NativeImage RGBA usando solo la API publica. */
final class PixelCopy {
    private PixelCopy() {}

    /** abgr: un int por pixel en formato ABGR. */
    static void ints(NativeImage img, int[] abgr, int w, int h) {
        int i = 0;
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                img.setPixelRGBA(x, y, abgr[i++]);
    }

    /** rgba: 4 bytes por pixel (R,G,B,A). */
    static void bytes(NativeImage img, byte[] rgba, int w, int h) {
        int i = 0;
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++, i += 4)
                img.setPixelRGBA(x, y,
                        (rgba[i + 3] & 0xFF) << 24 | (rgba[i + 2] & 0xFF) << 16 | (rgba[i + 1] & 0xFF) << 8 | (rgba[i] & 0xFF));
    }
}
