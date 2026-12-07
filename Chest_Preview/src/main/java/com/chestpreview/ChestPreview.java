package com.chestpreview;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(ChestPreview.MODID)
public class ChestPreview {
    public static final String MODID = "chestpreview";

    public ChestPreview(IEventBus modEventBus) {
        // La parte de cliente (tooltips) se registra en ChestPreviewClient.
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
