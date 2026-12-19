package com.example.shadowclient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.shadowclient.feature.FeatureManager;
import com.example.shadowclient.util.Projection;
import com.example.shadowclient.util.Targets;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;

public final class ShadowClient implements ClientModInitializer {
    public static final String MOD_ID = "shadowclient";
    public static final String NAME = "Shadow Client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        FeatureManager.init();
        ClientTickEvents.END_CLIENT_TICK.register(ShadowClient::onTick);
        WorldRenderEvents.END_EXTRACTION.register(Projection::capture);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "overlay"), ShadowClient::onHud);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> FeatureManager.shutdown());
        LOGGER.info("{} loaded", NAME);
    }

    private static void onTick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            Targets.clear();
            return;
        }
        if (FeatureManager.needsTargets()) {
            Targets.refresh(mc, FeatureManager.needsMobs());
        } else {
            Targets.clear();
        }
        FeatureManager.tick(mc);
    }

    private static void onHud(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        Projection.guiWidth = graphics.guiWidth();
        Projection.guiHeight = graphics.guiHeight();
        FeatureManager.renderHud(graphics, mc);
    }
}
