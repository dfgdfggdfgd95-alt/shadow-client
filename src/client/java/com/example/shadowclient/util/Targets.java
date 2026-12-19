package com.example.shadowclient.util;

import java.util.List;

import com.example.shadowclient.feature.FeatureManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class Targets {
    public static final int MAX = 96;
    public static final Entity[] LIST = new Entity[MAX];
    public static int count;
    private static Entity combatAimTarget;

    private Targets() {
    }

    public static void clear() {
        for (int i = 0; i < count; i++) {
            LIST[i] = null;
        }
        count = 0;
        combatAimTarget = null;
    }

    public static void clearCombatAimTarget() {
        combatAimTarget = null;
    }

    public static void setCombatAimTarget(Entity target) {
        combatAimTarget = target;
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

    public static Entity combatTargetOnLook(Minecraft mc, double range, boolean players, boolean mobs) {
        LocalPlayer self = mc.player;
        if (self == null || mc.level == null) {
            return null;
        }

        Vec3 start = self.getEyePosition();
        Vec3 end = start.add(self.getViewVector(1.0F).scale(range));
        HitResult blockHit = mc.level.clip(new ClipContext(
                start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, self));
        if (blockHit.getType() != HitResult.Type.MISS) {
            end = blockHit.getLocation();
        }

        if (combatAimTarget != null) {
            return rayHits(combatAimTarget, start, end, players, mobs) ? combatAimTarget : null;
        }

        Entity closest = null;
        double closestDistance = start.distanceToSqr(end);
        for (int i = 0; i < count; i++) {
            Entity candidate = LIST[i];
            double distance = rayIntersectionDistance(candidate, start, end, players, mobs);
            if (distance < closestDistance) {
                closest = candidate;
                closestDistance = distance;
            }
        }
        return closest;
    }

    private static boolean rayHits(Entity candidate, Vec3 start, Vec3 end, boolean players, boolean mobs) {
        return rayIntersectionDistance(candidate, start, end, players, mobs) < start.distanceToSqr(end);
    }

    private static double rayIntersectionDistance(Entity candidate, Vec3 start, Vec3 end,
            boolean players, boolean mobs) {
        if (!combatValid(candidate, players, mobs)) {
            return Double.MAX_VALUE;
        }
        var intersection = candidate.getBoundingBox().inflate(0.1).clip(start, end);
        return intersection.isPresent() ? start.distanceToSqr(intersection.get()) : Double.MAX_VALUE;
    }
}
