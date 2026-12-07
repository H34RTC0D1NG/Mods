package com.custommusic.network;

import com.custommusic.CustomMusicMod;
import com.custommusic.client.ClientMusic;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> cliente: la zona actual del jugador (nombre de la carpeta en Music/). */
public record ZonePayload(String zone) implements CustomPacketPayload {
    public static final Type<ZonePayload> TYPE = new Type<>(CustomMusicMod.id("zone"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ZonePayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.STRING_UTF8, ZonePayload::zone, ZonePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ZonePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientMusic.setZone(payload.zone()));
    }
}
