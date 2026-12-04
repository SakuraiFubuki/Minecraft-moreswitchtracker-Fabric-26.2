package com.heishandashu.moreswitches.client.mixin;

import com.heishandashu.moreswitches.quiet.QuietRules;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({CampfireBlock.class})
public class MixinCampfireBlock {
    @Inject(
        method = {"makeParticles"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private static void moreswitches$suppressSmoke(Level level, BlockPos pos, boolean isSignalFire, boolean isCosy, CallbackInfo cir) {
        if (QuietRules.suppressCampfireSmoke()) {
            cir.cancel();
        }
    }
}
