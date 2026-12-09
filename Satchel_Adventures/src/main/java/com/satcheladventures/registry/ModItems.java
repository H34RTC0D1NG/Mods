package com.satcheladventures.registry;

import com.satcheladventures.SatchelAdventures;
import com.satcheladventures.item.SatchelItem;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(SatchelAdventures.MODID);

    /** Una mochila por cada color de tinte. */
    public static final Map<DyeColor, DeferredItem<SatchelItem>> SATCHELS = new EnumMap<>(DyeColor.class);

    static {
        for (DyeColor color : DyeColor.values()) {
            SATCHELS.put(color, ITEMS.registerItem(
                    color.getName() + "_satchel",
                    props -> new SatchelItem(props, color)));
        }
    }

    private ModItems() {
    }
}
