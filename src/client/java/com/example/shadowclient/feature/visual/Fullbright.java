package com.example.shadowclient.feature.visual;

import com.example.shadowclient.feature.Category;
import com.example.shadowclient.feature.Feature;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class Fullbright extends Feature {
    private boolean added;

    public Fullbright() {
        super("Fullbright", "Everything is fully lit", Category.VISUAL, -1);
    }

    @Override
    public void onTick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        if (player.getEffect(MobEffects.NIGHT_VISION) == null) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false));
            added = true;
        }
    }

    @Override
    protected void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (added && mc.player != null) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
        }
        added = false;
    }
}
