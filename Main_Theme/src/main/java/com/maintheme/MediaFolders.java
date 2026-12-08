package com.maintheme;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

public final class MediaFolders {
    private static final Logger LOG = LogUtils.getLogger();
    private MediaFolders() {}

    public static final Set<String> IMAGE_EXT = Set.of("png", "jpg", "jpeg", "gif", "mp4", "webm", "mkv", "mov");
    public static final Set<String> MUSIC_EXT = Set.of("mp3", "mp4", "m4a", "ogg", "wav", "flac", "aac", "opus");
    private static final Set<String> IGNORED = Set.of("txt", "md", "ini", "db", "json");

    public static Path root()   { return FMLPaths.GAMEDIR.get().resolve("Main_Theme"); }
    public static Path images() { return root().resolve("Imagen"); }
    public static Path music()  { return root().resolve("Music"); }
    public static Path sounds(String sub) { return root().resolve("Sounds").resolve(sub); }

    /** Crea Main_Theme/Imagen, Music y Sounds/{Crear,Eliminar,Entrar}. Seguro llamarlo varias veces. */
    public static void ensure() {
        try {
            Files.createDirectories(images());
            Files.createDirectories(music());
            Files.createDirectories(sounds("Crear"));
            Files.createDirectories(sounds("Eliminar"));
            Files.createDirectories(sounds("Entrar"));
            Path readme = root().resolve("LEEME.txt");
            if (!Files.exists(readme)) {
                Files.writeString(readme, """
                    MAIN_THEME - Como usar
                    ======================
                    Imagen/            -> fondo del menu principal: .png .jpg .jpeg .gif .mp4 (.webm .mkv .mov)
                                          Si hay varios archivos se elige uno al azar al abrir el juego.
                    Music/             -> musica del menu: .mp3 .mp4 .ogg .wav (.m4a .flac .aac .opus)
                    Sounds/Crear/      -> suena al pulsar "Crear nuevo mundo" (cualquier formato)
                    Sounds/Entrar/     -> suena al entrar a un mundo o servidor (cualquier formato)
                    Sounds/Eliminar/   -> suena al confirmar "Eliminar" un mundo (cualquier formato)

                    Si hay varios archivos en una carpeta se elige uno al azar.
                    IMPORTANTE: los videos .mp4 y los audios que no sean .mp3/.ogg/.wav necesitan FFMPEG.
                    Pon ffmpeg.exe (o ffmpeg) en esta carpeta (Main_Theme/) o instalalo en el PATH del sistema.
                    """);
            }
        } catch (IOException e) {
            LOG.error("[Main_Theme] No se pudieron crear las carpetas", e);
        }
    }

    public static String ext(Path p) {
        String n = p.getFileName().toString().toLowerCase(Locale.ROOT);
        int i = n.lastIndexOf('.');
        return i < 0 ? "" : n.substring(i + 1);
    }

    /** Lista archivos de una carpeta. exts == null => cualquier formato (menos txt, md, etc.). */
    public static List<Path> list(Path dir, Set<String> exts) {
        if (!Files.isDirectory(dir)) return List.of();
        try (Stream<Path> s = Files.list(dir)) {
            return s.filter(Files::isRegularFile)
                    .filter(p -> !p.getFileName().toString().startsWith("."))
                    .filter(p -> exts != null ? exts.contains(ext(p)) : !IGNORED.contains(ext(p)))
                    .sorted().toList();
        } catch (IOException e) {
            return List.of();
        }
    }
}
