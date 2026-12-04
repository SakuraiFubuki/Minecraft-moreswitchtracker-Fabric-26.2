package com.heishandashu.moreswitches.client.attackrange;

import com.heishandashu.moreswitches.config.ModSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.AttackRange;

public final class AttackRangeHighlight {
    public static final double SAFETY_MARGIN = 0.05;

    private AttackRangeHighlight() {
    }

    public static boolean shouldGlow(Entity entity) {
        return !ModSettings.get().attackRangeHighlight() ? false : canReach(entity);
    }

    private static boolean canReach(Entity entity) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null) {
            return false;
        } else if (!(entity instanceof Mob) || !(entity instanceof Enemy)) {
            return false;
        } else if (entity != player && !entity.isRemoved() && entity.isAlive()) {
            if (entity.level() != minecraft.level) {
                return false;
            } else if (!player.isSpectator() && player.isAlive()) {
                ItemStack weapon = player.getMainHandItem();
                if (!isMeleeWeapon(weapon)) {
                    return false;
                } else {
                    AttackRange range = player.getAttackRangeWith(weapon);
                    double distance = Math.sqrt(entity.getBoundingBox().distanceToSqr(player.getEyePosition()));
                    return distance <= range.effectiveMaxRange(player) - 0.05 && distance >= range.effectiveMinRange(player) + 0.05;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private static boolean isMeleeWeapon(ItemStack stack) {
        return !stack.isEmpty() && stack.has(DataComponents.WEAPON);
    }
}
