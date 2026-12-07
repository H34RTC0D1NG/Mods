package com.artefactos;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * flags: bits 0-4 = mision hecha (por ordinal), bits 5-9 = mision activa (objeto presente),
 * bit 10 = warden, 11 = raid brujas, 12 = raid bestia, 13 = primer tomo encontrado.
 */
public record QuestSyncPayload(int flags, int mansions, int villages, int witches, int pillagers)
        implements CustomPacketPayload {
    public static final Type<QuestSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Artefactos.MODID, "quest_sync"));
    public static final StreamCodec<ByteBuf, QuestSyncPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, QuestSyncPayload::flags,
            ByteBufCodecs.VAR_INT, QuestSyncPayload::mansions,
            ByteBufCodecs.VAR_INT, QuestSyncPayload::villages,
            ByteBufCodecs.VAR_INT, QuestSyncPayload::witches,
            ByteBufCodecs.VAR_INT, QuestSyncPayload::pillagers,
            QuestSyncPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
