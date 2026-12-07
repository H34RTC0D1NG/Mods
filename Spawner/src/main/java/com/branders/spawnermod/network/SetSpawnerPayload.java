package com.branders.spawnermod.network;

import com.branders.spawnermod.SpawnerMod;
import com.branders.spawnermod.SpawnerSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cliente -> servidor: pide cambiar velocidad (índice) y rango (índice) de un generador. */
public record SetSpawnerPayload(BlockPos pos, int speedIndex, int rangeIndex) implements CustomPacketPayload {
    public static final Type<SetSpawnerPayload> TYPE =
            new Type<>(SpawnerMod.id("set_spawner"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetSpawnerPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SetSpawnerPayload::pos,
            ByteBufCodecs.VAR_INT, SetSpawnerPayload::speedIndex,
            ByteBufCodecs.VAR_INT, SetSpawnerPayload::rangeIndex,
            SetSpawnerPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetSpawnerPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                SpawnerSettings.apply(player, payload);
            }
        });
    }
}
