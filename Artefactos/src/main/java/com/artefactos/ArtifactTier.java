package com.artefactos;

import net.minecraft.network.chat.Component;

/** Las 7 rarezas. El color es el de la linea alrededor del icono (y del nombre). */
public enum ArtifactTier {
    NORMAL("normal", 0xFFFFFF),
    RARO("raro", 0xFDC745),
    ESPECIAL("especial", 0xFFB86A),
    EPICO("epico", 0x7F22FE),
    LEGENDARIO("legendario", 0xFFD700),
    DIVINO("divino", 0x42D3F2),
    INMORTAL("inmortal", 0xFF637E);

    public final String id;
    public final int color;

    ArtifactTier(String id, int color) { this.id = id; this.color = color; }

    public Component displayName() {
        return Component.translatable("tier." + Artefactos.MODID + "." + id);
    }
}
