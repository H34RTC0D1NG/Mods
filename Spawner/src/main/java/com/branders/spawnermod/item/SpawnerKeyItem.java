package com.branders.spawnermod.item;

import com.branders.spawnermod.client.ClientHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class SpawnerKeyItem extends Item {
    public SpawnerKeyItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!level.getBlockState(pos).is(Blocks.SPAWNER)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            ClientHooks.openSpawnerConfig(pos);
        }
        return InteractionResult.SUCCESS;
    }
}
