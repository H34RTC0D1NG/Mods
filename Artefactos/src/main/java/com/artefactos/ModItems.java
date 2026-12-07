package com.artefactos;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Artefactos.MODID);
    public static final List<DeferredItem<Item>> ALL = new ArrayList<>();

    static {
        for (ArtifactType type : ArtifactType.values()) {
            for (ArtifactTier tier : ArtifactTier.values()) {
                ALL.add(ITEMS.register(type.id + "_" + tier.id,
                        () -> new ArtifactItem(type, tier, new Item.Properties().stacksTo(1))));
            }
        }
    }

    public static final DeferredItem<Item> PRIMER_TOMO = ITEMS.register("primer_tomo_berserker",
            () -> new PrimerTomoItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
}
