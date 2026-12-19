package com.example.shadowclient.feature.performance;

import com.example.shadowclient.feature.Category;
import com.example.shadowclient.feature.Feature;
import com.example.shadowclient.feature.setting.BoolSetting;
import com.example.shadowclient.feature.setting.NumberSetting;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.server.level.ParticleStatus;

public final class FpsBoost extends Feature {
    private final BoolSetting clouds = add(new BoolSetting("Clouds off", true));
    private final BoolSetting limitDistance = add(new BoolSetting("Limit render distance", true));
    private final NumberSetting distance = add(new NumberSetting("Distance (chunks)", 8.0, 2.0, 16.0, 1.0));
    private final BoolSetting noFade = add(new BoolSetting("No chunk fade-in", true));
    private final BoolSetting reduceParticles = add(new BoolSetting("Reduce particles", true));

    private boolean applied;
    private CloudStatus savedClouds;
    private ParticleStatus savedParticles;
    private int savedDistance;
    private double savedFade;

    public FpsBoost() {
        super("FPS Boost", "Lighter video settings while enabled", Category.PERFORMANCE, -1);
    }

    @Override
    protected void onEnable() {
        apply(Minecraft.getInstance());
    }

    @Override
    protected void onDisable() {
        restore(Minecraft.getInstance());
    }

    @Override
    protected void onShutdown() {
        restore(Minecraft.getInstance());
    }

    @Override
    public void onSettingChanged() {
        Minecraft mc = Minecraft.getInstance();
        restore(mc);
        if (isEnabled()) {
            apply(mc);
        }
    }

    private void apply(Minecraft mc) {
        if (applied || mc.options == null) {
            return;
        }
        Options options = mc.options;
        savedClouds = options.cloudStatus().get();
        savedParticles = options.particles().get();
        savedDistance = options.renderDistance().get();
        savedFade = options.chunkSectionFadeInTime().get();
        applied = true;
        if (clouds.get()) {
            options.cloudStatus().set(CloudStatus.OFF);
        }
        if (reduceParticles.get()) {
            options.particles().set(ParticleStatus.MINIMAL);
        }
        if (limitDistance.get() && savedDistance > distance.getI()) {
            options.renderDistance().set(distance.getI());
        }
        if (noFade.get()) {
            options.chunkSectionFadeInTime().set(0.0D);
        }
    }

    private void restore(Minecraft mc) {
        if (!applied || mc.options == null) {
            return;
        }
        Options options = mc.options;
        options.cloudStatus().set(savedClouds);
        options.particles().set(savedParticles);
        options.renderDistance().set(savedDistance);
        options.chunkSectionFadeInTime().set(savedFade);
        applied = false;
    }
}
