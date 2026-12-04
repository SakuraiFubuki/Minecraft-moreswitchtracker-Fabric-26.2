package com.heishandashu.moreswitches.client.mixin;

import com.heishandashu.moreswitches.sound.SoundRules;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundEngine.PlayResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({SoundEngine.class})
public class MixinSoundEngine {
    @Inject(
        method = {"play"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void moreswitches$silence(SoundInstance instance, CallbackInfoReturnable<PlayResult> cir) {
        if (SoundRules.anyEnabled()) {
            if (SoundRules.blocked(instance.getIdentifier().toString())) {
                cir.setReturnValue(PlayResult.NOT_STARTED);
            }
        }
    }
}
