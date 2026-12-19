package com.shadowclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class ShadowClient implements ClientModInitializer {
    public static final String MOD_ID = "shadowclient";
    public static final String MOD_NAME = "SHADOW CLIENT";
    public static final String MOD_VERSION = "1.0.0";

    private static final KeyMapping.Category CATEGORY =
        KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        Config.load();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.shadowclient.open",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            CATEGORY
        ));

        Identifier hudId = Identifier.fromNamespaceAndPath(MOD_ID, "hud");
        HudElementRegistry.addLast(hudId, (graphics, deltaTracker) ->
            HudRenderer.render(graphics)
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openMenuKey == null) {
                return;
            }
            while (openMenuKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new SettingsScreen());
                }
            }
        });
    }
}
