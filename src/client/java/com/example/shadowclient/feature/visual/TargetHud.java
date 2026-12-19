package com.example.shadowclient.feature.visual;

import com.example.shadowclient.feature.Category;
import com.example.shadowclient.feature.Feature;
import com.example.shadowclient.feature.setting.NumberSetting;
import com.example.shadowclient.util.Colors;
import com.example.shadowclient.util.Targets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

public final class TargetHud extends Feature {
    private final NumberSetting range = add(new NumberSetting("Range", 8.0, 2.0, 32.0, 1.0));
    private Entity shown;
    private float shownHealth = -1.0F;
    private String label = "";

    public TargetHud() {
        super("TargetHUD", "Name and health of your target", Category.VISUAL, -1);
    }

    @Override
    public boolean needsTargets() {
        return true;
    }

    @Override
    public void onHud(GuiGraphics g, Minecraft mc) {
        LocalPlayer self = mc.player;
        if (self == null) {
            return;
        }
        LivingEntity target = pick(mc, self);
        if (target == null) {
            return;
        }
        Font font = mc.font;
        float hp = target.getHealth();
        float max = Math.max(1.0F, target.getMaxHealth());
        if (shown != target || shownHealth != hp) {
            shown = target;
            shownHealth = hp;
            label = target.getName().getString() + "  " + Math.round(hp) + " / " + Math.round(max);
        }
        int width = Math.max(110, font.width(label) + 12);
        int x = Mth.floor(g.guiWidth() / 2.0F) + 14;
        int y = Mth.floor(g.guiHeight() / 2.0F) + 14;
        float fraction = Mth.clamp(hp / max, 0.0F, 1.0F);
        g.fill(x, y, x + width, y + 26, 0xAA101018);
        g.fill(x, y, x + 2, y + 26, Colors.ACCENT);
        g.drawString(font, label, x + 7, y + 4, Colors.WHITE, true);
        g.fill(x + 7, y + 16, x + width - 6, y + 21, 0xFF2A2A36);
        g.fill(x + 7, y + 16, x + 7 + (int) ((width - 13) * fraction), y + 21, Colors.health(fraction));
    }

    private LivingEntity pick(Minecraft mc, LocalPlayer self) {
        if (mc.hitResult instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity living
                && Targets.matches(living, true, false)) {
            return living;
        }
        double best = range.get() * range.get();
        LivingEntity result = null;
        for (int i = 0; i < Targets.count; i++) {
            Entity e = Targets.LIST[i];
            if (e instanceof LivingEntity living && Targets.matches(e, true, false)) {
                double d = e.distanceToSqr(self);
                if (d < best) {
                    best = d;
                    result = living;
                }
            }
        }
        return result;
    }
}
