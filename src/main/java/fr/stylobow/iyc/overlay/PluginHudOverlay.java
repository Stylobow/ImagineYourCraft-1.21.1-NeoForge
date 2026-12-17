package fr.stylobow.iyc.overlay;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;

import java.util.Collections;
import java.util.List;

public class PluginHudOverlay implements LayeredDraw.Layer {

    private static volatile boolean visible = false;
    private static volatile List<String> leftLines = Collections.emptyList();
    private static volatile List<String> centerLines = Collections.emptyList();
    private static volatile List<String> rightLines = Collections.emptyList();
    private static volatile int backgroundColor = 0xC0000000;

    public static void show(List<String> left, List<String> center, List<String> right, int bgColor) {
        leftLines = left != null ? List.copyOf(left) : Collections.emptyList();
        centerLines = center != null ? List.copyOf(center) : Collections.emptyList();
        rightLines = right != null ? List.copyOf(right) : Collections.emptyList();
        backgroundColor = bgColor;
        visible = true;
    }

    public static void hide() {
        visible = false;
        leftLines = Collections.emptyList();
        centerLines = Collections.emptyList();
        rightLines = Collections.emptyList();
    }

    @Override
    public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        if (!visible) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null) return;

        List<String> left = leftLines;
        List<String> center = centerLines;
        List<String> right = rightLines;

        int maxLines = Math.max(left.size(), Math.max(center.size(), right.size()));
        if (maxLines == 0) return;

        Font font = mc.font;
        int lineHeight = 11;
        int paddingY = 3;
        int barHeight = Math.max(25, maxLines * lineHeight + paddingY * 2 - 2);
        int screenWidth = guiGraphics.guiWidth();

        guiGraphics.fill(0, 0, screenWidth, barHeight, backgroundColor);

        for (int i = 0; i < left.size(); i++) {
            String text = left.get(i);
            if (text != null && !text.isEmpty()) {
                guiGraphics.drawString(font, text, 10, paddingY + i * lineHeight, 0xFFFFFF, true);
            }
        }

        for (int i = 0; i < center.size(); i++) {
            String text = center.get(i);
            if (text != null && !text.isEmpty()) {
                int w = font.width(text);
                guiGraphics.drawString(font, text, (screenWidth - w) / 2, paddingY + i * lineHeight, 0xFFFFFF, true);
            }
        }

        for (int i = 0; i < right.size(); i++) {
            String text = right.get(i);
            if (text != null && !text.isEmpty()) {
                int w = font.width(text);
                guiGraphics.drawString(font, text, screenWidth - 5 - w, paddingY + i * lineHeight, 0xFFFFFF, true);
            }
        }
    }
}
