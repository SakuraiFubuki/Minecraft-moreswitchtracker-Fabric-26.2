package com.heishandashu.moreswitches.client.mixin;

import com.heishandashu.moreswitches.quiet.QuietRules;
import net.minecraft.server.packs.repository.PackCompatibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PackCompatibility.class})
public class MixinPackCompatibility {
    @Inject(
        method = {"isCompatible"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void moreswitches$skipWarning(CallbackInfoReturnable<Boolean> cir) {
        if (QuietRules.skipResourcePackWarning()) {
            cir.setReturnValue(true);
        }
    }
}
