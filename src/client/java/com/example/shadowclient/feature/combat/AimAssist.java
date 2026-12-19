package com.example.shadowclient.feature.combat;

import com.example.shadowclient.feature.Category;
import com.example.shadowclient.feature.Feature;
import com.example.shadowclient.feature.setting.BoolSetting;
import com.example.shadowclient.feature.setting.NumberSetting;
import com.example.shadowclient.util.Targets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class AimAssist extends Feature {
    private static final double[] FALLBACK_AIM_HEIGHTS = {0.5, 0.25};

    private final NumberSetting range = add(new NumberSetting("Range", 5.0, 1.0, 8.0, 0.1));
    private final NumberSetting fov = add(new NumberSetting("FOV", 100.0, 5.0, 360.0, 5.0));
    private final NumberSetting height = add(new NumberSetting("Height", 0.8, 0.0, 1.0, 0.05));
    private final NumberSetting smoothing = add(new NumberSetting("Smoothing", 0.30, 0.02, 1.0, 0.01));
    private final NumberSetting maxStep = add(new NumberSetting("Max step", 18.0, 1.0, 90.0, 1.0));
    private final BoolSetting lineOfSight = add(new BoolSetting("Line of sight", true));
    private final BoolSetting onlyAttacking = add(new BoolSetting("Only while attacking", false));
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", false));

    private float wantYaw;
    private float wantPitch;

    public AimAssist() {
        super("AimAssist", "Smoothly aims at the target closest to your crosshair", Category.COMBAT, -1);
    }

    @Override
    public boolean needsTargets() {
        return true;
    }

    @Override
    public boolean needsMobs() {
        return mobs.get();
    }

    @Override
    public void onTick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.screen != null || !player.isAlive()) {
            return;
        }
        if ((onlyAttacking.get() && !mc.options.keyAttack.isDown()) || player.isUsingItem()) {
            return;
        }

        Vec3 eye = player.getEyePosition();
        float yaw = player.getYRot();
        float pitch = player.getXRot();
        double halfFov = fov.get() / 2.0;
        double maxRangeSq = range.get() * range.get();
        double aimHeight = height.get();
        Vec3 bestPoint = null;
        Entity bestTarget = null;
        double bestAngle = Double.MAX_VALUE;

        for (int i = 0; i < Targets.count; i++) {
            Entity e = Targets.LIST[i];
            if (!Targets.combatValid(e, players.get(), mobs.get())) {
                continue;
            }
            double dx = e.getX() - eye.x;
            double dy = e.getY() + e.getBbHeight() * aimHeight - eye.y;
            double dz = e.getZ() - eye.z;
            if (dx * dx + dy * dy + dz * dz > maxRangeSq) {
                continue;
            }
            for (int pointIndex = -1; pointIndex < FALLBACK_AIM_HEIGHTS.length; pointIndex++) {
                double targetHeight = pointIndex < 0 ? aimHeight : FALLBACK_AIM_HEIGHTS[pointIndex];
                Vec3 point = new Vec3(e.getX(), e.getY() + e.getBbHeight() * targetHeight, e.getZ());
                if (lineOfSight.get() && !hasLineOfSight(mc, player, eye, point)) {
                    continue;
                }
                rotations(point.x - eye.x, point.y - eye.y, point.z - eye.z);
                double angle = Math.hypot(Mth.wrapDegrees(wantYaw - yaw), wantPitch - pitch);
                if (angle > halfFov || angle >= bestAngle) {
                    continue;
                }
                bestPoint = point;
                bestTarget = e;
                bestAngle = angle;
            }
        }
        if (bestPoint == null) {
            return;
        }

        Targets.setCombatAimTarget(bestTarget);
        rotations(bestPoint.x - eye.x, bestPoint.y - eye.y, bestPoint.z - eye.z);
        float deltaYaw = Mth.wrapDegrees(wantYaw - yaw);
        float deltaPitch = wantPitch - pitch;
        if (Math.abs(deltaYaw) < 0.25F && Math.abs(deltaPitch) < 0.25F) {
            return;
        }
        float factor = smoothing.getF();
        float limit = maxStep.getF();
        float stepYaw = Mth.clamp(deltaYaw * factor, -limit, limit);
        float stepPitch = Mth.clamp(deltaPitch * factor, -limit, limit);
        player.setYRot(yaw + stepYaw);
        player.setXRot(Mth.clamp(pitch + stepPitch, -90.0F, 90.0F));
    }

    private void rotations(double dx, double dy, double dz) {
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        wantYaw = Mth.wrapDegrees((float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0));
        wantPitch = (float) -Math.toDegrees(Math.atan2(dy, horizontal));
    }

    private static boolean hasLineOfSight(Minecraft mc, LocalPlayer player, Vec3 from, Vec3 to) {
        ClipContext context = new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player);
        return mc.level.clip(context).getType() == HitResult.Type.MISS;
    }
}
