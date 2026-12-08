package com.maintheme;

import com.mojang.logging.LogUtils;
import net.minecraft.sounds.SoundSource;
import org.slf4j.Logger;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;

/** Sonidos puntuales: Crear / Entrar / Eliminar. Cualquier formato soportado. */
public final class SfxPlayer {
    private static final Logger LOG = LogUtils.getLogger();
    private SfxPlayer() {}

    public static void playRandom(String folder) {
        List<Path> files = MediaFolders.list(MediaFolders.sounds(folder), null);
        if (files.isEmpty()) return;
        Path p = files.get(ThreadLocalRandom.current().nextInt(files.size()));
        Thread t = new Thread(() -> {
            try {
                AudioPlayer.play(p, SoundSource.MASTER, new AtomicBoolean(false));
            } catch (Exception e) {
                LOG.warn("[Main_Theme] No se pudo reproducir {}: {}", p.getFileName(), e.toString());
            }
        }, "Main_Theme-Sfx");
        t.setDaemon(true);
        t.start();
    }
}
