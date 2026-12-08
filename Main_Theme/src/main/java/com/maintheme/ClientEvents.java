package com.maintheme;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = MainTheme.MODID, value = Dist.CLIENT)
public class ClientEvents {

    private static final LogoRenderer LOGO = new LogoRenderer(false);
    private static long suppressEnterUntil = 0L;
    private static int tickCount = 0;

    // ---- Fondo del menu principal (imagen / gif / video) ----
    @SubscribeEvent
    public static void onTitleRender(ScreenEvent.Render.Post event) {
        Screen screen = event.getScreen();
        if (!(screen instanceof TitleScreen)) return;

        if (BackgroundManager.render(event.getGuiGraphics(), screen.width, screen.height)) {
            // Redibujamos logo y botones por encima del fondo propio
            LOGO.renderLogo(event.getGuiGraphics(), screen.width, 1.0F);
            for (GuiEventListener child : screen.children()) {
                if (child instanceof Renderable r) {
                    r.render(event.getGuiGraphics(), event.getMouseX(), event.getMouseY(), event.getPartialTick());
                }
            }
        }
    }

    // ---- Musica propia en el menu ----
    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean menu = mc.level == null && !(mc.screen instanceof WinScreen);

        if (menu) {
            boolean started = MusicPlayer.ensurePlaying();
            // Mientras suena la musica propia, silenciamos la de vanilla
            if (MusicPlayer.isPlaying() && (started || ++tickCount % 20 == 0)) {
                mc.getMusicManager().stopPlaying();
            }
        } else {
            MusicPlayer.stop();
        }
        BackgroundManager.tick();
    }

    // ---- Crear / Eliminar (clic en botones) ----
    @SubscribeEvent
    public static void onMouseClick(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getButton() != 0) return;
        Screen screen = event.getScreen();

        if (screen instanceof CreateWorldScreen
                && clickedButton(screen, event.getMouseX(), event.getMouseY(), "selectWorld.create")) {
            suppressEnterUntil = System.currentTimeMillis() + 15_000L; // crear tambien entra al mundo
            MediaFolders.ensure();
            SfxPlayer.playRandom("Crear");

        } else if (screen instanceof ConfirmScreen
                && hasKey(screen.getTitle(), "selectWorld.deleteQuestion")
                && clickedButton(screen, event.getMouseX(), event.getMouseY(), "selectWorld.deleteButton")) {
            SfxPlayer.playRandom("Eliminar");
        }
    }

    // ---- Entrar al mundo ----
    @SubscribeEvent
    public static void onJoinWorld(ClientPlayerNetworkEvent.LoggingIn event) {
        MediaFolders.ensure();
        BackgroundManager.close();
        if (System.currentTimeMillis() < suppressEnterUntil) return;
        SfxPlayer.playRandom("Entrar");
    }

    private static boolean hasKey(Component c, String key) {
        return c.getContents() instanceof TranslatableContents t && t.getKey().equals(key);
    }

    private static boolean clickedButton(Screen screen, double mx, double my, String key) {
        for (GuiEventListener child : screen.children()) {
            if (child instanceof AbstractWidget w && w.active && w.visible
                    && w.isMouseOver(mx, my) && hasKey(w.getMessage(), key)) {
                return true;
            }
        }
        return false;
    }
}
