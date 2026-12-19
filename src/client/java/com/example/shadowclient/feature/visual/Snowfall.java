package com.example.shadowclient.feature.visual;

import java.util.Random;

import com.example.shadowclient.feature.Category;
import com.example.shadowclient.feature.Feature;
import com.example.shadowclient.feature.setting.BoolSetting;
import com.example.shadowclient.feature.setting.NumberSetting;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;

public final class Snowfall extends Feature {
    private final NumberSetting density = add(new NumberSetting("Snow density", 4.0, 1.0, 12.0, 1.0));
    private final BoolSetting groundFlurries = add(new BoolSetting("Ground snow", true));
    private final Random random = new Random();

    public Snowfall() {
        super("Snowfall", "Client-side snow and near-ground flurries", Category.VISUAL, -1);
        enableByDefault();
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            return;
        }

        int flakes = density.getI();
        for (int i = 0; i < flakes; i++) {
            double x = mc.player.getX() + random.nextDouble() * 18.0 - 9.0;
            double z = mc.player.getZ() + random.nextDouble() * 18.0 - 9.0;
            double y = mc.player.getY() + 5.0 + random.nextDouble() * 8.0;
            mc.level.addParticle(ParticleTypes.SNOWFLAKE, x, y, z,
                    random.nextDouble() * 0.02 - 0.01, -0.02 - random.nextDouble() * 0.02,
                    random.nextDouble() * 0.02 - 0.01);

            if (groundFlurries.get() && i % 3 == 0) {
                int blockX = Mth.floor(x);
                int blockZ = Mth.floor(z);
                int groundY = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, blockX, blockZ);
                if (groundY <= mc.player.getY() + 3.0 && groundY >= mc.player.getY() - 12.0) {
                    mc.level.addParticle(ParticleTypes.SNOWFLAKE, x, groundY + 0.05, z,
                            random.nextDouble() * 0.008 - 0.004, 0.005,
                            random.nextDouble() * 0.008 - 0.004);
                }
            }
        }
    }
}
