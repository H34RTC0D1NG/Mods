package com.espadasrpg.item;

import com.espadasrpg.item.WeaponInfo;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.List;

/** Dibuja el tooltip de las armas. */
public final class WeaponTooltip {
    public static final int GRAY = 0xAAAAAA;
    public static final int WHITE = 0xFFFFFF;
    public static final int GOLD = 0xFFAA00;
    public static final int YELLOW = 0xFFFF55;
    public static final int GREEN = 0x55FF55;
    public static final int CYAN = 0x55FFFF;
    public static final int CRIMSON = 0xDC143C;

    /** Bonos que da el encantamiento Furia del Berserker. */
    private static final float FURIA_ALCANCE = 0.8f;
    private static final float FURIA_VELOCIDAD = 1.2f;

    private WeaponTooltip() {}

    public static WeaponInfo infoFor(ItemStack stack) {
        if (stack.is(ModItems.HACHA_DEL_BERSERKER.get())) return BerserkerAxeItem.INFO;
        if (stack.is(ModItems.ESPADA_DE_LOS_CAIDOS.get())) return FallenSwordItem.INFO;
        return null;
    }

    public static void render(WeaponInfo w, ItemStack stack, List<Component> out, boolean showMissions) {
        ItemEnchantments enchants = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        boolean furia = false;
        for (Holder<Enchantment> h : enchants.keySet()) {
            if ("espadas_rpg:furia_del_berserker".equals(h.getRegisteredName())) furia = true;
        }
        float reach = w.reach() + (furia ? FURIA_ALCANCE : 0f);
        float speed = w.speed() + (furia ? FURIA_VELOCIDAD : 0f);

        out.add(text("★".repeat(w.stars()) + "☆".repeat(Math.max(0, 5 - w.stars())) + "  " + w.rarity(), w.rarityColor()));
        for (String d : w.description()) {
            out.add(Component.literal(d).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(GRAY)).withItalic(true)));
        }
        out.add(Component.empty());

        header(out, "[!] Información del Arma");
        out.add(stat("Daño", fmt(w.damage())));
        out.add(stat("Velocidad de ataque", fmt(speed)));
        out.add(stat("Alcance de Entidades", fmt(reach)));
        out.add(stat("Durabilidad", String.valueOf(w.durability())));
        out.add(Component.empty());

        header(out, "[!] Uso");
        out.add(text("  Activa: " + w.activeName(), YELLOW));
        out.add(text("     Modo: " + w.activeMode(), GRAY));
        for (String e : w.activeEffects()) out.add(text("     " + e, WHITE));
        out.add(text("  Pasiva: " + w.passiveName(), GREEN));
        for (String e : w.passiveEffects()) out.add(text("     " + e, WHITE));
        out.add(text("  Orbe: " + w.orbName(), w.orbColor()));
        for (String e : w.orbEffects()) out.add(text("     " + e, WHITE));
        out.add(Component.empty());

        if (showMissions) {
            header(out, "[!] Misiones");
            for (String m : w.missions()) out.add(text("  - " + m, WHITE));
            if (w.achievement() != null) out.add(text("  Logro: " + w.achievement(), YELLOW));
            out.add(Component.empty());
        }

        // Zona de encantamientos: solo aparece si el arma está encantada
        if (!enchants.isEmpty()) {
            header(out, "[!] Encantamientos");
            for (Holder<Enchantment> holder : enchants.keySet()) {
                int level = enchants.getLevel(holder);
                String name = Enchantment.getFullname(holder, level).getString();
                boolean isFuria = "espadas_rpg:furia_del_berserker".equals(holder.getRegisteredName());
                out.add(text("  " + name, isFuria ? CRIMSON : WHITE));
            }
        }
    }

    private static void header(List<Component> out, String title) {
        out.add(text(title, GOLD));
        out.add(Component.empty());
    }

    public static MutableComponent text(String s, int color) {
        return Component.literal(s).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(color)));
    }

    private static MutableComponent stat(String label, String value) {
        return text("  " + label + " : ", GRAY).append(text(value, CYAN));
    }

    static String fmt(float v) {
        double r = Math.round(v * 100) / 100.0;
        return r == Math.floor(r) ? String.valueOf((long) r) : String.valueOf(r);
    }
}
