package com.maintheme;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Elige un archivo de Main_Theme/Imagen y lo dibuja como fondo del menu (recortado tipo "cover"). */
public final class BackgroundManager {
    private BackgroundManager() {}

    private static final ResourceLocation TEX =
            ResourceLocation.fromNamespaceAndPath(MainTheme.MODID, "dynamic/background");

    private static Path chosen;
    private static long lastScan = 0;
    private static BgSource source;
    private static DynamicTexture texture;
    private static long lastDraw = 0;

    /** @return true si dibujo un fondo propio. */
    public static boolean render(GuiGraphics g, int sw, int sh) {
        long now = System.currentTimeMillis();
        lastDraw = now; // el menu esta visible: no liberar el fondo mientras carga

        if (chosen == null && now - lastScan > 5000) {
            lastScan = now;
            List<Path> files = MediaFolders.list(MediaFolders.images(), MediaFolders.IMAGE_EXT);
            if (!files.isEmpty()) chosen = files.get(ThreadLocalRandom.current().nextInt(files.size()));
        }
        if (chosen == null) return false;

        if (source == null) source = create(chosen);
        if (source == null || !source.ready) return false;

        if (texture == null) {
            NativeImage ni = new NativeImage(NativeImage.Format.RGBA, source.w, source.h, false);
            texture = new DynamicTexture(ni);
            Minecraft.getInstance().getTextureManager().register(TEX, texture);
        }
        NativeImage px = texture.getPixels();
        if (px != null && source.copyInto(px)) {
            texture.upload();
            texture.setFilter(true, false); // suavizado
        }

        int tw = source.w, th = source.h;
        float ra = (float) sw / sh, rt = (float) tw / th;
        float u = 0, v = 0;
        int uw = tw, vh = th;
        if (rt > ra) { uw = Math.max(1, (int) (th * ra)); u = (tw - uw) / 2f; }
        else         { vh = Math.max(1, (int) (tw / ra)); v = (th - vh) / 2f; }

        g.blit(TEX, 0, 0, sw, sh, u, v, uw, vh, tw, th);
        return true;
    }

    /** Libera video/gif si ya no se esta mostrando el menu principal. */
    public static void tick() {
        if (source != null && System.currentTimeMillis() - lastDraw > 2000) close();
    }

    public static void close() {
        if (source != null) { source.close(); source = null; }
        if (texture != null) {
            Minecraft.getInstance().getTextureManager().release(TEX);
            texture = null;
        }
    }

    private static BgSource create(Path p) {
        return switch (MediaFolders.ext(p)) {
            case "gif" -> new GifSource(p);
            case "png", "jpg", "jpeg" -> new StaticSource(p);
            default -> new VideoSource(p);
        };
    }
}
