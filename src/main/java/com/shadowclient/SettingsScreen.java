package com.shadowclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class SettingsScreen extends Screen {
    private static final int PANEL = 0xF0181822;
    private static final int BORDER = 0xFF8B5CF6;
    private static final int WHITE = 0xFFF5F3FF;

    public SettingsScreen() {
        super(Component.literal("SHADOW CLIENT Settings"));
    }

    @Override
    protected void init() {
        int panelWidth = 240;
        int panelHeight = 150;
        int x = (this.width - panelWidth) / 2;
        int y = (this.height - panelHeight) / 2;

        this.addRenderableWidget(Button.builder(
            Component.literal("HUD: " + (Config.isHudEnabled() ? "ON" : "OFF")),
            button -> {
                Config.setHudEnabled(!Config.isHudEnabled());
                button.setMessage(Component.literal(
                    "HUD: " + (Config.isHudEnabled() ? "ON" : "OFF")
                ));
            }
        ).bounds(x + 40, y + 58, panelWidth - 80, 20).build());

        this.addRenderableWidget(Button.builder(
            Component.literal("Close"),
            button -> Minecraft.getInstance().setScreen(null)
        ).bounds(x + 40, y + 104, panelWidth - 80, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        int panelWidth = 240;
        int panelHeight = 150;
        int x = (this.width - panelWidth) / 2;
        int y = (this.height - panelHeight) / 2;

        graphics.fill(x, y, x + panelWidth, y + panelHeight, PANEL);
        graphics.fill(x, y, x + panelWidth, y + 2, BORDER);
        graphics.drawCenteredString(
            this.font,
            "SHADOW CLIENT",
            this.width / 2,
            y + 18,
            0xFFB56DFF
        );
        graphics.drawCenteredString(
            this.font,
            "Lightweight HUD settings",
            this.width / 2,
            y + 35,
            WHITE
        );

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(null);
    }
}
