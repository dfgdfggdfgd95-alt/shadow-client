package com.example.shadowclient.feature;

import java.util.Arrays;

import com.example.shadowclient.feature.setting.Setting;
import com.example.shadowclient.util.Translations;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public abstract class Feature {
    public final String name;
    public final String description;
    public final Category category;
    private final String translationKey;
    private final int defaultKey;
    private Setting[] settings = new Setting[0];
    private boolean enabled;
    private boolean expanded;
    private int key;
    private String keyLabel;

    protected Feature(String name, String description, Category category, int defaultKey) {
        this.name = name;
        this.description = description;
        this.category = category;
        translationKey = "feature." + Translations.key(name);
        this.defaultKey = defaultKey;
        key = defaultKey;
    }

    protected final <T extends Setting> T add(T setting) {
        Setting[] next = Arrays.copyOf(settings, settings.length + 1);
        next[settings.length] = setting;
        settings = next;
        return setting;
    }

    protected final void enableByDefault() {
        enabled = true;
    }

    public final Setting[] settings() {
        return settings;
    }

    public final String displayName() {
        return Translations.get(translationKey);
    }

    public final String displayDescription() {
        return Translations.get(translationKey + ".description");
    }

    public final boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean on) {
        if (on == enabled) {
            return;
        }
        enabled = on;
        FeatureManager.bump();
        if (on) {
            onEnable();
        } else {
            onDisable();
        }
    }

    public final void toggle() {
        setEnabled(!enabled);
    }

    public final boolean isExpanded() {
        return expanded;
    }

    public final void setExpanded(boolean expanded) {
        this.expanded = expanded;
    }

    public final int key() {
        return key;
    }

    public final int defaultKey() {
        return defaultKey;
    }

    public void setKey(int newKey) {
        key = newKey;
        keyLabel = null;
    }

    public final String keyLabel() {
        if (keyLabel == null) {
            keyLabel = key < 0 ? "NONE" : InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString();
        }
        return keyLabel;
    }

    public void onBindPressed() {
        toggle();
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    protected void onShutdown() {
    }

    public void onTick(Minecraft mc) {
    }

    public void onHud(GuiGraphics graphics, Minecraft mc) {
    }

    public void onSettingChanged() {
    }

    public boolean needsTargets() {
        return false;
    }

    public boolean needsMobs() {
        return false;
    }

    public boolean listed() {
        return true;
    }

    public boolean persistsEnabled() {
        return true;
    }

    final void writeTo(JsonObject out) {
        if (persistsEnabled()) {
            out.addProperty("enabled", enabled);
        }
        out.addProperty("key", key);
        JsonObject values = new JsonObject();
        for (Setting setting : settings) {
            setting.write(values);
        }
        out.add("settings", values);
    }

    final void readFrom(JsonObject in) {
        if (persistsEnabled()) {
            JsonElement e = in.get("enabled");
            if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean()) {
                enabled = e.getAsBoolean();
            }
        }
        JsonElement k = in.get("key");
        if (k != null && k.isJsonPrimitive() && k.getAsJsonPrimitive().isNumber()) {
            setKey(k.getAsInt());
        }
        JsonElement s = in.get("settings");
        if (s != null && s.isJsonObject()) {
            JsonObject values = s.getAsJsonObject();
            for (Setting setting : settings) {
                setting.read(values);
            }
        }
    }

    final void startIfEnabled() {
        if (enabled) {
            onEnable();
        }
    }

    final void stop() {
        if (enabled) {
            onShutdown();
        }
    }
}
