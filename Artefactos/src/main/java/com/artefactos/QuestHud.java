package com.artefactos;

import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;

/** HUD de mision (arriba a la izquierda) con el mismo estilo que el tooltip de los artefactos. */
public class QuestHud implements LayeredDraw.Layer {
    private static final int W = 190, LINE = 12, GAP = 9, INDENT = 12;
    private static final float NUM_OFFSET = 0.3f; // desplazamiento extra a la derecha de los numeros (px, admite decimales)
    private static final String[] BANG = {
            ".........", ".........", "....X....", "....X....", "....X....", "....X....", ".........", "....X....", "........."};

    @Override
    public void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        Font f = mc.font;
        int y = 6;
        for (QuestId q : QuestId.values()) {
            if (!ClientQuestState.active(q)) continue;
            switch (q) {
                case BERSERKER -> y = panel(g, f, y, q, new String[]{"mansions", "warden"},
                        new int[]{ClientQuestState.mansions, ClientQuestState.warden() ? 1 : 0}, new int[]{3, 1});
                case CORONA -> y = panel(g, f, y, q, new String[]{"raids"},
                        new int[]{ClientQuestState.villages}, new int[]{2});
                case BRUJAS -> y = panel(g, f, y, q, new String[]{"witches", "raid"},
                        new int[]{ClientQuestState.witches, ClientQuestState.brujasRaid() ? 1 : 0}, new int[]{20, 1});
                case BESTIA -> y = panel(g, f, y, q, new String[]{"pillagers", "raid"},
                        new int[]{ClientQuestState.pillagers, ClientQuestState.bestiaRaid() ? 1 : 0}, new int[]{20, 1});
                case TOMO -> y = panel(g, f, y, q, new String[]{"tome"},
                        new int[]{ClientQuestState.tomoFound() ? 1 : 0}, new int[]{1});
            }
        }
        banner(g, f, mc);
    }

    private int panel(GuiGraphics g, Font f, int y, QuestId q, String[] keys, int[] cur, int[] goal) {
        int x = 6, color = 0xFF000000 | q.color;
        int h = 6 + LINE + GAP + LINE + keys.length * LINE + 8;
        g.fill(x, y, x + W, y + h, 0xF0120A1C);
        g.fill(x, y, x + W, y + 1, color); g.fill(x, y + h - 1, x + W, y + h, color);
        g.fill(x, y, x + 1, y + h, color); g.fill(x + W - 1, y, x + W, y + h, color);

        int tx = x + 8, ty = y + 6;
        Component title = Component.translatable("quest." + Artefactos.MODID + ".header").append(": ")
                .append(Component.translatable("quest." + Artefactos.MODID + "." + q.id + ".title"))
                .withStyle(s -> s.withColor(q.color));
        g.drawString(f, title, tx, ty, 0xFFFFFFFF);
        ty += LINE + GAP;
        // cabecera con icono "!"
        g.fill(tx, ty - 1, tx + 9, ty + 8, color);
        for (int r = 0; r < BANG.length; r++)
            for (int c = 0; c < BANG[r].length(); c++)
                if (BANG[r].charAt(c) == 'X') g.fill(tx + c, ty - 1 + r, tx + c + 1, ty + r, 0xFF14091F);
        g.drawString(f, Component.translatable("quest." + Artefactos.MODID + ".objectives"), tx + 14, ty, 0xFFFFFFFF);
        ty += LINE;
        for (int i = 0; i < keys.length; i++) {
            boolean full = cur[i] >= goal[i];
            g.drawString(f, "└", tx, ty, 0xFF555555);
            Component label = Component.translatable("quest." + Artefactos.MODID + "." + q.id + "." + keys[i])
                    .withStyle(ChatFormatting.GRAY).append(Component.literal(":").withStyle(ChatFormatting.GRAY));
            g.drawString(f, label, tx + INDENT, ty, 0xFFFFFFFF);
            // los numeros van separados, con un desplazamiento fino (decimal) a la derecha
            Component nums = Component.literal(Math.min(cur[i], goal[i]) + "/" + goal[i])
                    .withStyle(full ? ChatFormatting.GREEN : ChatFormatting.WHITE);
            g.pose().pushPose();
            g.pose().translate(NUM_OFFSET, 0, 0);   // desplazamiento fraccionario via matriz (drawString solo admite enteros)
            g.drawString(f, nums, tx + INDENT + f.width(label) + 4, ty, 0xFFFFFFFF);
            g.pose().popPose();
            ty += LINE;
        }
        return y + h + 4;
    }

    /** "Mision completada" en medio de la pantalla durante 5 segundos. */
    private void banner(GuiGraphics g, Font f, Minecraft mc) {
        if (ClientQuestState.completeQuest < 0) return;
        long t = System.currentTimeMillis() - ClientQuestState.completeStartMs;
        if (t > 5000) { ClientQuestState.completeQuest = -1; return; }
        int alpha = t > 4000 ? (int) (255 * (5000 - t) / 1000.0) : 255;
        if (alpha < 8) return;
        QuestId q = QuestId.values()[ClientQuestState.completeQuest];
        int cx = g.guiWidth() / 2, cy = g.guiHeight() / 3;
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().scale(2.5f, 2.5f, 1f);
        g.drawCenteredString(f, Component.translatable("quest." + Artefactos.MODID + ".completed"), 0, 0,
                (alpha << 24) | q.color);
        g.pose().popPose();
        g.drawCenteredString(f, Component.translatable("quest." + Artefactos.MODID + "." + q.id + ".title"),
                cx, cy + 28, (alpha << 24) | 0xFFFFFF);
    }
}
