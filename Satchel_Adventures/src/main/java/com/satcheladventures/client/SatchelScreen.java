package com.satcheladventures.client;

import com.satcheladventures.SatchelAdventures;
import com.satcheladventures.menu.SatchelMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class SatchelScreen extends AbstractContainerScreen<SatchelMenu> {
    /** Textura de cofre de Minecraft: 3x9 slots, igual que la mochila. Se ve exactamente como el inventario vanilla. */
    private static final ResourceLocation TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");

    public SatchelScreen(SatchelMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 167;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        // Igual que el cofre vanilla de 3 filas: la parte superior (3 filas) y la del inventario se dibujan por separado
        int topHeight = 3 * 18 + 17;
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, topHeight, 256, 256);
        graphics.blit(TEXTURE, leftPos, topPos + topHeight, 0, 126, imageWidth, imageHeight - topHeight, 256, 256);
    }
}
