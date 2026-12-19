package com.example.shadowclient.feature.setting;

import com.example.shadowclient.util.Translations;
import com.google.gson.JsonObject;

public abstract class Setting {
    public final String name;
    private final String translationKey;

    protected Setting(String name) {
        this.name = name;
        translationKey = "setting." + Translations.key(name);
    }

    public final String displayName() {
        return Translations.get(translationKey);
    }

    public abstract void write(JsonObject out);

    public abstract void read(JsonObject in);
}
