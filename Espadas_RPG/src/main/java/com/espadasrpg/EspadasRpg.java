package com.espadasrpg;

import com.espadasrpg.event.CombatEvents;
import com.espadasrpg.event.TooltipEvents;
import com.espadasrpg.event.UnlockGuard;
import com.espadasrpg.item.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(EspadasRpg.MODID)
public class EspadasRpg {
    public static final String MODID = "espadas_rpg";

    public EspadasRpg(IEventBus modEventBus) {
        ModItems.ITEMS.register(modEventBus);
        ModAttachments.ATTACHMENTS.register(modEventBus);
        NeoForge.EVENT_BUS.register(new CombatEvents());
        NeoForge.EVENT_BUS.register(new TooltipEvents());
        NeoForge.EVENT_BUS.register(new UnlockGuard());
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
