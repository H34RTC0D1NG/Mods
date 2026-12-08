package com.maintheme;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

/** Reproduce un archivo (bloqueante) usando Java Sound, respetando los volumenes de Minecraft. */
public final class AudioPlayer {
    private AudioPlayer() {}

    public static void play(Path file, SoundSource category, AtomicBoolean stop) throws Exception {
        try (PcmStream s = AudioDecoders.open(file)) {
            AudioFormat fmt = new AudioFormat(s.rate, 16, s.channels, true, false);
            SourceDataLine line = AudioSystem.getSourceDataLine(fmt);
            int frame = 2 * s.channels;
            int buffer = Math.max(4096, s.rate * frame / 5);
            buffer -= buffer % frame;
            line.open(fmt, buffer);
            line.start();
            try {
                byte[] data = new byte[4096];
                int n;
                while (!stop.get() && (n = s.read(data)) > 0) {
                    applyVolume(data, n, volume(category));
                    line.write(data, 0, n);
                }
                if (!stop.get()) line.drain();
            } finally {
                line.stop();
                line.flush();
                line.close();
            }
        }
    }

    private static float volume(SoundSource cat) {
        var o = Minecraft.getInstance().options;
        float master = o.getSoundSourceVolume(SoundSource.MASTER);
        return cat == SoundSource.MASTER ? master : master * o.getSoundSourceVolume(cat);
    }

    private static void applyVolume(byte[] b, int n, float v) {
        if (v >= 0.999F) return;
        for (int i = 0; i + 1 < n; i += 2) {
            short s = (short) ((b[i] & 0xFF) | (b[i + 1] << 8));
            s = (short) (s * v);
            b[i] = (byte) s; b[i + 1] = (byte) (s >> 8);
        }
    }
}
