package com.heishandashu.moreswitches.client.mixin;

import com.heishandashu.moreswitches.fullscreen.FullscreenKeyRule;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public class MixinMinecraftFullscreen {
    @Inject(
        method = {"toggleFullscreen"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void moreswitches$blockFullscreenKey(CallbackInfo cir) {
        if (FullscreenKeyRule.blocksToggle()) {
            cir.cancel();
        }
    }
}
