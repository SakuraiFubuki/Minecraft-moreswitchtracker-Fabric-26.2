package com.heishandashu.moreswitches.client.mixin;

import com.heishandashu.moreswitches.client.attackrange.AttackRangeHighlight;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Minecraft.class})
public class MixinMinecraftEntityOutline {
    @Inject(
        method = {"shouldEntityAppearGlowing"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void moreswitches$attackRangeHighlight(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (AttackRangeHighlight.shouldGlow(entity)) {
            cir.setReturnValue(true);
        }
    }
}
