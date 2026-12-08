package com.maintheme;

import java.io.Closeable;
import java.io.IOException;

/** Audio PCM 16-bit little-endian con signo, entrelazado. */
public abstract class PcmStream implements Closeable {
    public int rate = 44100;
    public int channels = 2;

    /** Devuelve bytes leidos (multiplo del tamano de frame) o -1 si termino. */
    public abstract int read(byte[] buf) throws IOException;

    @Override public void close() {}
}
