package com.espadasrpg.item;

import com.espadasrpg.ModAttachments;
import com.espadasrpg.EspadasRpg;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

/**
 * Las armas solo se obtienen completando su línea de misiones.
 * Llama a grant() desde Artefactos al terminar la línea: marca el arma como desbloqueada y la
 * deja en el inventario como recompensa.
 */
public final class WeaponUnlocks {
    private WeaponUnlocks() {}

    public static boolean isWeapon(Item item) {
        return item == ModItems.HACHA_DEL_BERSERKER.get() || item == ModItems.ESPADA_DE_LOS_CAIDOS.get();
    }

    public static boolean isUnlocked(Player player, Item weapon) {
        return player.getData(ModAttachments.UNLOCKED_WEAPONS.get()).contains(key(weapon));
    }

    public static void grant(ServerPlayer player, Item weapon) {
        Set<String> unlocked = player.getData(ModAttachments.UNLOCKED_WEAPONS.get());
        unlocked.add(key(weapon));
        player.setData(ModAttachments.UNLOCKED_WEAPONS.get(), unlocked);

        ItemStack stack = new ItemStack(weapon);
        if (weapon == ModItems.HACHA_DEL_BERSERKER.get()) {
            Holder<Enchantment> furia = player.level().registryAccess()
                    .lookupOrThrow(Registries.ENCHANTMENT)
                    .getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, EspadasRpg.id("furia_del_berserker")));
            stack.enchant(furia, 1);
        }
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    private static String key(Item weapon) {
        return BuiltInRegistries.ITEM.getKey(weapon).toString();
    }
}
