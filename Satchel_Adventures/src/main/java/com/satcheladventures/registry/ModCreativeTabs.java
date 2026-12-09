package com.satcheladventures.registry;

import com.satcheladventures.SatchelAdventures;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SatchelAdventures.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SATCHEL_TAB =
            TABS.register("satchel_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + SatchelAdventures.MODID))
                    .icon(() -> ModItems.SATCHELS.get(DyeColor.BROWN).get().getDefaultInstance())
                    .displayItems((params, output) ->
                            ModItems.ITEMS.getEntries().forEach(entry -> output.accept(entry.get())))
                    .build());

    private ModCreativeTabs() {
    }
}
