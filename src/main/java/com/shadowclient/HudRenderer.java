package com.shadowclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class HudRenderer {
    private static final int PURPLE = 0xFFB56DFF;
    private static final int PANEL = 0xD0181822;
    private static final int BORDER = 0xFF6D3FA8;
    private static final int WHITE = 0xFFF5F3FF;
    private static final int MUTED = 0xFFAAA3B8;

    private HudRenderer() {
    }

    public static void render(GuiGraphics graphics) {
        if (!Config.isHudEnabled()) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.options.hideGui) {
            return;
        }

        int x = 10;
        int y = 10;
        int width = 168;
        int height = 46;

        graphics.fill(x, y, x + width, y + height, PANEL);
        graphics.fill(x, y, x + 2, y + height, BORDER);
        graphics.drawString(client.font, ShadowClient.MOD_NAME, x + 10, y + 9, PURPLE);
        graphics.drawString(
            client.font,
            "Version " + ShadowClient.MOD_VERSION,
            x + 10,
            y + 23,
            MUTED
        );
        graphics.drawString(
            client.font,
            "Right Shift: Settings",
            x + 10,
            y + 34,
            WHITE
        );
    }
}
