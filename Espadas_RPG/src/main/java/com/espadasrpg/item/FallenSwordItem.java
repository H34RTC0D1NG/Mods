package com.espadasrpg.item;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.Item;

import java.util.List;
import net.minecraft.world.item.ItemStack;

/** Espada de los Caídos: DMG 12, SPD 1, alcance 2.5, durabilidad 400. Rareza Legendaria. */
public class FallenSwordItem extends Item {
    public static final int COLOR = 0xFFD700;

    public static final WeaponInfo INFO = new WeaponInfo(
            "Legendaria", COLOR, 4,
            List.of("Espada de los Caídos.",
                    "Se obtiene al completar Liberación del Kaos y El Camino De Las Brujas."),
            12f, 1.0f, 2.5f, 400,
            "Furia del Tótem",
            "Se activa cuando se activa un Tótem",
            List.of("+60% de velocidad de ataque.",
                    "Probabilidad de crítico 100% y daño crítico +100%.",
                    "Duración: 20 segundos."),
            "Corona de los Caídos",
            List.of("Requiere la Corona de los Caídos equipada.", "+10 de ataque."),
            "Orbe de los Caídos", 0xFFD700,
            List.of("Al estar al 20% de vida o menos: +80% de velocidad y velocidad de ataque."),
            List.of("Liberación del Kaos", "El Camino De Las Brujas",
                    "Liberación de los Caídos: vence 5 raids en diferentes aldeas"),
            null);

    public FallenSwordItem(Properties properties) {
        super(properties
                .durability(400)
                .attributes(WeaponStats.create(12f, 1.0f, 2.5f)));
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(getDescriptionId())
                .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(COLOR)));
    }

}
