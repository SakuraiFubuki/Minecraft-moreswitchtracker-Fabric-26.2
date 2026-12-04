package com.heishandashu.tracker.mixin;

import com.heishandashu.tracker.module.legacy.LegacyTracker;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Entity.class})
public abstract class MixinEntity {
    @Inject(
        method = {"remove"},
        at = {@At("HEAD")},
        require = 0
    )
    private void tracker$onRemove(RemovalReason reason, CallbackInfo ci) {
        if ((Object)this instanceof ItemEntity item) {
            LegacyTracker.onDropRemoved(item, reason);
        }
    }
}
