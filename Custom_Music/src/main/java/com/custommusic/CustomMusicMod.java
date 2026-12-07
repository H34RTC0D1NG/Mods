package com.custommusic;

import com.custommusic.client.ClientMusicEvents;
import com.custommusic.network.ZonePayload;
import com.custommusic.server.ZoneDetector;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(CustomMusicMod.MOD_ID)
public class CustomMusicMod {
    public static final String MOD_ID = "custommusic";

    public CustomMusicMod(IEventBus modBus, Dist dist) {
        modBus.addListener(this::registerPayloads);
        NeoForge.EVENT_BUS.addListener(ZoneDetector::onPlayerTick);

        if (dist.isClient()) {
            NeoForge.EVENT_BUS.addListener(ClientMusicEvents::onPlaySound);
            NeoForge.EVENT_BUS.addListener(ClientMusicEvents::onLoggingIn);
            NeoForge.EVENT_BUS.addListener(ClientMusicEvents::onLoggingOut);
        }
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(
                ZonePayload.TYPE,
                ZonePayload.STREAM_CODEC,
                ZonePayload::handle);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
