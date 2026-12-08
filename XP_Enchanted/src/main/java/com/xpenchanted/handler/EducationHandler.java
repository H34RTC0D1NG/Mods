package com.xpenchanted.handler;

import com.xpenchanted.XpEnchantedMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

/**
 * Aplica el bonus de XP del encantamiento Educación.
 *
 * Fórmula: XP final = XP base * (1 + 0.10 * nivel)
 *   Nivel I = +10%, II = +20%, III = +30%, IV = +40%, V = +50%, X = +100%
 *
 * No funciona con jefes (Ender Dragon y Wither). Sí se combina con Saqueo.
 */
@EventBusSubscriber(modid = XpEnchantedMod.MOD_ID)
public class EducationHandler {

    @SubscribeEvent
    public static void onExperienceDrop(LivingExperienceDropEvent event) {
        Player player = event.getAttackingPlayer();
        if (player == null) {
            return;
        }

        if (event.getEntity() instanceof EnderDragon || event.getEntity() instanceof WitherBoss) {
            return;
        }

        int level = getEducationLevel(player, player.getMainHandItem());
        if (level <= 0) {
            return;
        }

        event.setDroppedExperience(calculateXp(event.getDroppedExperience(), level));
    }

    /** Devuelve el nivel de Educación del ítem, o 0 si no lo tiene. */
    public static int getEducationLevel(Player player, ItemStack stack) {
        return player.level().registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT)
                .getHolder(XpEnchantedMod.EDUCATION)
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack))
                .orElse(0);
    }

    /** Aplica el multiplicador +10% por nivel y redondea al entero más cercano. */
    public static int calculateXp(int baseXp, int level) {
        return (int) Math.round(baseXp * (1.0 + 0.10 * level));
    }
}
