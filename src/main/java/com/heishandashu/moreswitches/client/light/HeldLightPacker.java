package com.heishandashu.moreswitches.client.light;

import com.heishandashu.moreswitches.client.feature.MovingLightModule;
import com.heishandashu.moreswitches.light.LightPreviewRule;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;

public final class HeldLightPacker {
    private HeldLightPacker() {
    }

    public static int apply(int packed, BlockPos pos) {
        MovingLightModule.noteSampled();
        if (!LightPreviewRule.movingLightEnabled()) {
            return packed;
        } else {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level == null) {
                return packed;
            } else {
                int emission = ClientHeldLight.emission(minecraft);
                if (emission <= 0) {
                    return packed;
                } else {
                    Vec3 centre = ClientHeldLight.centre(minecraft);
                    int simulated = ClientHeldLight.levelAt(minecraft, pos, emission, centre);
                    if (simulated > 0 && simulated > LightCoordsUtil.block(packed)) {
                        MovingLightModule.noteBakedMesh();
                        return LightCoordsUtil.withBlock(packed, simulated);
                    } else {
                        return packed;
                    }
                }
            }
        }
    }
}
