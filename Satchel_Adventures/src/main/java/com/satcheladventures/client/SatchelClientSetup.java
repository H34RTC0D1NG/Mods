package com.satcheladventures.client;

import com.satcheladventures.SatchelAdventures;
import com.satcheladventures.registry.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** Solo se carga en el cliente, así el servidor dedicado nunca toca clases de pantalla. */
@EventBusSubscriber(modid = SatchelAdventures.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SatchelClientSetup {
    private SatchelClientSetup() {
    }

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.SATCHEL.get(), SatchelScreen::new);
    }
}
