package com.custommusic.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

@OnlyIn(Dist.CLIENT)
public final class ClientMusicEvents {
    private ClientMusicEvents() {}

    public static void onPlaySound(PlaySoundEvent event) {
        if (ClientMusic.shouldSilence(event.getSound())) {
            event.setSound(null);
        }
    }

    public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        ClientMusic.init();
    }

    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientMusic.reset();
    }
}
