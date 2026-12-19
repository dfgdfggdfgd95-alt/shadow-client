package com.example.shadowclient.feature.visual;

import com.example.shadowclient.ShadowClient;
import com.example.shadowclient.feature.Category;
import com.example.shadowclient.feature.Feature;
import com.example.shadowclient.feature.FeatureManager;
import com.example.shadowclient.feature.setting.BoolSetting;
import com.example.shadowclient.util.Colors;
import com.example.shadowclient.util.Translations;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;

public final class HudOverlay extends Feature {
    private final BoolSetting watermark = add(new BoolSetting("Watermark", true));
    private final BoolSetting list = add(new BoolSetting("Function list", true));
    private final BoolSetting coordinates = add(new BoolSetting("Coordinates", true));
    private final BoolSetting fpsCounter = add(new BoolSetting("FPS counter", true));
    private final BoolSetting background = add(new BoolSetting("HUD background", true));
    private final BoolSetting keystrokes = add(new BoolSetting("Keystrokes", true));
    private final BoolSetting ukrainianLanguage = add(new BoolSetting("Ukrainian language", true));

    private Feature[] sorted = new Feature[0];
    private int[] widths = new int[0];
    private int count;
    private int builtVersion = -1;

    public HudOverlay() {
        super("HUD", "Watermark and the list of enabled functions", Category.VISUAL, -1);
        enableByDefault();
    }

    @Override
    public boolean listed() {
        return false;
    }

    public boolean useUkrainianLanguage() {
        return ukrainianLanguage.get();
    }

    @Override
    public void onSettingChanged() {
        Translations.setUkrainian(ukrainianLanguage.get());
    }

    @Override
    public void onHud(GuiGraphics g, Minecraft mc) {
        Font font = mc.font;
        int infoY = 4;
        if (watermark.get()) {
            int w = font.width(ShadowClient.NAME);
            int right = 4 + w + 12;
            if (background.get()) {
                g.fill(4, 4, right, 17, 0xAA101018);
                g.fill(4, 4, 6, 17, Translations.pulse(Colors.ACCENT, 175, 255, 0.0));
                int shimmerX = 4 + (int) ((System.currentTimeMillis() / 18L) % (w + 8));
                g.fill(shimmerX, 4, Math.min(shimmerX + 2, right), 17, 0x30FFFFFF);
            }
            g.drawString(font, ShadowClient.NAME, background.get() ? 10 : 4, 7, Colors.WHITE, true);
            infoY = 20;
        }
        if (coordinates.get()) {
            BlockPos pos = mc.player.blockPosition();
            drawInfo(g, font, Translations.get("hud.coordinates"),
                    pos.getX() + ", " + pos.getY() + ", " + pos.getZ(), infoY);
            infoY += 13;
        }
        if (fpsCounter.get()) {
            drawInfo(g, font, Translations.get("hud.fps"), Integer.toString(mc.getFps()), infoY);
        }
        if (keystrokes.get()) {
            int x = 4;
            int y = g.guiHeight() - 42;
            drawKey(g, font, "W", mc.options.keyUp.isDown(), x + 17, y);
            drawKey(g, font, "A", mc.options.keyLeft.isDown(), x, y + 14);
            drawKey(g, font, "S", mc.options.keyDown.isDown(), x + 17, y + 14);
            drawKey(g, font, "D", mc.options.keyRight.isDown(), x + 34, y + 14);
            drawKey(g, font, "J", mc.options.keyAttack.isDown(), x + 56, y);
            drawKey(g, font, "K", mc.options.keyUse.isDown(), x + 56, y + 14);
        }
        if (list.get()) {
            if (builtVersion != FeatureManager.version()) {
                rebuild(font);
            }
            int right = g.guiWidth() - 4;
            int y = 4;
            for (int i = 0; i < count; i++) {
                int w = font.width(sorted[i].displayName());
                if (background.get()) {
                    g.fill(right - w - 8, y, right, y + 11, 0x99101018);
                    g.fill(right - 2, y, right, y + 11,
                            Translations.pulse(Colors.ACCENT, 150, 255, i * 0.35));
                }
                g.drawString(font, sorted[i].displayName(), right - w - 5, y + 2, Colors.ACCENT, true);
                y += 11;
            }
        }
    }

    private void drawInfo(GuiGraphics g, Font font, String label, String value, int y) {
        String text = label + ": " + value;
        if (background.get()) {
            g.fill(4, y, 4 + font.width(text) + 10, y + 12, 0x99101018);
            g.fill(4, y, 5, y + 12, Colors.ACCENT);
        }
        g.drawString(font, text, background.get() ? 8 : 4, y + 2, Colors.WHITE, true);
    }

    private void drawKey(GuiGraphics g, Font font, String label, boolean pressed, int x, int y) {
        int fill = pressed ? 0xCC6D45B8 : 0xAA101018;
        g.fill(x, y, x + 15, y + 12, fill);
        if (!pressed && background.get()) {
            g.fill(x, y + 11, x + 15, y + 12, 0x99505060);
        }
        int textColor = pressed ? Colors.WHITE : 0xFFB8B8C8;
        g.drawString(font, label, x + (15 - font.width(label)) / 2, y + 2, textColor, true);
    }

    private void rebuild(Font font) {
        Feature[] all = FeatureManager.all();
        if (sorted.length < all.length) {
            sorted = new Feature[all.length];
            widths = new int[all.length];
        }
        int n = 0;
        for (Feature f : all) {
            if (f.isEnabled() && f.listed()) {
                sorted[n] = f;
                widths[n] = font.width(f.displayName());
                n++;
            }
        }
        for (int i = 1; i < n; i++) {
            Feature f = sorted[i];
            int w = widths[i];
            int j = i - 1;
            while (j >= 0 && widths[j] < w) {
                sorted[j + 1] = sorted[j];
                widths[j + 1] = widths[j];
                j--;
            }
            sorted[j + 1] = f;
            widths[j + 1] = w;
        }
        count = n;
        builtVersion = FeatureManager.version();
    }
}
