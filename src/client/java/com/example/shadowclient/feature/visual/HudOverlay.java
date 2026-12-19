package com.example.shadowclient.feature.visual;

import com.example.shadowclient.ShadowClient;
import com.example.shadowclient.feature.Category;
import com.example.shadowclient.feature.Feature;
import com.example.shadowclient.feature.FeatureManager;
import com.example.shadowclient.feature.setting.BoolSetting;
import com.example.shadowclient.util.Colors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public final class HudOverlay extends Feature {
    private final BoolSetting watermark = add(new BoolSetting("Watermark", true));
    private final BoolSetting list = add(new BoolSetting("Function list", true));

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

    @Override
    public void onHud(GuiGraphics g, Minecraft mc) {
        Font font = mc.font;
        if (watermark.get()) {
            int w = font.width(ShadowClient.NAME);
            g.fill(4, 4, 4 + w + 12, 17, 0xAA101018);
            g.fill(4, 4, 6, 17, Colors.ACCENT);
            g.drawString(font, ShadowClient.NAME, 10, 7, Colors.WHITE, true);
        }
        if (list.get()) {
            if (builtVersion != FeatureManager.version()) {
                rebuild(font);
            }
            int right = g.guiWidth() - 4;
            int y = 4;
            for (int i = 0; i < count; i++) {
                int w = widths[i];
                g.fill(right - w - 8, y, right, y + 11, 0x99101018);
                g.fill(right - 2, y, right, y + 11, Colors.ACCENT);
                g.drawString(font, sorted[i].name, right - w - 5, y + 2, Colors.ACCENT, true);
                y += 11;
            }
        }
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
                widths[n] = font.width(f.name);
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
