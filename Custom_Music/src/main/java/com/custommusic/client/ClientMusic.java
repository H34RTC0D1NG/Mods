package com.custommusic.client;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.slf4j.Logger;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.SourceDataLine;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

/**
 * Reproduce canciones de .minecraft/Music/<Zona>/ en bucle aleatorio.
 * Cualquier archivo de la carpeta se intenta reproducir. Formatos soportados: mp3 y wav
 * (ogg no: mp3spi y vorbisspi no pueden cargarse juntos, ver build.gradle).
 */
@OnlyIn(Dist.CLIENT)
public final class ClientMusic {
    private ClientMusic() {}

    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String[] ZONES = {"Boss", "Dungeon", "Pillager", "Village", "Air", "Island", "Sea", "Day", "Night", "Explore"};
    private static final Random RANDOM = new Random();

    private static volatile Session session;
    private static volatile boolean customActive = false;

    /** Una reproducción de una zona. Al cambiar de zona se marca como parada y se crea otra. */
    private static final class Session {
        final String zone;
        final Path folder;
        volatile boolean stopped = false;

        Session(String zone, Path folder) {
            this.zone = zone;
            this.folder = folder;
        }
    }

    /** Crea las carpetas Music/<zona> si no existen, para que el jugador sepa dónde poner sus canciones. */
    public static void init() {
        try {
            Path root = musicRoot();
            for (String zone : ZONES) {
                Files.createDirectories(root.resolve(zone));
            }
        } catch (IOException e) {
            LOGGER.warn("No se pudieron crear las carpetas de Music", e);
        }
    }

    /** true cuando una canción del mod está sonando (la música vanilla queda silenciada). */
    public static boolean isCustomActive() {
        return customActive;
    }

    /** Llamado desde el hilo principal cuando el servidor informa una zona nueva. */
    public static void setZone(String zone) {
        Session current = session;
        if (current != null && !current.stopped && current.zone.equals(zone)) return;

        stopSession();

        Path root = musicRoot();
        Path folder = root.resolve(zone);
        // Día y noche usan Explore como respaldo si su carpeta está vacía.
        if (listTracks(folder).isEmpty() && (zone.equals("Day") || zone.equals("Night"))) {
            folder = root.resolve("Explore");
        }
        if (listTracks(folder).isEmpty()) {
            // Sin canciones para esta zona: vuelve la música normal de Minecraft.
            customActive = false;
            return;
        }

        Minecraft.getInstance().getMusicManager().stopPlaying();
        Session next = new Session(zone, folder);
        session = next;
        customActive = true;

        Thread thread = new Thread(() -> playLoop(next), "CustomMusic-" + zone);
        thread.setDaemon(true);
        thread.start();
    }

    /** Para la reproducción y devuelve la música normal (al salir del mundo o al cambiar de mundo). */
    public static void reset() {
        stopSession();
        customActive = false;
    }

    private static void stopSession() {
        Session current = session;
        session = null;
        if (current != null) {
            current.stopped = true;
        }
    }

    private static Path musicRoot() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("Music");
    }

    private static List<Path> listTracks(Path folder) {
        if (!Files.isDirectory(folder)) return List.of();
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(Files::isRegularFile).sorted().toList();
        } catch (IOException e) {
            LOGGER.warn("No se pudo leer la carpeta {}", folder, e);
            return List.of();
        }
    }

    private static void playLoop(Session mine) {
        int failuresInRow = 0;
        while (!mine.stopped) {
            List<Path> tracks = listTracks(mine.folder);
            if (tracks.isEmpty()) break;

            Path track = tracks.get(RANDOM.nextInt(tracks.size()));
            try {
                playFile(track, mine);
                failuresInRow = 0;
            } catch (Exception e) {
                LOGGER.warn("No se pudo reproducir {} (formato no compatible)", track, e);
                failuresInRow++;
                if (failuresInRow > tracks.size()) break;
            }
        }
        if (session == mine) {
            session = null;
            customActive = false;
        }
    }

    private static void playFile(Path file, Session mine) throws Exception {
        try (AudioInputStream source = AudioSystem.getAudioInputStream(file.toFile())) {
            AudioFormat base = source.getFormat();
            AudioFormat pcm = new AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    base.getSampleRate(),
                    16,
                    base.getChannels(),
                    base.getChannels() * 2,
                    base.getSampleRate(),
                    false);

            try (AudioInputStream decoded = AudioSystem.getAudioInputStream(pcm, source);
                 SourceDataLine line = AudioSystem.getSourceDataLine(pcm)) {
                line.open(pcm);
                line.start();

                byte[] buffer = new byte[4096];
                int read;
                while (!mine.stopped && (read = decoded.read(buffer, 0, buffer.length)) != -1) {
                    applyVolume(line);
                    line.write(buffer, 0, read);
                }
                if (!mine.stopped) {
                    line.drain();
                }
                line.stop();
            }
        }
    }

    /** Usa el volumen de música de las opciones de Minecraft. */
    private static void applyVolume(SourceDataLine line) {
        if (!line.isControlSupported(FloatControl.Type.MASTER_GAIN)) return;
        FloatControl gain = (FloatControl) line.getControl(FloatControl.Type.MASTER_GAIN);

        float volume = Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.MUSIC);
        float db = volume <= 0.0F
                ? gain.getMinimum()
                : (float) (20.0 * Math.log10(volume));
        gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
    }

    /** Si hay una canción del mod sonando, la música vanilla no debe sonar encima. */
    static boolean shouldSilence(SoundInstance sound) {
        return customActive && sound != null && sound.getSource() == SoundSource.MUSIC;
    }
}
