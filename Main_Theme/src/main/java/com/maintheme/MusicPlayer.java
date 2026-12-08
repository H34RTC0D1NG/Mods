package com.maintheme;

import com.mojang.logging.LogUtils;
import net.minecraft.sounds.SoundSource;
import org.slf4j.Logger;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/** Reproduce en bucle (aleatorio) los archivos de Main_Theme/Music mientras estas en el menu. */
public final class MusicPlayer {
    private static final Logger LOG = LogUtils.getLogger();
    private MusicPlayer() {}

    private static Thread thread;
    private static AtomicBoolean stopFlag;
    private static long lastScan = 0;
    private static List<Path> cache = List.of();

    public static synchronized boolean hasTracks() {
        long now = System.currentTimeMillis();
        if (now - lastScan > 5000) {
            lastScan = now;
            cache = MediaFolders.list(MediaFolders.music(), MediaFolders.MUSIC_EXT);
        }
        return !cache.isEmpty();
    }

    public static synchronized boolean isPlaying() {
        return thread != null && thread.isAlive();
    }

    /** @return true si acaba de empezar a sonar. */
    public static synchronized boolean ensurePlaying() {
        if (isPlaying() || !hasTracks()) return false;
        AtomicBoolean flag = new AtomicBoolean(false);
        stopFlag = flag;
        thread = new Thread(() -> loop(flag), "Main_Theme-Music");
        thread.setDaemon(true);
        thread.start();
        return true;
    }

    public static synchronized void stop() {
        if (stopFlag != null) stopFlag.set(true);
        stopFlag = null;
        thread = null;
    }

    private static void loop(AtomicBoolean flag) {
        try {
            while (!flag.get()) {
                List<Path> tracks = new ArrayList<>(MediaFolders.list(MediaFolders.music(), MediaFolders.MUSIC_EXT));
                if (tracks.isEmpty()) return;
                Collections.shuffle(tracks);
                for (Path p : tracks) {
                    if (flag.get()) return;
                    try {
                        AudioPlayer.play(p, SoundSource.MUSIC, flag);
                    } catch (Exception e) {
                        LOG.warn("[Main_Theme] No se pudo reproducir {}: {}", p.getFileName(), e.toString());
                        Thread.sleep(500);
                    }
                }
                Thread.sleep(300);
            }
        } catch (InterruptedException ignored) {
        }
    }
}
