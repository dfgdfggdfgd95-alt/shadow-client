package com.example.shadowclient.feature.setting;

import java.util.Locale;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public final class NumberSetting extends Setting {
    public final double min;
    public final double max;
    public final double step;
    private double value;
    private String text;

    public NumberSetting(String name, double defaultValue, double min, double max, double step) {
        super(name);
        this.min = min;
        this.max = max;
        this.step = step;
        set(defaultValue);
    }

    public double get() {
        return value;
    }

    public float getF() {
        return (float) value;
    }

    public int getI() {
        return (int) Math.round(value);
    }

    public void set(double newValue) {
        double v = Math.max(min, Math.min(max, newValue));
        if (step > 0.0) {
            v = min + Math.round((v - min) / step) * step;
            v = Math.max(min, Math.min(max, v));
        }
        value = v;
        text = step >= 1.0 ? Long.toString(Math.round(v)) : String.format(Locale.ROOT, "%.2f", v);
    }

    public void setFromFraction(double fraction) {
        set(min + (max - min) * Math.max(0.0, Math.min(1.0, fraction)));
    }

    public double fraction() {
        return (value - min) / (max - min);
    }

    public String text() {
        return text;
    }

    @Override
    public void write(JsonObject out) {
        out.addProperty(name, value);
    }

    @Override
    public void read(JsonObject in) {
        JsonElement element = in.get(name);
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            set(element.getAsDouble());
        }
    }
}
