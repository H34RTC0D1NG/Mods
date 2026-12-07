package com.branders.spawnermod.event;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

public final class SpawnerBreakHandler {
    private SpawnerBreakHandler() {}

    /**
     * Romper un generador con un pico lo deja caer como bloque de generador,
     * igual que cualquier otro bloque.
     */
    public static void onBlockDrops(BlockDropsEvent event) {
        if (!event.getState().is(Blocks.SPAWNER)) return;
        if (!event.getTool().is(ItemTags.PICKAXES)) return;

        ServerLevel level = event.getLevel();
        BlockPos pos = event.getPos();

        event.getDrops().clear();
        event.getDrops().add(new ItemEntity(level,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                new ItemStack(Items.SPAWNER)));
    }
}
