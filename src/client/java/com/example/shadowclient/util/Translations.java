package com.example.shadowclient.util;

import java.util.Locale;

import net.minecraft.network.chat.Component;

public final class Translations {
    private Translations() {
    }

    public static String get(String key) {
        return Component.translatable("shadowclient." + key).getString();
    }

    public static String key(String value) {
        return value.replaceAll("([a-z0-9])([A-Z])", "$1_$2")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_|_$", "");
    }

    public static int pulse(int color, int minAlpha, int maxAlpha, double phase) {
        double wave = 0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 700.0 + phase);
        int alpha = minAlpha + (int) Math.round((maxAlpha - minAlpha) * wave);
        return (alpha << 24) | (color & 0x00FFFFFF);
    }
}
