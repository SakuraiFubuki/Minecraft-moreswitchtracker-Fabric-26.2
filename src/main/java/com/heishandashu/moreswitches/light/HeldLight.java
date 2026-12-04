package com.heishandashu.moreswitches.light;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class HeldLight {
    private HeldLight() {
    }

    public static int heldEmission(Player player) {
        if (player == null) {
            return 0;
        } else {
            ItemStack held = player.getMainHandItem();
            if (held.isEmpty()) {
                return 0;
            } else {
                BlockState state = Block.byItem(held.getItem()).defaultBlockState();
                return state.getLightEmission();
            }
        }
    }

    public static int simulatedLevelAt(Level level, BlockPos pos, int emission, Vec3 centre) {
        return emission > 0 && centre != null && level != null ? LightPreviewRule.addedLight(emission, centre.distanceTo(Vec3.atCenterOf(pos))) : 0;
    }
}
