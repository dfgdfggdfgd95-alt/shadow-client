package com.example.shadowclient.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import com.example.shadowclient.ShadowClient;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.network.chat.Component;

public final class Translations {
    private static final JsonObject UKRAINIAN = loadUkrainian();
    private static boolean useUkrainian;

    private Translations() {
    }

    public static String get(String key) {
        String translationKey = "shadowclient." + key;
        if (useUkrainian && UKRAINIAN.has(translationKey)) {
            return UKRAINIAN.get(translationKey).getAsString();
        }
        return Component.translatable(translationKey).getString();
    }

    public static void setUkrainian(boolean enabled) {
        useUkrainian = enabled;
    }

    private static JsonObject loadUkrainian() {
        try (InputStream stream = Translations.class.getResourceAsStream(
                "/assets/shadowclient/lang/uk_ua.json")) {
            if (stream == null) {
                throw new IOException("Ukrainian translations resource is missing");
            }
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8))
                    .getAsJsonObject();
        } catch (IOException | RuntimeException e) {
            ShadowClient.LOGGER.error("Could not load Ukrainian translations", e);
            return new JsonObject();
        }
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
