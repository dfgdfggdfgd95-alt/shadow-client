package com.shadowclient;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private static final Path CONFIG = FabricLoader
        .getInstance()
        .getConfigDir()
        .resolve("shadowclient.properties");

    private static boolean hudEnabled = true;

    private Config() {
    }

    public static boolean isHudEnabled() {
        return hudEnabled;
    }

    public static void setHudEnabled(boolean enabled) {
        hudEnabled = enabled;
        save();
    }

    public static void load() {
        if (!Files.exists(CONFIG)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(CONFIG, StandardCharsets.UTF_8)) {
                if (line.startsWith("hudEnabled=")) {
                    hudEnabled = Boolean.parseBoolean(line.substring("hudEnabled=".length()).trim());
                }
            }
        } catch (IOException ignored) {
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG.getParent());
            Files.writeString(
                CONFIG,
                "hudEnabled=" + hudEnabled + System.lineSeparator(),
                StandardCharsets.UTF_8
            );
        } catch (IOException ignored) {
        }
    }
}
