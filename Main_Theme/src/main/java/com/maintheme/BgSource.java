package com.maintheme;

import com.mojang.blaze3d.platform.NativeImage;

/** Origen de pixeles del fondo (imagen, gif o video). */
public abstract class BgSource {
    public volatile boolean ready;
    public int w, h;

    /** Se llama en el hilo de render. Copia pixeles si hay cambios y devuelve true si cambio. */
    public abstract boolean copyInto(NativeImage img);

    public void close() {}
}
