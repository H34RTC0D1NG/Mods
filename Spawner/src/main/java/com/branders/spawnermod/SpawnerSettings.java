package com.branders.spawnermod;

import com.branders.spawnermod.network.SetSpawnerPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.nbt.CompoundTag;

import java.util.List;

/**
 * Opciones que la llave puede cambiar en un generador de mobs.
 * Usa las mismas claves NBT que el generador de Minecraft, así los cambios se guardan solos.
 */
public final class SpawnerSettings {
    private SpawnerSettings() {}

    /** Velocidad: retraso mínimo y máximo (en ticks) entre apariciones. 200/800 es el valor vanilla. */
    public record Speed(String key, int minDelay, int maxDelay) {}

    public static final List<Speed> SPEEDS = List.of(
            new Speed("slow", 800, 1600),
            new Speed("normal", 200, 800),
            new Speed("fast", 100, 400),
            new Speed("very_fast", 20, 100));

    /** Rango de activación en bloques. 16 es el valor vanilla. */
    public static final int[] RANGES = {16, 32, 64, 128};

    public static final int DEFAULT_SPEED_INDEX = 1;
    public static final int DEFAULT_RANGE_INDEX = 0;

    /** Maximum squared distance (blocks) a player may be from the spawner to change it. */
    private static final double MAX_EDIT_DISTANCE_SQ = 8.0 * 8.0;

    public static int speedIndexOf(int minDelay) {
        for (int i = 0; i < SPEEDS.size(); i++) {
            if (SPEEDS.get(i).minDelay() == minDelay) return i;
        }
        return DEFAULT_SPEED_INDEX;
    }

    public static int rangeIndexOf(int range) {
        for (int i = 0; i < RANGES.length; i++) {
            if (RANGES[i] == range) return i;
        }
        return DEFAULT_RANGE_INDEX;
    }

    /** Aplica los valores en el servidor. Solo funciona si el jugador está cerca del generador. */
    public static void apply(ServerPlayer player, SetSpawnerPayload payload) {
        BlockPos pos = payload.pos();
        if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > MAX_EDIT_DISTANCE_SQ) {
            return;
        }
        if (payload.speedIndex() < 0 || payload.speedIndex() >= SPEEDS.size()) return;
        if (payload.rangeIndex() < 0 || payload.rangeIndex() >= RANGES.length) return;

        ServerLevel level = player.serverLevel();
        if (!(level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner)) return;

        Speed speed = SPEEDS.get(payload.speedIndex());
        CompoundTag tag = spawner.saveWithoutMetadata(level.registryAccess());
        tag.putShort("MinSpawnDelay", (short) speed.minDelay());
        tag.putShort("MaxSpawnDelay", (short) speed.maxDelay());
        tag.putShort("RequiredPlayerRange", (short) RANGES[payload.rangeIndex()]);
        spawner.loadWithComponents(tag, level.registryAccess());

        spawner.setChanged();
        BlockState state = level.getBlockState(pos);
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
    }
}
