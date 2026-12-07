package com.artefactos;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Artefactos.MODID);

    public static final Supplier<CreativeModeTab> MAIN = TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + Artefactos.MODID))
                    .icon(() -> new ItemStack(ModItems.ALL.get(ModItems.ALL.size() - 1).get()))
                    .displayItems((params, out) -> {
                        ModItems.ALL.forEach(i -> out.accept(i.get()));
                        out.accept(ModItems.PRIMER_TOMO.get());
                    })
                    .build());
}
