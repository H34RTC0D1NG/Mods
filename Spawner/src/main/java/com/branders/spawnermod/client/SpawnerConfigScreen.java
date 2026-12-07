package com.branders.spawnermod.client;

import com.branders.spawnermod.SpawnerSettings;
import com.branders.spawnermod.network.SetSpawnerPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;

@OnlyIn(Dist.CLIENT)
public class SpawnerConfigScreen extends Screen {
    private final BlockPos pos;
    private int speedIndex;
    private int rangeIndex;

    public SpawnerConfigScreen(BlockPos pos, int speedIndex, int rangeIndex) {
        super(Component.translatable("gui.spawnermod.title"));
        this.pos = pos;
        this.speedIndex = speedIndex;
        this.rangeIndex = rangeIndex;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;

        Button speedButton = Button.builder(speedLabel(), b -> {
            speedIndex = (speedIndex + 1) % SpawnerSettings.SPEEDS.size();
            b.setMessage(speedLabel());
            send();
        }).bounds(cx - 100, cy - 30, 200, 20).build();
        this.addRenderableWidget(speedButton);

        Button rangeButton = Button.builder(rangeLabel(), b -> {
            rangeIndex = (rangeIndex + 1) % SpawnerSettings.RANGES.length;
            b.setMessage(rangeLabel());
            send();
        }).bounds(cx - 100, cy - 6, 200, 20).build();
        this.addRenderableWidget(rangeButton);

        this.addRenderableWidget(Button.builder(Component.translatable("gui.spawnermod.done"), b -> this.onClose())
                .bounds(cx - 100, cy + 30, 200, 20).build());
    }

    private Component speedLabel() {
        String key = SpawnerSettings.SPEEDS.get(speedIndex).key();
        return Component.translatable("gui.spawnermod.speed",
                Component.translatable("gui.spawnermod.speed." + key));
    }

    private Component rangeLabel() {
        return Component.translatable("gui.spawnermod.range", SpawnerSettings.RANGES[rangeIndex]);
    }

    private void send() {
        PacketDistributor.sendToServer(new SetSpawnerPayload(pos, speedIndex, rangeIndex));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 55, 0xFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
