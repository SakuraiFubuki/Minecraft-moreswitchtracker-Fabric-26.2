package com.heishandashu.moreswitches.client.mixin;

import com.heishandashu.moreswitches.client.gui.FreeGuiScale;
import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Window.class})
public class MixinWindowFreeGuiScale {
    @Shadow
    private int guiScale;
    @Shadow
    private int guiScaledWidth;
    @Shadow
    private int guiScaledHeight;
    @Shadow
    private int framebufferWidth;
    @Shadow
    private int framebufferHeight;

    @Inject(
        method = {"setGuiScale"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void moreswitches$freeScale(int vanillaScale, CallbackInfo cir) {
        if (FreeGuiScale.active()) {
            float exact = FreeGuiScale.scale();
            this.guiScale = Math.max(1, Math.round(exact));
            this.guiScaledWidth = (int)Math.ceil((double)this.framebufferWidth / exact);
            this.guiScaledHeight = (int)Math.ceil((double)this.framebufferHeight / exact);
            cir.cancel();
        }
    }
}
