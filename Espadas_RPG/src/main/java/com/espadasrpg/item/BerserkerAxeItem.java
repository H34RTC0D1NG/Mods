package com.espadasrpg.item;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.Item;

import java.util.List;
import net.minecraft.world.item.ItemStack;

/** Hacha del Berserker: DMG 15, SPD 1.8, alcance 3.2, durabilidad 800. Rareza Inmortal. */
public class BerserkerAxeItem extends Item {
    public static final int COLOR = 0xB05CFF;

    public static final WeaponInfo INFO = new WeaponInfo(
            "Inmortal", COLOR, 5,
            List.of("Arma del Berserker.", "Se obtiene al completar la línea de misiones del Berserker."),
            15f, 1.8f, 3.2f, 800,
            "Iracundo",
            "Automática al estar al 10% de vida o menos",
            List.of("Entras en estado Iracundo: aumenta tu fuerza en 800%."),
            "Bandera del Berserker",
            List.of("Requiere el Artefacto La Bandera del Berserker equipado.", "+10 de ataque base del arma."),
            "Orbe del Caballero Desbocado", 0xB05CFF,
            List.of("Al activarse un Tótem: +120% de ataque."),
            List.of("El Camino Del Berseker", "El Tomo Del Berserker",
                    "Los Fundamentos del Berserker I", "Los Fundamentos del Berserker II"),
            "El Final: Termina el Camino del Berserker y vuélvete el Berserker");

    public BerserkerAxeItem(Properties properties) {
        super(properties
                .durability(800)
                .attributes(WeaponStats.create(15f, 1.8f, 3.2f)));
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(getDescriptionId())
                .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(COLOR)));
    }

}
