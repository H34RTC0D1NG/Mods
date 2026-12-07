package com.branders.spawnermod.client;

import com.branders.spawnermod.SpawnerSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientHooks {
    private ClientHooks() {}

    public static void openSpawnerConfig(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        if (!(mc.level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner)) return;

        CompoundTag tag = spawner.saveWithoutMetadata(mc.level.registryAccess());
        int speed = SpawnerSettings.speedIndexOf(tag.getShort("MinSpawnDelay"));
        int range = SpawnerSettings.rangeIndexOf(tag.getShort("RequiredPlayerRange"));
        mc.setScreen(new SpawnerConfigScreen(pos, speed, range));
    }
}
