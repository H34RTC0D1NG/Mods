package com.maintheme;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

final class ImageUtil {
    private ImageUtil() {}

    /** Pixeles ya en formato ABGR (el que usa NativeImage RGBA). */
    record Px(int w, int h, int[] abgr) {}

    static Px toPx(BufferedImage src, int maxW) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage img = src;
        if (w > maxW) {
            int nh = Math.max(1, h * maxW / w);
            BufferedImage s = new BufferedImage(maxW, nh, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = s.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(src, 0, 0, maxW, nh, null);
            g.dispose();
            img = s; w = maxW; h = nh;
        }
        int[] p = img.getRGB(0, 0, w, h, null, 0, w);
        for (int i = 0; i < p.length; i++) {
            int c = p[i];
            p[i] = (c & 0xFF00FF00) | ((c >> 16) & 0xFF) | ((c & 0xFF) << 16);
        }
        return new Px(w, h, p);
    }
}
