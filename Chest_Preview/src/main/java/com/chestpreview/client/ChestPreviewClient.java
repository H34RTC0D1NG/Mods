package com.chestpreview.client;

import com.chestpreview.ChestPreview;
import com.chestpreview.tooltip.ClientContentsTooltip;
import com.chestpreview.tooltip.ContentsTooltip;
import com.chestpreview.compat.ChestTransporterCompat;
import com.mojang.datafixers.util.Either;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

import java.util.List;

public final class ChestPreviewClient {
    private ChestPreviewClient() {}

    /** Bus de juego (cliente): agrega el tooltip al ítem cuando el mouse está encima. */
    @EventBusSubscriber(modid = ChestPreview.MODID, value = Dist.CLIENT)
    public static final class GameEvents {
        @SubscribeEvent
        public static void onGather(RenderTooltipEvent.GatherComponents event) {
            ItemStack stack = event.getItemStack();
            List<ItemStack> items = ChestTransporterCompat.contentsOf(stack);
            if (items == null || items.isEmpty()) return;
            event.getTooltipElements().add(Either.right(new ContentsTooltip(items)));
        }
    }

    /** Bus de mod (cliente): enlaza el dato del tooltip con su dibujo. */
    @EventBusSubscriber(modid = ChestPreview.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        @SubscribeEvent
        public static void onRegisterFactories(RegisterClientTooltipComponentFactoriesEvent event) {
            event.register(ContentsTooltip.class, ClientContentsTooltip::new);
        }
    }
}
