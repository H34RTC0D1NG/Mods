package com.maintheme;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

/** Mod 100% cliente. Todo el contenido se lee de la carpeta Main_Theme/ del juego. */
@Mod(value = MainTheme.MODID, dist = Dist.CLIENT)
public class MainTheme {
    public static final String MODID = "main_theme";

    public MainTheme() {
        MediaFolders.ensure();
    }
}
