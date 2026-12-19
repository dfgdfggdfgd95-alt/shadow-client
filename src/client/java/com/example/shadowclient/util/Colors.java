package com.example.shadowclient.util;

public final class Colors {
    public static final int ACCENT = 0xFFA066FF;
    public static final int WHITE = 0xFFFFFFFF;
    public static final int FRIEND = 0xFF55FF55;
    public static final int SHADOW = 0xAA000000;

    private Colors() {
    }

    public static int hsv(float h, float s, float v) {
        float hh = (h - (float) Math.floor(h)) * 6.0F;
        int sector = (int) hh;
        float f = hh - sector;
        float p = v * (1.0F - s);
        float q = v * (1.0F - f * s);
        float t = v * (1.0F - (1.0F - f) * s);
        float r;
        float g;
        float b;
        switch (sector) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return 0xFF000000 | ((int) (r * 255.0F) << 16) | ((int) (g * 255.0F) << 8) | (int) (b * 255.0F);
    }

    public static int health(float fraction) {
        float f = Math.max(0.0F, Math.min(1.0F, fraction));
        float r = f < 0.5F ? 1.0F : 1.0F - (f - 0.5F) * 2.0F;
        float g = f > 0.5F ? 1.0F : f * 2.0F;
        return 0xFF000000 | ((int) (r * 255.0F) << 16) | ((int) (g * 255.0F) << 8);
    }
}
