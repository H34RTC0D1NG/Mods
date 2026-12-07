package com.artefactos;

import net.minecraft.world.entity.LivingEntity;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.ArrayList;
import java.util.List;

public class ArtHelper {
    /** Artefactos equipados en slots de Curios. */
    public static List<ArtifactItem> equipped(LivingEntity entity) {
        List<ArtifactItem> out = new ArrayList<>();
        CuriosApi.getCuriosInventory(entity).ifPresent(inv -> {
            for (SlotResult r : inv.findCurios(s -> s.getItem() instanceof ArtifactItem)) {
                out.add((ArtifactItem) r.stack().getItem());
            }
        });
        return out;
    }

    public static double sumA(LivingEntity e, ArtifactType type) {
        double s = 0;
        for (ArtifactItem i : equipped(e)) if (i.type() == type) s += i.a();
        return s;
    }

    public static double maxA(LivingEntity e, ArtifactType type) {
        double m = 0;
        for (ArtifactItem i : equipped(e)) if (i.type() == type) m = Math.max(m, i.a());
        return m;
    }

    public static double maxB(LivingEntity e, ArtifactType type) {
        double m = 0;
        for (ArtifactItem i : equipped(e)) if (i.type() == type) m = Math.max(m, i.b());
        return m;
    }
}
