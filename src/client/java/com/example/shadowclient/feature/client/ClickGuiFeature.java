package com.example.shadowclient.feature.client;

import org.lwjgl.glfw.GLFW;

import com.example.shadowclient.feature.Category;
import com.example.shadowclient.feature.Feature;
import com.example.shadowclient.gui.ClickGuiScreen;

import net.minecraft.client.Minecraft;

public final class ClickGuiFeature extends Feature {
    public ClickGuiFeature() {
        super("ClickGUI", "Opens the Shadow Client menu", Category.CLIENT, GLFW.GLFW_KEY_RIGHT_SHIFT);
    }

    @Override
    public void setEnabled(boolean on) {
        if (on) {
            toggleMenu();
        }
    }

    @Override
    public void onBindPressed() {
        toggleMenu();
    }

    @Override
    public void setKey(int newKey) {
        super.setKey(newKey < 0 ? defaultKey() : newKey);
    }

    @Override
    public boolean listed() {
        return false;
    }

    @Override
    public boolean persistsEnabled() {
        return false;
    }

    public static void toggleMenu() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof ClickGuiScreen) {
            mc.setScreen(null);
        } else if (mc.screen == null && mc.player != null) {
            mc.setScreen(new ClickGuiScreen());
        }
    }
}
