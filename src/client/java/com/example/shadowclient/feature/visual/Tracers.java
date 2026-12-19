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
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public final class Tracers extends Feature {
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", false));
    private final NumberSetting range = add(new NumberSetting("Range", 96.0, 16.0, 256.0, 8.0));
    private final BoolSetting fromCrosshair = add(new BoolSetting("From crosshair", false));
    private final NumberSetting hue = add(new NumberSetting("Hue", 190.0, 0.0, 360.0, 5.0));

    public Tracers() {
        super("Tracers", "Lines pointing to every target", Category.VISUAL, -1);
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
        float pt = Projection.partialTick;
        double maxRangeSq = range.get() * range.get();
        float startX = Projection.guiWidth / 2.0F;
        float startY = fromCrosshair.get() ? Projection.guiHeight / 2.0F : Projection.guiHeight;
        int color = (Colors.hsv((float) (hue.get() / 360.0), 0.8F, 1.0F) & 0x00FFFFFF) | 0xCC000000;
        for (int i = 0; i < Targets.count; i++) {
            Entity e = Targets.LIST[i];
            if (e == null || e.isRemoved() || !Targets.matches(e, players.get(), mobs.get())
                    || e.distanceToSqr(self) > maxRangeSq) {
                continue;
            }
            double x = Mth.lerp(pt, e.xOld, e.getX());
            double y = Mth.lerp(pt, e.yOld, e.getY());
            double z = Mth.lerp(pt, e.zOld, e.getZ());
            if (Projection.project(x, y + e.getBbHeight() * 0.5, z)) {
                Draw.line(g, startX, startY, Projection.outX, Projection.outY, color);
            }
        }
    }
}
