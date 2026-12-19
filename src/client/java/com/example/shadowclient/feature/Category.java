package com.example.shadowclient.feature;

import java.util.Locale;

import com.example.shadowclient.util.Translations;

public enum Category {
    COMBAT("Combat"),
    VISUAL("Visual"),
    PERFORMANCE("Performance"),
    CLIENT("Client");

    public final String label;
    private final String translationKey;

    Category(String label) {
        this.label = label;
        translationKey = "category." + label.toLowerCase(Locale.ROOT);
    }

    public String displayLabel() {
        return Translations.get(translationKey);
    }
}
