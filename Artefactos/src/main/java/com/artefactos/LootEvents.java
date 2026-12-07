package com.artefactos;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.LootTableLoadEvent;

/** El Primer Tomo del Berserker aparece (100%) en cofres de dungeons y de tesoro enterrado. */
@EventBusSubscriber(modid = Artefactos.MODID)
public class LootEvents {
    @SubscribeEvent
    public static void onLootTable(LootTableLoadEvent event) {
        String name = event.getName().toString();
        if (name.equals("minecraft:chests/simple_dungeon") || name.equals("minecraft:chests/buried_treasure")) {
            event.getTable().addPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1.0F))
                    .add(LootItem.lootTableItem(ModItems.PRIMER_TOMO.get()))
                    .build());
        }
    }
}
