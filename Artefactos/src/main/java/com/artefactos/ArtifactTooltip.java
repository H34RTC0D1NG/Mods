package com.artefactos;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;

/** Datos (comunes cliente/servidor) del tooltip personalizado de un artefacto. */
public record ArtifactTooltip(ArtifactType type, ArtifactTier tier, Item item) implements TooltipComponent { }
