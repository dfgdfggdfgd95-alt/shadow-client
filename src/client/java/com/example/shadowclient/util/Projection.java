package com.example.shadowclient.util;

import org.joml.Matrix4f;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;

import net.minecraft.world.phys.Vec3;

public final class Projection {
    private static final float[] VIEW_PROJECTION = new float[16];
    private static final Matrix4f TMP = new Matrix4f();

    public static volatile boolean ready;
    public static double camX;
    public static double camY;
    public static double camZ;
    public static float partialTick;
    public static int guiWidth;
    public static int guiHeight;
    public static float outX;
    public static float outY;
    public static float boxMinX;
    public static float boxMinY;
    public static float boxMaxX;
    public static float boxMaxY;

    private Projection() {
    }

    public static void capture(WorldExtractionContext context) {
        TMP.set(context.cullProjectionMatrix()).mul(context.viewMatrix());
        TMP.get(VIEW_PROJECTION);
        Vec3 cam = context.camera().position();
        camX = cam.x;
        camY = cam.y;
        camZ = cam.z;
        partialTick = context.tickCounter().getGameTimeDeltaPartialTick(true);
        ready = true;
    }

    public static boolean project(double wx, double wy, double wz) {
        double x = wx - camX;
        double y = wy - camY;
        double z = wz - camZ;
        float[] m = VIEW_PROJECTION;
        float w = (float) (m[3] * x + m[7] * y + m[11] * z + m[15]);
        if (w <= 0.05F) {
            return false;
        }
        float cx = (float) (m[0] * x + m[4] * y + m[8] * z + m[12]);
        float cy = (float) (m[1] * x + m[5] * y + m[9] * z + m[13]);
        outX = (cx / w * 0.5F + 0.5F) * guiWidth;
        outY = (0.5F - cy / w * 0.5F) * guiHeight;
        return true;
    }

    public static boolean projectBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        float x1 = Float.MAX_VALUE;
        float y1 = Float.MAX_VALUE;
        float x2 = -Float.MAX_VALUE;
        float y2 = -Float.MAX_VALUE;
        for (int i = 0; i < 8; i++) {
            double wx = (i & 1) == 0 ? minX : maxX;
            double wy = (i & 2) == 0 ? minY : maxY;
            double wz = (i & 4) == 0 ? minZ : maxZ;
            if (!project(wx, wy, wz)) {
                return false;
            }
            x1 = Math.min(x1, outX);
            y1 = Math.min(y1, outY);
            x2 = Math.max(x2, outX);
            y2 = Math.max(y2, outY);
        }
        boxMinX = x1;
        boxMinY = y1;
        boxMaxX = x2;
        boxMaxY = y2;
        return x2 >= 0 && y2 >= 0 && x1 <= guiWidth && y1 <= guiHeight;
    }
}
