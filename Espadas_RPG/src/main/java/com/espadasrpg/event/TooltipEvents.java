package com.espadasrpg.event;

import com.espadasrpg.item.WeaponInfo;
import com.espadasrpg.item.WeaponTooltip;
import com.espadasrpg.item.WeaponUnlocks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

public class TooltipEvents {
    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        WeaponInfo info = WeaponTooltip.infoFor(stack);
        if (info == null) return;

        // Si el jugador ya terminó la línea de misiones, la sección de misiones desaparece
        Player player = event.getEntity();
        boolean missionsDone = player != null && WeaponUnlocks.isUnlocked(player, stack.getItem());

        List<Component> lines = event.getToolTip();
        Component name = lines.isEmpty() ? null : lines.get(0);
        lines.clear();
        if (name != null) lines.add(name);
        WeaponTooltip.render(info, stack, lines, !missionsDone);
    }
}
