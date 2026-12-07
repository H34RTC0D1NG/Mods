package com.artefactos;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Artefactos.MODID)
public class Artefactos {
    public static final String MODID = "artefactos";

    public Artefactos(IEventBus modBus) {
        ModItems.ITEMS.register(modBus);
        ModTabs.TABS.register(modBus);
        ModAttachments.ATTACHMENTS.register(modBus);
    }
}
