package com.satcheladventures.item;

import com.satcheladventures.menu.SatchelMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;

/** Mochila con 27 espacios. Cada color es un item distinto con su propia textura. */
public class SatchelItem extends Item {
    public static final int SIZE = 27;
    public static final int UPGRADE_SLOTS = 5;

    private final DyeColor color;

    public SatchelItem(Properties properties, DyeColor color) {
        super(properties.stacksTo(1));
        this.color = color;
    }

    public DyeColor getColor() {
        return color;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            int index = hand == InteractionHand.MAIN_HAND
                    ? player.getInventory().selected
                    : Inventory.SLOT_OFFHAND;
            MenuProvider provider = new SimpleMenuProvider(
                    (id, inv, p) -> new SatchelMenu(id, inv, index),
                    stack.getHoverName());
            serverPlayer.openMenu(provider, buf -> buf.writeInt(index));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
