package com.heishandashu.moreswitches.client.light;

import com.heishandashu.moreswitches.light.HeldLight;
import com.heishandashu.moreswitches.light.LightPreviewRule;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class ClientHeldLight {
    private static final double AIR_OFFSET = 1.5;

    private ClientHeldLight() {
    }

    public static int emission(Minecraft minecraft) {
        return minecraft != null && LightPreviewRule.anyEnabled() ? HeldLight.heldEmission(minecraft.player) : 0;
    }

    public static Vec3 centre(Minecraft minecraft) {
        if (minecraft != null && minecraft.player != null && minecraft.level != null) {
            HitResult hit = minecraft.hitResult;
            if (hit instanceof BlockHitResult blockHit && hit.getType() == Type.BLOCK) {
                BlockPos pos = blockHit.getBlockPos();
                BlockPos target = minecraft.level.getBlockState(pos).canBeReplaced() ? pos : pos.relative(blockHit.getDirection());
                return Vec3.atCenterOf(target);
            } else {
                Vec3 eyes = minecraft.player.getEyePosition();
                Vec3 look = minecraft.player.getViewVector(1.0F).normalize().scale(1.5);
                return eyes.add(look);
            }
        } else {
            return null;
        }
    }

    public static int levelAt(Minecraft minecraft, BlockPos pos, int emission, Vec3 centre) {
        return minecraft != null && minecraft.level != null ? HeldLight.simulatedLevelAt(minecraft.level, pos, emission, centre) : 0;
    }
}
