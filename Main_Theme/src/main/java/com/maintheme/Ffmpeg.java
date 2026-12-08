package com.maintheme;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.nio.file.Files;
import java.nio.file.Path;

/** Localiza ffmpeg: primero dentro de Main_Theme/, luego en el PATH. */
public final class Ffmpeg {
    private static final Logger LOG = LogUtils.getLogger();
    private static String cached;
    private static boolean checked;
    private Ffmpeg() {}

    public static synchronized String path() {
        if (checked) return cached;
        checked = true;
        Path r = MediaFolders.root();
        String[] local = { "ffmpeg.exe", "ffmpeg", "ffmpeg/ffmpeg.exe", "ffmpeg/ffmpeg", "ffmpeg/bin/ffmpeg.exe", "ffmpeg/bin/ffmpeg" };
        for (String l : local) {
            Path p = r.resolve(l);
            if (Files.isRegularFile(p) && test(p.toString())) { cached = p.toString(); return cached; }
        }
        if (test("ffmpeg")) cached = "ffmpeg";
        else LOG.warn("[Main_Theme] ffmpeg no encontrado: los videos y algunos audios no funcionaran.");
        return cached;
    }

    private static boolean test(String cmd) {
        try {
            Process p = new ProcessBuilder(cmd, "-version").redirectErrorStream(true).start();
            p.getInputStream().readAllBytes();
            return p.waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }
}
