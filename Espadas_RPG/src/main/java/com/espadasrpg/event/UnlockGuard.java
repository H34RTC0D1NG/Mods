package com.espadasrpg.event;

import com.espadasrpg.item.WeaponUnlocks;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class UnlockGuard {
    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % 20 != 0) return;

        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && WeaponUnlocks.isWeapon(stack.getItem())
                    && !WeaponUnlocks.isUnlocked(player, stack.getItem())) {
                inv.setItem(i, ItemStack.EMPTY);
                player.sendSystemMessage(Component.literal(
                        "Esta arma solo se obtiene completando su línea de misiones.")
                        .withStyle(s -> s.withColor(0xFF5555)));
            }
        }
    }
}
