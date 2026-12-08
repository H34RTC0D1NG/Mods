package com.maintheme;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.io.InputStream;
import java.nio.file.Path;

/** mp4 / webm / mkv / mov: se decodifica con ffmpeg (en bucle, sin audio). */
public final class VideoSource extends BgSource {
    private static final Logger LOG = LogUtils.getLogger();
    private static final int W = 1280, H = 720, FPS = 30;

    private final Object lock = new Object();
    private final byte[] back = new byte[W * H * 4];
    private final byte[] front = new byte[W * H * 4];
    private boolean fresh;
    private volatile boolean closed;
    private volatile Process proc;

    public VideoSource(Path file) {
        w = W; h = H;
        Thread t = new Thread(() -> run(file), "Main_Theme-Video");
        t.setDaemon(true);
        t.start();
        Runtime.getRuntime().addShutdownHook(new Thread(this::close));
    }

    private void run(Path file) {
        String ff = Ffmpeg.path();
        if (ff == null) { LOG.warn("[Main_Theme] Para usar videos de fondo necesitas ffmpeg (ver LEEME.txt)"); return; }
        try {
            proc = new ProcessBuilder(ff, "-v", "quiet", "-nostdin", "-stream_loop", "-1", "-i", file.toString(),
                    "-an", "-vf", "fps=" + FPS + ",scale=" + W + ":" + H + ":force_original_aspect_ratio=increase,crop=" + W + ":" + H,
                    "-pix_fmt", "rgba", "-f", "rawvideo", "-")
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            InputStream in = proc.getInputStream();
            long next = System.nanoTime();
            long step = 1_000_000_000L / FPS;
            while (!closed) {
                int n = in.readNBytes(back, 0, back.length);
                if (n < back.length) break;
                synchronized (lock) {
                    System.arraycopy(back, 0, front, 0, back.length);
                    fresh = true;
                }
                ready = true;
                next += step;
                long sleep = next - System.nanoTime();
                if (sleep > 0) Thread.sleep(sleep / 1_000_000L, (int) (sleep % 1_000_000L));
                else next = System.nanoTime();
            }
        } catch (InterruptedException ignored) {
        } catch (Exception e) {
            LOG.warn("[Main_Theme] Error con el video {}: {}", file.getFileName(), e.toString());
        } finally {
            close();
        }
    }

    @Override public boolean copyInto(NativeImage img) {
        synchronized (lock) {
            if (!fresh) return false;
            PixelCopy.bytes(img, front, W, H);
            fresh = false;
            return true;
        }
    }

    @Override public void close() {
        closed = true;
        Process p = proc;
        if (p != null) p.destroyForcibly();
    }
}
