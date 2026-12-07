package com.chestpreview.tooltip;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Datos del tooltip: los 27 slots (o menos) del contenedor. */
public record ContentsTooltip(List<ItemStack> items) implements TooltipComponent {
}
