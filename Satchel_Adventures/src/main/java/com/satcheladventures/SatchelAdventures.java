package com.satcheladventures;

import com.satcheladventures.registry.ModCreativeTabs;
import com.satcheladventures.registry.ModItems;
import com.satcheladventures.registry.ModMenus;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(SatchelAdventures.MODID)
public class SatchelAdventures {
    public static final String MODID = "satchel_adventures";

    public SatchelAdventures(IEventBus modBus) {
        ModItems.ITEMS.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
    }
}
