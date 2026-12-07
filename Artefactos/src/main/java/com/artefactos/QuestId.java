package com.artefactos;

import net.minecraft.resources.ResourceLocation;

public enum QuestId {
    BERSERKER("berserker", ArtifactType.BERSERKER, 0xFF637E),
    CORONA("corona", ArtifactType.CORONA, 0xB26BFF),
    BRUJAS("brujas", ArtifactType.OJOTABU, 0x6FD36F),
    BESTIA("bestia", ArtifactType.TOMOBESTIA, 0xFFA040),
    TOMO("tomo_berserker", ArtifactType.TOMOBERSERKER, 0x6AA7FF);

    public final String id;
    public final ArtifactType type;
    public final int color;

    QuestId(String id, ArtifactType type, int color) { this.id = id; this.type = type; this.color = color; }

    public ResourceLocation advancement() {
        return ResourceLocation.fromNamespaceAndPath(Artefactos.MODID, id);
    }

    public static QuestId forType(ArtifactType t) {
        for (QuestId q : values()) if (q.type == t) return q;
        return null;
    }
}
