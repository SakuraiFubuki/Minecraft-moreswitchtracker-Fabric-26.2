package com.heishandashu.moreswitches.client.mixin;

import com.heishandashu.moreswitches.quiet.QuietRules;
import net.minecraft.client.tutorial.Tutorial;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Tutorial.class})
public class MixinTutorial {
    @Inject(
        method = {"start"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void moreswitches$suppressTutorial(CallbackInfo cir) {
        if (QuietRules.suppressTutorial()) {
            cir.cancel();
        }
    }
}
