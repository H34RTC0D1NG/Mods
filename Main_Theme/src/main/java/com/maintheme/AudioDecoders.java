package com.maintheme;

import com.mojang.logging.LogUtils;
import javazoom.jl.decoder.*;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.stb.STBVorbisInfo;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class AudioDecoders {
    private static final Logger LOG = LogUtils.getLogger();
    private AudioDecoders() {}

    /** wav/ogg/mp3 se decodifican en Java; el resto (mp4, m4a, flac...) via ffmpeg. */
    public static PcmStream open(Path p) throws IOException {
        String e = MediaFolders.ext(p);
        try {
            switch (e) {
                case "wav", "aif", "aiff", "au", "snd": return javaSound(p);
                case "ogg": return new OggStream(p);
                case "mp3": return new Mp3Stream(p);
                default: break;
            }
        } catch (IOException | RuntimeException | LinkageError ex) {
            LOG.warn("[Main_Theme] Decodificador nativo fallo para {} ({}), probando ffmpeg", p.getFileName(), ex.toString());
        }
        return new FfmpegAudio(p);
    }

    // ---------- wav / aiff / au ----------
    private static PcmStream javaSound(Path p) throws IOException {
        try {
            AudioInputStream in = AudioSystem.getAudioInputStream(p.toFile());
            AudioFormat s = in.getFormat();
            AudioFormat t = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, s.getSampleRate(), 16,
                    s.getChannels(), s.getChannels() * 2, s.getSampleRate(), false);
            AudioInputStream pcm = AudioSystem.getAudioInputStream(t, in);
            PcmStream out = new PcmStream() {
                @Override public int read(byte[] b) throws IOException { return pcm.read(b, 0, b.length); }
                @Override public void close() { try { pcm.close(); } catch (IOException ignored) {} }
            };
            out.rate = (int) s.getSampleRate();
            out.channels = s.getChannels();
            return out;
        } catch (Exception ex) {
            throw new IOException(ex);
        }
    }

    // ---------- mp3 (JLayer) ----------
    private static final class Mp3Stream extends PcmStream {
        private final Bitstream bs;
        private final Decoder dec = new Decoder();
        private byte[] pend = new byte[0];
        private int pos;

        Mp3Stream(Path p) throws IOException {
            InputStream in = new BufferedInputStream(Files.newInputStream(p), 1 << 16);
            bs = new Bitstream(in);
            if (!next()) throw new IOException("mp3 vacio");
        }

        private boolean next() throws IOException {
            try {
                Header h = bs.readFrame();
                if (h == null) return false;
                SampleBuffer sb = (SampleBuffer) dec.decodeFrame(h, bs);
                short[] s = sb.getBuffer();
                int len = sb.getBufferLength();
                byte[] out = new byte[len * 2];
                for (int i = 0; i < len; i++) { out[2 * i] = (byte) s[i]; out[2 * i + 1] = (byte) (s[i] >> 8); }
                pend = out; pos = 0;
                rate = dec.getOutputFrequency();
                channels = Math.max(1, dec.getOutputChannels());
                bs.closeFrame();
                return true;
            } catch (BitstreamException | DecoderException ex) {
                throw new IOException(ex);
            }
        }

        @Override public int read(byte[] b) throws IOException {
            int n = 0;
            while (n < b.length) {
                if (pos >= pend.length && !next()) break;
                int c = Math.min(b.length - n, pend.length - pos);
                System.arraycopy(pend, pos, b, n, c);
                pos += c; n += c;
            }
            return n == 0 ? -1 : n;
        }

        @Override public void close() { try { bs.close(); } catch (BitstreamException ignored) {} }
    }

    // ---------- ogg (STB Vorbis, ya incluido en Minecraft) ----------
    private static final class OggStream extends PcmStream {
        private ByteBuffer data;
        private long handle;
        private ShortBuffer pcm;

        OggStream(Path p) throws IOException {
            byte[] bytes = Files.readAllBytes(p);
            data = MemoryUtil.memAlloc(bytes.length);
            data.put(bytes).flip();
            try (MemoryStack st = MemoryStack.stackPush()) {
                IntBuffer err = st.mallocInt(1);
                handle = STBVorbis.stb_vorbis_open_memory(data, err, null);
                if (handle == 0L) { free(); throw new IOException("ogg invalido (" + err.get(0) + ")"); }
                STBVorbisInfo info = STBVorbisInfo.malloc(st);
                STBVorbis.stb_vorbis_get_info(handle, info);
                rate = info.sample_rate();
                channels = Math.min(2, info.channels());
            }
            pcm = MemoryUtil.memAllocShort(4096 * channels);
        }

        @Override public int read(byte[] b) {
            int frames = Math.min(b.length / (2 * channels), 4096);
            pcm.clear().limit(frames * channels);
            int n = STBVorbis.stb_vorbis_get_samples_short_interleaved(handle, channels, pcm);
            if (n <= 0) return -1;
            int total = n * channels;
            for (int i = 0; i < total; i++) {
                short s = pcm.get(i);
                b[2 * i] = (byte) s; b[2 * i + 1] = (byte) (s >> 8);
            }
            return total * 2;
        }

        private void free() {
            if (data != null) { MemoryUtil.memFree(data); data = null; }
        }

        @Override public void close() {
            if (handle != 0L) { STBVorbis.stb_vorbis_close(handle); handle = 0L; }
            if (pcm != null) { MemoryUtil.memFree(pcm); pcm = null; }
            free();
        }
    }

    // ---------- cualquier otro formato: ffmpeg ----------
    private static final class FfmpegAudio extends PcmStream {
        private final Process proc;
        private final InputStream in;

        FfmpegAudio(Path p) throws IOException {
            String ff = Ffmpeg.path();
            if (ff == null) throw new IOException("El formato ." + MediaFolders.ext(p) + " necesita ffmpeg (ver LEEME.txt)");
            proc = new ProcessBuilder(ff, "-v", "quiet", "-nostdin", "-i", p.toString(),
                    "-vn", "-f", "s16le", "-ar", "44100", "-ac", "2", "-")
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            in = proc.getInputStream();
            rate = 44100; channels = 2;
        }

        @Override public int read(byte[] b) throws IOException {
            int n = in.readNBytes(b, 0, b.length - b.length % 4);
            n -= n % 4;
            return n <= 0 ? -1 : n;
        }

        @Override public void close() { proc.destroyForcibly(); }
    }
}
