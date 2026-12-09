package com.satcheladventures.menu;

import com.satcheladventures.item.SatchelItem;
import com.satcheladventures.registry.ModMenus;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * Pantalla de la mochila.
 * Orden de slots:
 *   0..26   inventario de la mochila (27)
 *   27..53  inventario del jugador (27)
 *   54..62  barra rápida (9)
 */
public class SatchelMenu extends AbstractContainerMenu {
    public static final int SATCHEL_SLOTS = SatchelItem.SIZE;

    private final Inventory playerInventory;
    private final int satchelIndex;
    private final SimpleContainer contents = new SimpleContainer(SATCHEL_SLOTS) {
        @Override
        public void setChanged() {
            super.setChanged();
            saveToStack();
        }
    };

    /**
     * @param satchelIndex índice de la mochila en el inventario del jugador
     *                     (barra rápida, o 40 para la mano izquierda).
     */
    public SatchelMenu(int id, Inventory playerInventory, int satchelIndex) {
        super(ModMenus.SATCHEL.get(), id);
        this.playerInventory = playerInventory;
        this.satchelIndex = satchelIndex;

        loadFromStack();

        // Mochila (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(contents, col + row * 9, 8 + col * 18, 18 + row * 18) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return !(stack.getItem() instanceof SatchelItem);
                    }
                });
            }
        }

        // Inventario del jugador (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 85 + row * 18));
            }
        }

        // Barra rápida
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 143));
        }
    }

    /** Carga el contenido de la mochila desde su componente. */
    private void loadFromStack() {
        ItemStack satchel = getSatchelStack();
        if (satchel.isEmpty()) {
            return;
        }
        ItemContainerContents items = satchel.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        items.copyInto(contents.getItems());
    }

    /** Guarda el contenido en la mochila (solo en el servidor). */
    private void saveToStack() {
        if (playerInventory.player.level().isClientSide) {
            return;
        }
        ItemStack satchel = getSatchelStack();
        if (satchel.isEmpty()) {
            return;
        }
        satchel.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(contents.getItems()));
    }

    private ItemStack getSatchelStack() {
        ItemStack stack = playerInventory.getItem(satchelIndex);
        return stack.getItem() instanceof SatchelItem ? stack : ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return !getSatchelStack().isEmpty();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return copy;
        }

        ItemStack stack = slot.getItem();
        copy = stack.copy();

        if (index < SATCHEL_SLOTS) {
            // Desde la mochila hacia el inventario del jugador
            if (!this.moveItemStackTo(stack, SATCHEL_SLOTS, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, 0, SATCHEL_SLOTS, false)) {
            // Desde el inventario del jugador hacia la mochila
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return copy;
    }
}
