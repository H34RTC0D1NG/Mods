package com.espadasrpg.item;

import com.espadasrpg.EspadasRpg;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private ModItems() {}

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EspadasRpg.MODID);

    public static final DeferredItem<Item> HACHA_DEL_BERSERKER =
            ITEMS.registerItem("hacha_del_berserker", BerserkerAxeItem::new);

    public static final DeferredItem<Item> ESPADA_DE_LOS_CAIDOS =
            ITEMS.registerItem("espada_de_los_caidos", FallenSwordItem::new);
}
