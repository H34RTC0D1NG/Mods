package com.artefactos;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Codigo solo de cliente (se invoca unicamente con level.isClientSide). */
public class ClientHooks {
    public static void openStory() {
        List<Component> pages = new ArrayList<>();
        for (int i = 1; i <= 4; i++) pages.add(Component.translatable("story." + Artefactos.MODID + ".primer_tomo." + i));
        Minecraft.getInstance().setScreen(new BookViewScreen(new BookViewScreen.BookAccess(pages)));
    }
}
