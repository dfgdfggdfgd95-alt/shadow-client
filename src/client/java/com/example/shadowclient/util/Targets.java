package com.example.shadowclient.util;

import java.util.List;

import com.example.shadowclient.feature.FeatureManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public final class Targets {
    public static final int MAX = 96;
    public static final Entity[] LIST = new Entity[MAX];
    public static int count;

    private Targets() {
    }

    public static void clear() {
        for (int i = 0; i < count; i++) {
            LIST[i] = null;
        }
        count = 0;
    }

    public static void refresh(Minecraft mc, boolean includeMobs) {
        int previous = count;
        count = 0;
        LocalPlayer self = mc.player;
        if (self != null && mc.level != null) {
            for (Entity e : mc.level.entitiesForRendering()) {
                if (count >= MAX) {
                    break;
                }
                if (e == self || !e.isAlive() || e.isSpectator()) {
                    continue;
                }
                if (e instanceof Player || (includeMobs && e instanceof Mob)) {
                    LIST[count++] = e;
                }
            }
        }
        for (int i = count; i < previous; i++) {
            LIST[i] = null;
        }
    }

    public static boolean matches(Entity e, boolean players, boolean mobs) {
        return (players && e instanceof Player) || (mobs && e instanceof Mob);
    }

    public static boolean isFriend(Entity e) {
        if (!(e instanceof Player)) {
            return false;
        }
        List<String> friends = FeatureManager.friends();
        String name = e.getName().getString();
        for (String friend : friends) {
            if (name.equalsIgnoreCase(friend)) {
                return true;
            }
        }
        return false;
    }

    public static boolean combatValid(Entity e, boolean players, boolean mobs) {
        if (e == null || !e.isAlive() || e.isSpectator() || !matches(e, players, mobs)) {
            return false;
        }
        if (e instanceof Player p && p.isCreative()) {
            return false;
        }
        return !isFriend(e);
    }
}
