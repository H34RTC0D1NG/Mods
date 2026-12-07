package com.artefactos;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.ArrayList;
import java.util.List;

/** Logros (advancements "impossible" que se conceden desde el codigo). Los morados usan el marco "challenge". */
public class Achievements {

    public static void award(ServerPlayer p, String id) {
        AdvancementHolder h = p.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(Artefactos.MODID, id));
        if (h != null) p.getAdvancements().award(h, "done");
    }

    private static void collect(ItemStack s, List<ArtifactItem> out, int depth) {
        if (s.isEmpty() || depth > 3) return;
        if (s.getItem() instanceof ArtifactItem a) { out.add(a); return; }
        if (!BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("rpg_backpacks")) return;
        ItemContainerContents c = s.get(DataComponents.CONTAINER);
        if (c != null) for (ItemStack in : c.nonEmptyItems()) collect(in, out, depth + 1);
    }

    /** Se llama cada segundo desde QuestManager. */
    public static void check(ServerPlayer p) {
        List<ArtifactItem> owned = new ArrayList<>();
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) collect(inv.getItem(i), owned, 0);
        List<ArtifactItem> equipped = ArtHelper.equipped(p);
        owned.addAll(equipped);

        if (owned.isEmpty()) return;
        award(p, "busqueda");                                                   // primer artefacto
        if (owned.size() >= 7) award(p, "coleccionista");                       // 7 artefactos
        if (owned.stream().filter(a -> a.tier() == ArtifactTier.INMORTAL).count() >= 10) award(p, "falsa_inmortalidad");
        if (equipped.size() >= 2) award(p, "build");                            // 2 equipados
        if (owned.stream().anyMatch(a -> a.tier() == ArtifactTier.DIVINO)) award(p, "divinidad");
        if (owned.stream().anyMatch(a -> a.tier() == ArtifactTier.LEGENDARIO)) award(p, "heroe");
        if (owned.stream().anyMatch(a -> a.type() == ArtifactType.TOMOSONICO)) award(p, "invencible");
    }
}
