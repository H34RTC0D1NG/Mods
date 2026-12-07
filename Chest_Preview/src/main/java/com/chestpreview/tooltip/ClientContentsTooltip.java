package com.chestpreview.tooltip;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;

/** Dibuja una cuadrícula de 9 columnas con los ítems del contenedor. */
public class ClientContentsTooltip implements ClientTooltipComponent {
    private static final int COLS = 9;
    private static final int CELL = 18;
    private static final int PAD = 4;

    private final ContentsTooltip data;
    private final int rows;

    public ClientContentsTooltip(ContentsTooltip data) {
        this.data = data;
        this.rows = Math.max(1, (int) Math.ceil(data.items().size() / (double) COLS));
    }

    @Override
    public int getWidth(Font font) {
        return COLS * CELL + PAD * 2;
    }

    @Override
    public int getHeight() {
        return rows * CELL + PAD * 2;
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics g) {
        int left = x + PAD, top = y + PAD;
        for (int i = 0; i < data.items().size(); i++) {
            ItemStack stack = data.items().get(i);
            int cx = left + (i % COLS) * CELL;
            int cy = top + (i / COLS) * CELL;
            g.fill(cx, cy, cx + 16, cy + 16, 0x40000000);
            if (!stack.isEmpty()) {
                g.renderItem(stack, cx, cy);
                g.renderItemDecorations(font, stack, cx, cy);
            }
        }
    }
}
