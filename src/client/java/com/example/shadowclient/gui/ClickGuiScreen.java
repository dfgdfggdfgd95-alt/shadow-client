package com.example.shadowclient.gui;

import org.lwjgl.glfw.GLFW;

import com.example.shadowclient.ShadowClient;
import com.example.shadowclient.feature.Category;
import com.example.shadowclient.feature.Feature;
import com.example.shadowclient.feature.FeatureManager;
import com.example.shadowclient.feature.client.ClickGuiFeature;
import com.example.shadowclient.feature.setting.BoolSetting;
import com.example.shadowclient.feature.setting.NumberSetting;
import com.example.shadowclient.feature.setting.Setting;
import com.example.shadowclient.util.Draw;
import com.example.shadowclient.util.Translations;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class ClickGuiScreen extends Screen {
    private static final Category[] CATEGORIES = Category.values();
    private static final int PANEL_W = 144;
    private static final int HEADER_H = 16;
    private static final int ROW_H = 13;
    private static final int GAP = 8;
    private static final int LEFT = 12;
    private static final int TOP = 12;
    private static final int COL_BG = 0xE6101018;
    private static final int COL_HEADER = 0xFF2A1745;
    private static final int COL_ACCENT = 0xFFA066FF;
    private static final int COL_HOVER = 0x28FFFFFF;
    private static final int COL_TEXT = 0xFFE8E8F0;
    private static final int COL_DIM = 0xFF8C8CA0;
    private static final int COL_TRACK = 0xFF23233A;
    private static final int COL_FILL = 0xFF6D45B8;
    private static final int COL_ON = 0xFF55FF88;
    private static final int COL_OFF = 0xFFFF6677;
    private static final int HEADER = 0;
    private static final int FEATURE = 1;
    private static final int BOOL = 2;
    private static final int NUMBER = 3;
    private static final int BIND = 4;

    private static final class Row {
        int type;
        int x;
        int y;
        int h;
        Feature feature;
        Setting setting;
        Category category;
    }

    private final Row[] rows = new Row[192];
    private final int[] panelBottom = new int[CATEGORIES.length];
    private int rowCount;
    private Feature listening;
    private NumberSetting dragging;
    private Feature dragFeature;
    private int dragX1;
    private int dragX2;

    public ClickGuiScreen() {
        super(Component.literal(ShadowClient.NAME));
        for (int i = 0; i < rows.length; i++) {
            rows[i] = new Row();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void addRow(int type, int x, int y, int h, Feature feature, Setting setting, Category category) {
        if (rowCount >= rows.length) {
            return;
        }
        Row r = rows[rowCount++];
        r.type = type;
        r.x = x;
        r.y = y;
        r.h = h;
        r.feature = feature;
        r.setting = setting;
        r.category = category;
    }

    private void layout() {
        rowCount = 0;
        Feature[] all = FeatureManager.all();
        int x = LEFT;
        for (int c = 0; c < CATEGORIES.length; c++) {
            Category category = CATEGORIES[c];
            int y = TOP;
            addRow(HEADER, x, y, HEADER_H, null, null, category);
            y += HEADER_H;
            for (Feature f : all) {
                if (f.category != category) {
                    continue;
                }
                addRow(FEATURE, x, y, ROW_H, f, null, category);
                y += ROW_H;
                if (f.isExpanded()) {
                    for (Setting s : f.settings()) {
                        addRow(s instanceof BoolSetting ? BOOL : NUMBER, x, y, ROW_H, f, s, category);
                        y += ROW_H;
                    }
                    addRow(BIND, x, y, ROW_H, f, null, category);
                    y += ROW_H;
                }
            }
            panelBottom[c] = y + 2;
            x += PANEL_W + GAP;
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        g.fill(0, 0, width, height, 0x77000000);
        layout();
        for (int c = 0; c < CATEGORIES.length; c++) {
            int x = LEFT + c * (PANEL_W + GAP);
            g.fill(x, TOP, x + PANEL_W, panelBottom[c], COL_BG);
            Draw.outline(g, x, TOP, x + PANEL_W, panelBottom[c],
                    Translations.pulse(COL_ACCENT, 30, 90, c * 0.45));
        }
        for (int i = 0; i < rowCount; i++) {
            drawRow(g, font, rows[i], mouseX, mouseY);
        }
        String hint = Translations.get("gui.hint");
        g.drawString(font, hint, (width - font.width(hint)) / 2, height - 14, COL_DIM, true);
    }

    private void drawRow(GuiGraphics g, Font font, Row r, int mx, int my) {
        int x1 = r.x;
        int y1 = r.y;
        int x2 = r.x + PANEL_W;
        int y2 = r.y + r.h;
        boolean hover = mx >= x1 && mx < x2 && my >= y1 && my < y2;
        switch (r.type) {
            case HEADER -> {
                g.fill(x1, y1, x2, y2, COL_HEADER);
                g.fill(x1, y2 - 1, x2, y2, Translations.pulse(COL_ACCENT, 150, 255, r.x * 0.02));
                g.drawString(font, r.category.displayLabel(), x1 + 6, y1 + 4, COL_TEXT, true);
            }
            case FEATURE -> {
                Feature f = r.feature;
                if (hover) {
                    g.fill(x1, y1, x2, y2, COL_HOVER);
                }
                if (f.isEnabled()) {
                    g.fill(x1, y1, x1 + 2, y2, Translations.pulse(COL_ACCENT, 150, 255, r.y * 0.03));
                }
                String featureName = f.displayName();
                g.drawString(font, featureName, x1 + 6, y1 + 3, f.isEnabled() ? COL_ACCENT : COL_TEXT, true);
                String bind = listening == f ? "..." : (f.key() >= 0 ? f.keyLabel() : "");
                if (!bind.isEmpty()) {
                    g.drawString(font, bind, x2 - 6 - font.width(bind), y1 + 3, COL_DIM, false);
                }
            }
            case BOOL -> {
                BoolSetting b = (BoolSetting) r.setting;
                if (hover) {
                    g.fill(x1, y1, x2, y2, COL_HOVER);
                }
                g.drawString(font, b.displayName(), x1 + 10, y1 + 3, COL_TEXT, true);
                String state = Translations.get(b.get() ? "gui.on" : "gui.off");
                g.drawString(font, state, x2 - 6 - font.width(state), y1 + 3, b.get() ? COL_ON : COL_OFF, true);
            }
            case NUMBER -> {
                NumberSetting n = (NumberSetting) r.setting;
                int tx1 = x1 + 4;
                int tx2 = x2 - 4;
                g.fill(tx1, y1 + 1, tx2, y2 - 1, COL_TRACK);
                g.fill(tx1, y1 + 1, tx1 + (int) ((tx2 - tx1) * n.fraction()), y2 - 1, COL_FILL);
                g.drawString(font, n.displayName(), x1 + 8, y1 + 3, COL_TEXT, true);
                g.drawString(font, n.text(), x2 - 8 - font.width(n.text()), y1 + 3, COL_TEXT, true);
            }
            case BIND -> {
                Feature f = r.feature;
                if (hover) {
                    g.fill(x1, y1, x2, y2, COL_HOVER);
                }
                g.drawString(font, Translations.get("gui.keybind"), x1 + 10, y1 + 3, COL_TEXT, true);
                String bind = listening == f ? Translations.get("gui.press_key") : f.keyLabel();
                g.drawString(font, bind, x2 - 6 - font.width(bind), y1 + 3,
                        listening == f ? COL_ACCENT : COL_DIM, true);
            }
            default -> {
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        int button = event.button();
        for (int i = 0; i < rowCount; i++) {
            Row r = rows[i];
            if (mx < r.x || mx >= r.x + PANEL_W || my < r.y || my >= r.y + r.h) {
                continue;
            }
            Feature f = r.feature;
            switch (r.type) {
                case FEATURE -> {
                    listening = null;
                    if (button == 0) {
                        f.toggle();
                        if (f instanceof ClickGuiFeature) {
                            return true;
                        }
                    } else if (button == 1) {
                        f.setExpanded(!f.isExpanded());
                    } else if (button == 2) {
                        listening = f;
                    }
                }
                case BOOL -> {
                    listening = null;
                    if (button == 0) {
                        BoolSetting b = (BoolSetting) r.setting;
                        b.toggle();
                        if (f.isEnabled()) {
                            f.onSettingChanged();
                        }
                    }
                }
                case NUMBER -> {
                    listening = null;
                    if (button == 0) {
                        dragging = (NumberSetting) r.setting;
                        dragFeature = f;
                        dragX1 = r.x + 4;
                        dragX2 = r.x + PANEL_W - 4;
                        applyDrag(mx);
                    }
                }
                case BIND -> listening = button == 0 ? f : null;
                default -> listening = null;
            }
            return true;
        }
        listening = null;
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging != null) {
            applyDrag(event.x());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging != null) {
            if (dragFeature != null && dragFeature.isEnabled()) {
                dragFeature.onSettingChanged();
            }
            dragging = null;
            dragFeature = null;
            return true;
        }
        return super.mouseReleased(event);
    }

    private void applyDrag(double mouseX) {
        dragging.setFromFraction((mouseX - dragX1) / (double) (dragX2 - dragX1));
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (listening != null) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                listening = null;
            } else if (key == GLFW.GLFW_KEY_BACKSPACE || key == GLFW.GLFW_KEY_DELETE) {
                listening.setKey(-1);
                listening = null;
                FeatureManager.rebuildBinds();
            } else {
                listening.setKey(key);
                listening = null;
                FeatureManager.rebuildBinds();
            }
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE || key == menuKey()) {
            Minecraft.getInstance().setScreen(null);
            return true;
        }
        return super.keyPressed(event);
    }

    private static int menuKey() {
        for (Feature f : FeatureManager.all()) {
            if (f instanceof ClickGuiFeature) {
                return f.key();
            }
        }
        return GLFW.GLFW_KEY_RIGHT_SHIFT;
    }

    @Override
    public void removed() {
        FeatureManager.save();
    }
}
