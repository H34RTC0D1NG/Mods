package com.artefactos;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import net.minecraft.client.renderer.MultiBufferSource;

import java.util.ArrayList;
import java.util.List;

/**
 * Tooltip con el estilo: descripcion, "Informacion del objeto", "Efecto", "Uso",
 * estrellas de rareza abajo a la izquierda e icono del artefacto abajo a la derecha.
 * El titulo (nombre coloreado) lo pone el propio juego encima de este componente.
 */
public class ArtifactClientTooltip implements ClientTooltipComponent {
    private static final int W = 184;
    private static final int LINE = 12;   // alto de cada linea (mas aire)
    private static final int GAP = 9;     // espacio entre secciones
    private static final int INDENT = 12; // sangria tras el conector

    private static final String[] STAR = {
            "...X...", "..XXX..", "XXXXXXX", ".XXXXX.", "..XXX..", ".XX.XX.", ".X...X."};
    private static final String[] BANG = {
            ".........", ".........", "....X....", "....X....", "....X....", "....X....", ".........", "....X....", "........."};

    private record Line(int x, int y, FormattedCharSequence text) { }

    private final ArtifactTooltip data;
    private final ItemStack stack;
    private final List<Line> lines = new ArrayList<>();
    private final List<Integer> headerYs = new ArrayList<>();
    private int starsY;
    private final int height;

    public ArtifactClientTooltip(ArtifactTooltip data) {
        this.data = data;
        this.stack = new ItemStack(data.item());
        Font font = Minecraft.getInstance().font;
        String id = data.type().id;
        int y = 6;

        // descripcion (lore)
        for (FormattedCharSequence l : font.split(
                Component.translatable("lore." + Artefactos.MODID + "." + id).withStyle(ChatFormatting.GRAY), W)) {
            lines.add(new Line(0, y, l));
            y += LINE;
        }
        y += GAP;

        // Informacion del objeto -> rareza
        y = header(font, y, "gui." + Artefactos.MODID + ".info");
        lines.add(new Line(0, y, grayText("└")));
        MutableComponent rarity = Component.translatable("gui." + Artefactos.MODID + ".rarity")
                .withStyle(ChatFormatting.GRAY).append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(data.tier().displayName().copy().withStyle(s -> s.withColor(data.tier().color)));
        lines.add(new Line(INDENT, y, rarity.getVisualOrderText()));
        y += LINE;
        QuestId quest = QuestId.forType(data.type());
        if (quest != null) {   // objetos con mision: Activo / Inactivo (Corrompido)
            boolean done = ClientQuestState.done(quest);
            lines.add(new Line(0, y, grayText("└")));
            String stateKey = done ? "active" : (quest == QuestId.CORONA || quest == QuestId.BESTIA ? "corrupted" : "inactive");
            MutableComponent state = Component.translatable("gui." + Artefactos.MODID + ".state")
                    .withStyle(ChatFormatting.GRAY).append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                    .append(Component.translatable("gui." + Artefactos.MODID + "." + stateKey)
                            .withStyle(done ? ChatFormatting.GREEN : ChatFormatting.RED));
            lines.add(new Line(INDENT, y, state.getVisualOrderText()));
            y += LINE;
            if (!done) {
                for (FormattedCharSequence l : font.split(Component.translatable("gui." + Artefactos.MODID + ".need_quest",
                        Component.translatable("quest." + Artefactos.MODID + "." + quest.id + ".title"))
                        .withStyle(ChatFormatting.GOLD), W - INDENT)) {
                    lines.add(new Line(INDENT, y, l));
                    y += LINE;
                }
            }
        }
        y += GAP;

        // Efecto
        y = header(font, y, "gui." + Artefactos.MODID + ".effect");
        y = branch(font, y, Component.translatable("tooltip." + Artefactos.MODID + "." + id,
                data.type().tooltipArgs(data.tier())).withStyle(ChatFormatting.WHITE));
        y += GAP;

        // Uso
        y = header(font, y, "gui." + Artefactos.MODID + ".usage");
        y = branch(font, y, Component.translatable("gui." + Artefactos.MODID + ".equip").withStyle(ChatFormatting.GRAY));
        y += GAP + 2;

        starsY = y;
        y += 16 + 4;
        height = y;
    }

    private static FormattedCharSequence grayText(String s) {
        return Component.literal(s).withStyle(ChatFormatting.DARK_GRAY).getVisualOrderText();
    }

    private int header(Font font, int y, String key) {
        headerYs.add(y);
        lines.add(new Line(14, y, Component.translatable(key).withStyle(ChatFormatting.WHITE).getVisualOrderText()));
        return y + LINE;
    }

    /** Lineas con el conector "└" en la primera y sangria en las siguientes. */
    private int branch(Font font, int y, Component text) {
        boolean first = true;
        for (FormattedCharSequence l : font.split(text, W - INDENT)) {
            if (first) lines.add(new Line(0, y, grayText("└")));
            lines.add(new Line(INDENT, y, l));
            first = false;
            y += LINE;
        }
        return y;
    }

    @Override
    public int getHeight() { return height; }

    @Override
    public int getWidth(Font font) { return W; }

    @Override
    public void renderText(Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource buffer) {
        for (Line l : lines) {
            font.drawInBatch(l.text(), x + l.x(), y + l.y(), 0xFFFFFFFF, true, matrix, buffer,
                    Font.DisplayMode.NORMAL, 0, 15728880);
        }
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics g) {
        int tier = 0xFF000000 | data.tier().color;
        // iconos "!" de cada seccion
        for (int hy : headerYs) {
            g.fill(x, y + hy - 1, x + 9, y + hy + 8, tier);
            pixels(g, x, y + hy - 1, BANG, 0xFF14091F);
        }
        // estrellas: tantas como el indice de rareza + 1 (de 7)
        int filled = data.tier().ordinal() + 1;
        for (int i = 0; i < 7; i++) {
            pixels(g, x + i * 9, y + starsY + 4, STAR, i < filled ? tier : 0xFF4A4458);
        }
        // icono del artefacto abajo a la derecha
        g.renderFakeItem(stack, x + W - 16, y + starsY);
    }

    private static void pixels(GuiGraphics g, int x, int y, String[] pattern, int color) {
        for (int r = 0; r < pattern.length; r++)
            for (int c = 0; c < pattern[r].length(); c++)
                if (pattern[r].charAt(c) == 'X') g.fill(x + c, y + r, x + c + 1, y + r + 1, color);
    }
}
