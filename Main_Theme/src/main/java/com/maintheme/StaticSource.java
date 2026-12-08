package com.maintheme;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Path;

/** png / jpg / jpeg */
public final class StaticSource extends BgSource {
    private static final Logger LOG = LogUtils.getLogger();
    private volatile int[] px;
    private boolean uploaded;

    public StaticSource(Path file) {
        Thread t = new Thread(() -> {
            try {
                BufferedImage img = ImageIO.read(file.toFile());
                if (img == null) { LOG.warn("[Main_Theme] Imagen no valida: {}", file.getFileName()); return; }
                ImageUtil.Px p = ImageUtil.toPx(img, 2560);
                w = p.w(); h = p.h(); px = p.abgr();
                ready = true;
            } catch (Throwable e) {
                LOG.warn("[Main_Theme] Error leyendo {}: {}", file.getFileName(), e.toString());
            }
        }, "Main_Theme-ImageLoad");
        t.setDaemon(true);
        t.start();
    }

    @Override public boolean copyInto(NativeImage img) {
        if (uploaded || px == null) return false;
        PixelCopy.ints(img, px, w, h);
        uploaded = true;
        px = null;
        return true;
    }
}
