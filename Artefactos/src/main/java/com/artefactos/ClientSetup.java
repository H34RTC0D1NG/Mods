package com.artefactos;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.registries.DeferredItem;

public class ClientSetup {

    @EventBusSubscriber(modid = Artefactos.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBus {
        @SubscribeEvent
        public static void registerTooltip(RegisterClientTooltipComponentFactoriesEvent event) {
            event.register(ArtifactTooltip.class, ArtifactClientTooltip::new);
        }

        @SubscribeEvent
        public static void registerHud(RegisterGuiLayersEvent event) {
            event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(Artefactos.MODID, "quest_hud"), new QuestHud());
        }

        /** La Corona se ve negra (modelo "_corrupt") hasta completar Liberacion del Kaos. */
        @SubscribeEvent
        public static void clientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                for (DeferredItem<Item> di : ModItems.ALL) {
                    if (di.get() instanceof ArtifactItem a && a.type() == ArtifactType.CORONA) {
                        ItemProperties.register(a, ResourceLocation.fromNamespaceAndPath(Artefactos.MODID, "corrupt"),
                                (stack, level, entity, seed) -> ClientQuestState.done(QuestId.CORONA) ? 0f : 1f);
                    }
                }
            });
        }
    }

    /** Fondo oscuro violeta y borde con el color de la rareza. */
    @EventBusSubscriber(modid = Artefactos.MODID, value = Dist.CLIENT)
    public static class GameBus {
        @SubscribeEvent
        public static void tooltipColors(RenderTooltipEvent.Color event) {
            if (!(event.getItemStack().getItem() instanceof ArtifactItem item)) return;
            int c = 0xFF000000 | item.tier().color;
            int dark = 0xFF000000 | (((c >> 16 & 0xFF) * 55 / 100) << 16) | (((c >> 8 & 0xFF) * 55 / 100) << 8)
                    | ((c & 0xFF) * 55 / 100);
            event.setBackgroundStart(0xF0120A1C);
            event.setBackgroundEnd(0xF0120A1C);
            event.setBorderStart(c);
            event.setBorderEnd(dark);
        }
    }
}
