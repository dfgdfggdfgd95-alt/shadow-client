package com.example.shadowclient.feature.visual;

import com.example.shadowclient.feature.Category;
import com.example.shadowclient.feature.Feature;
import com.example.shadowclient.feature.setting.BoolSetting;
import com.example.shadowclient.feature.setting.NumberSetting;
import com.example.shadowclient.util.Colors;
import com.example.shadowclient.util.Draw;
import com.example.shadowclient.util.Projection;
import com.example.shadowclient.util.Targets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

public final class Esp extends Feature {
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", false));
    private final NumberSetting range = add(new NumberSetting("Range", 96.0, 16.0, 256.0, 8.0));
    private final BoolSetting health = add(new BoolSetting("Health bar", true));
    private final BoolSetting names = add(new BoolSetting("Names", true));
    private final NumberSetting hue = add(new NumberSetting("Hue", 280.0, 0.0, 360.0, 5.0));

    private final Entity[] owner = new Entity[Targets.MAX];
    private final float[] lastHealth = new float[Targets.MAX];
    private final String[] label = new String[Targets.MAX];
    private final int[] labelWidth = new int[Targets.MAX];
    private final boolean[] friend = new boolean[Targets.MAX];

    public Esp() {
        super("ESP", "2D boxes, health and names through walls", Category.VISUAL, -1);
    }

    @Override
    public boolean needsTargets() {
        return true;
    }

    @Override
    public boolean needsMobs() {
        return mobs.get();
    }

    @Override
    public void onHud(GuiGraphics g, Minecraft mc) {
        LocalPlayer self = mc.player;
        if (!Projection.ready || self == null) {
            return;
        }
        Font font = mc.font;
        float pt = Projection.partialTick;
        double maxRangeSq = range.get() * range.get();
        int baseColor = Colors.hsv((float) (hue.get() / 360.0), 0.85F, 1.0F);
        for (int i = 0; i < Targets.count; i++) {
            Entity e = Targets.LIST[i];
            if (e == null || e.isRemoved() || !Targets.matches(e, players.get(), mobs.get())
                    || e.distanceToSqr(self) > maxRangeSq) {
                continue;
            }
            double dx = Mth.lerp(pt, e.xOld, e.getX()) - e.getX();
            double dy = Mth.lerp(pt, e.yOld, e.getY()) - e.getY();
            double dz = Mth.lerp(pt, e.zOld, e.getZ()) - e.getZ();
            AABB box = e.getBoundingBox();
            if (!Projection.projectBox(box.minX + dx, box.minY + dy, box.minZ + dz,
                    box.maxX + dx, box.maxY + dy, box.maxZ + dz)) {
                continue;
            }
            int x1 = (int) Projection.boxMinX;
            int y1 = (int) Projection.boxMinY;
            int x2 = (int) Projection.boxMaxX;
            int y2 = (int) Projection.boxMaxY;
            if (x2 - x1 < 2 || y2 - y1 < 2) {
                continue;
            }
            refreshSlot(i, e, font);
            int color = friend[i] ? Colors.FRIEND : baseColor;
            Draw.outline(g, x1 - 1, y1 - 1, x2 + 1, y2 + 1, Colors.SHADOW);
            Draw.outline(g, x1, y1, x2, y2, color);
            if (health.get() && e instanceof LivingEntity living) {
                float fraction = Mth.clamp(living.getHealth() / Math.max(1.0F, living.getMaxHealth()), 0.0F, 1.0F);
                int fill = (int) ((y2 - y1) * fraction);
                g.fill(x1 - 5, y1 - 1, x1 - 2, y2 + 1, Colors.SHADOW);
                g.fill(x1 - 4, y2 - fill, x1 - 3, y2, Colors.health(fraction));
            }
            if (names.get()) {
                g.drawString(font, label[i], (x1 + x2) / 2 - labelWidth[i] / 2, y1 - 11, color, true);
            }
        }
    }

    private void refreshSlot(int i, Entity e, Font font) {
        float hp = e instanceof LivingEntity living ? living.getHealth() : 0.0F;
        if (owner[i] != e || lastHealth[i] != hp) {
            owner[i] = e;
            lastHealth[i] = hp;
            label[i] = e.getName().getString() + " " + Math.round(hp);
            labelWidth[i] = font.width(label[i]);
            friend[i] = Targets.isFriend(e);
        }
    }
}
