package com.example.shadowclient.feature;

public enum Category {
    COMBAT("Combat"),
    VISUAL("Visual"),
    PERFORMANCE("Performance"),
    CLIENT("Client");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
