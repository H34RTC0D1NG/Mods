package com.satcheladventures.registry;

import com.satcheladventures.SatchelAdventures;
import com.satcheladventures.menu.SatchelMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(BuiltInRegistries.MENU, SatchelAdventures.MODID);

    /** Un solo tipo de menú para todas las mochilas: el índice de la mochila llega como dato extra. */
    public static final DeferredHolder<MenuType<?>, MenuType<SatchelMenu>> SATCHEL =
            MENUS.register("satchel", () -> IMenuTypeExtension.create(
                    (id, inv, buf) -> new SatchelMenu(id, inv, buf.readInt())));

    private ModMenus() {
    }
}
