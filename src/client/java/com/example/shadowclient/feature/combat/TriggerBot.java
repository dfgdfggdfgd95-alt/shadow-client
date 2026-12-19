package com.example.shadowclient.feature.combat;

import com.example.shadowclient.feature.Category;
import com.example.shadowclient.feature.Feature;
import com.example.shadowclient.feature.setting.BoolSetting;
import com.example.shadowclient.feature.setting.NumberSetting;
import com.example.shadowclient.util.Targets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;

public final class TriggerBot extends Feature {
    private final NumberSetting range = add(new NumberSetting("Attack range", 3.0, 1.0, 5.0, 0.1));
    private final NumberSetting cooldown = add(new NumberSetting("Cooldown", 0.95, 0.0, 1.0, 0.01));
    private final BoolSetting skipWhileUsing = add(new BoolSetting("Skip while using item", true));
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", false));

    public TriggerBot() {
        super("TriggerBot", "Hits automatically when your crosshair is on a target", Category.COMBAT, -1);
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
        if (player == null || mc.level == null || mc.gameMode == null || mc.screen != null || !player.isAlive()) {
            return;
        }
        if (skipWhileUsing.get() && player.isUsingItem()) {
            return;
        }
        Entity target = Targets.combatTargetOnLook(mc, range.get(), players.get(), mobs.get());
        if (target == null || player.getAttackStrengthScale(0.0F) < cooldown.getF()) {
            return;
        }
        mc.gameMode.attack(player, target);
        player.swing(InteractionHand.MAIN_HAND);
    }
}
