package com.example.shadowclient.feature.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public final class BoolSetting extends Setting {
    private boolean value;

    public BoolSetting(String name, boolean defaultValue) {
        super(name);
        value = defaultValue;
    }

    public boolean get() {
        return value;
    }

    public void set(boolean value) {
        this.value = value;
    }

    public void toggle() {
        value = !value;
    }

    @Override
    public void write(JsonObject out) {
        out.addProperty(name, value);
    }

    @Override
    public void read(JsonObject in) {
        JsonElement element = in.get(name);
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isBoolean()) {
            value = element.getAsBoolean();
        }
    }
}
