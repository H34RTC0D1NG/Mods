package com.maintheme;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import org.w3c.dom.Node;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageInputStream;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** GIF animado (respeta tiempos y disposicion de frames). */
public final class GifSource extends BgSource {
    private static final Logger LOG = LogUtils.getLogger();
    private volatile List<int[]> frames;
    private int[] delays;
    private long total;
    private long start = 0;
    private int last = -1;

    public GifSource(Path file) {
        Thread t = new Thread(() -> load(file), "Main_Theme-GifLoad");
        t.setDaemon(true);
        t.start();
    }

    private void load(Path file) {
        try (ImageInputStream iis = ImageIO.createImageInputStream(file.toFile())) {
            ImageReader r = ImageIO.getImageReadersByFormatName("gif").next();
            r.setInput(iis, false);
            int n = r.getNumImages(true);

            int cw = 0, ch = 0;
            IIOMetadata sm = r.getStreamMetadata();
            if (sm != null) {
                Node root = sm.getAsTree("javax_imageio_gif_stream_1.0");
                Node lsd = ((IIOMetadataNode) root).getElementsByTagName("LogicalScreenDescriptor").item(0);
                if (lsd instanceof IIOMetadataNode m) {
                    cw = Integer.parseInt(m.getAttribute("logicalScreenWidth"));
                    ch = Integer.parseInt(m.getAttribute("logicalScreenHeight"));
                }
            }
            if (cw <= 0 || ch <= 0) { BufferedImage f0 = r.read(0); cw = f0.getWidth(); ch = f0.getHeight(); }

            BufferedImage canvas = new BufferedImage(cw, ch, BufferedImage.TYPE_INT_ARGB);
            List<int[]> out = new ArrayList<>();
            List<Integer> dl = new ArrayList<>();
            int maxFrames = Integer.MAX_VALUE;
            int outW = 0, outH = 0;

            for (int i = 0; i < n && i < maxFrames; i++) {
                BufferedImage fr = r.read(i);
                IIOMetadataNode root = (IIOMetadataNode) r.getImageMetadata(i).getAsTree("javax_imageio_gif_image_1.0");
                int left = 0, top = 0, delay = 10;
                String disp = "none";
                Node d = root.getElementsByTagName("ImageDescriptor").item(0);
                if (d instanceof IIOMetadataNode m) {
                    left = Integer.parseInt(m.getAttribute("imageLeftPosition"));
                    top = Integer.parseInt(m.getAttribute("imageTopPosition"));
                }
                Node g = root.getElementsByTagName("GraphicControlExtension").item(0);
                if (g instanceof IIOMetadataNode m) {
                    delay = Integer.parseInt(m.getAttribute("delayTime"));
                    disp = m.getAttribute("disposalMethod");
                }

                BufferedImage backup = null;
                if (disp.equals("restoreToPrevious")) {
                    backup = new BufferedImage(cw, ch, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D bg = backup.createGraphics(); bg.drawImage(canvas, 0, 0, null); bg.dispose();
                }

                Graphics2D g2 = canvas.createGraphics();
                g2.drawImage(fr, left, top, null);
                g2.dispose();

                ImageUtil.Px p = ImageUtil.toPx(canvas, 1280);
                out.add(p.abgr());
                outW = p.w(); outH = p.h();
                dl.add(Math.max(delay, 2) * 10);
                if (i == 0) maxFrames = Math.max(1, 25_000_000 / (outW * outH));

                Graphics2D g3 = canvas.createGraphics();
                if (disp.equals("restoreToBackgroundColor")) {
                    g3.setComposite(AlphaComposite.Clear);
                    g3.fillRect(left, top, fr.getWidth(), fr.getHeight());
                } else if (backup != null) {
                    g3.setComposite(AlphaComposite.Src);
                    g3.drawImage(backup, 0, 0, null);
                }
                g3.dispose();
            }

            delays = dl.stream().mapToInt(Integer::intValue).toArray();
            for (int d : delays) total += d;
            w = outW; h = outH;
            frames = out;
            ready = true;
        } catch (Throwable e) {
            LOG.warn("[Main_Theme] Error leyendo GIF {}: {}", file.getFileName(), e.toString());
        }
    }

    @Override public boolean copyInto(NativeImage img) {
        List<int[]> f = frames;
        if (f == null || f.isEmpty()) return false;
        long now = System.nanoTime() / 1_000_000L;
        if (start == 0) start = now;
        long t = (now - start) % Math.max(1, total);
        int idx = 0;
        for (int i = 0; i < delays.length; i++) {
            if (t < delays[i]) { idx = i; break; }
            t -= delays[i];
        }
        if (idx == last) return false;
        last = idx;
        PixelCopy.ints(img, f.get(idx), w, h);
        return true;
    }
}
