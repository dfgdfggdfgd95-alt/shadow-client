package com.example.shadowclient.feature;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.example.shadowclient.ShadowClient;
import com.example.shadowclient.feature.client.ClickGuiFeature;
import com.example.shadowclient.feature.combat.AimAssist;
import com.example.shadowclient.feature.combat.TriggerBot;
import com.example.shadowclient.feature.performance.FpsBoost;
import com.example.shadowclient.feature.visual.Esp;
import com.example.shadowclient.feature.visual.Fullbright;
import com.example.shadowclient.feature.visual.HudOverlay;
import com.example.shadowclient.feature.visual.Snowfall;
import com.example.shadowclient.feature.visual.TargetHud;
import com.example.shadowclient.feature.visual.Tracers;
import com.example.shadowclient.util.Targets;
import com.example.shadowclient.util.Translations;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class FeatureManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<String> FRIENDS = new ArrayList<>();

    private static Feature[] features = new Feature[0];
    private static Feature[] bound = new Feature[0];
    private static boolean[] boundDown = new boolean[0];
    private static boolean started;
    private static int version;

    private FeatureManager() {
    }

    public static void init() {
        List<Feature> list = new ArrayList<>();
        list.add(new AimAssist());
        list.add(new TriggerBot());
        list.add(new Tracers());
        list.add(new Esp());
        list.add(new Fullbright());
        list.add(new TargetHud());
        list.add(new HudOverlay());
        list.add(new Snowfall());
        list.add(new FpsBoost());
        list.add(new ClickGuiFeature());
        features = list.toArray(new Feature[0]);
        load();
        for (Feature feature : features) {
            if (feature instanceof HudOverlay hud) {
                Translations.setUkrainian(hud.useUkrainianLanguage());
            }
        }
        rebuildBinds();
    }

    public static Feature[] all() {
        return features;
    }

    public static List<String> friends() {
        return FRIENDS;
    }

    public static int version() {
        return version;
    }

    static void bump() {
        version++;
    }

    public static boolean needsTargets() {
        for (Feature f : features) {
            if (f.isEnabled() && f.needsTargets()) {
                return true;
            }
        }
        return false;
    }

    public static boolean needsMobs() {
        for (Feature f : features) {
            if (f.isEnabled() && f.needsMobs()) {
                return true;
            }
        }
        return false;
    }

    public static void tick(Minecraft mc) {
        if (!started) {
            started = true;
            for (Feature f : features) {
                f.startIfEnabled();
            }
        }
        pollBinds(mc);
        Targets.clearCombatAimTarget();
        for (Feature f : features) {
            if (f.isEnabled()) {
                f.onTick(mc);
            }
        }
    }

    public static void renderHud(GuiGraphics graphics, Minecraft mc) {
        for (Feature f : features) {
            if (f.isEnabled()) {
                f.onHud(graphics, mc);
            }
        }
    }

    public static void shutdown() {
        save();
        for (Feature f : features) {
            f.stop();
        }
    }

    public static void rebuildBinds() {
        int n = 0;
        for (Feature f : features) {
            if (f.key() >= 0) {
                n++;
            }
        }
        bound = new Feature[n];
        boundDown = new boolean[n];
        int i = 0;
        for (Feature f : features) {
            if (f.key() >= 0) {
                bound[i++] = f;
            }
        }
    }

    private static void pollBinds(Minecraft mc) {
        boolean inScreen = mc.screen != null;
        for (int i = 0; i < bound.length; i++) {
            boolean down = InputConstants.isKeyDown(mc.getWindow(), bound[i].key());
            if (down && !boundDown[i] && !inScreen) {
                bound[i].onBindPressed();
            }
            boundDown[i] = down;
        }
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("shadowclient.json");
    }

    public static void save() {
        JsonObject root = new JsonObject();
        JsonObject featuresJson = new JsonObject();
        for (Feature f : features) {
            JsonObject o = new JsonObject();
            f.writeTo(o);
            featuresJson.add(f.name, o);
        }
        root.add("features", featuresJson);
        JsonArray friends = new JsonArray();
        for (String name : FRIENDS) {
            friends.add(name);
        }
        root.add("friends", friends);

        Path file = file();
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(root, writer);
            }
        } catch (IOException e) {
            ShadowClient.LOGGER.warn("Could not write {}", file, e);
        }
    }

    private static void load() {
        Path file = file();
        if (!Files.isRegularFile(file)) {
            save();
            return;
        }
        try (Reader reader = Files.newBufferedReader(file)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            JsonElement featuresElement = root.get("features");
            if (featuresElement != null && featuresElement.isJsonObject()) {
                JsonObject featuresJson = featuresElement.getAsJsonObject();
                for (Feature f : features) {
                    JsonElement e = featuresJson.get(f.name);
                    if (e != null && e.isJsonObject()) {
                        f.readFrom(e.getAsJsonObject());
                    }
                }
            }
            JsonElement friendsElement = root.get("friends");
            if (friendsElement != null && friendsElement.isJsonArray()) {
                FRIENDS.clear();
                for (JsonElement e : friendsElement.getAsJsonArray()) {
                    if (e.isJsonPrimitive()) {
                        FRIENDS.add(e.getAsString());
                    }
                }
            }
        } catch (IOException | RuntimeException e) {
            ShadowClient.LOGGER.warn("Could not read {}, using defaults", file, e);
        }
    }
}
