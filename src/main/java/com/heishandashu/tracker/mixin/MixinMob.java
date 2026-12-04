package com.heishandashu.tracker.mixin;

import com.heishandashu.tracker.module.legacy.LegacyTracker;
import com.heishandashu.tracker.module.persistent.PickedMobTracker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Mob.class})
public abstract class MixinMob {
    @Inject(
        method = {"pickUpItem"},
        at = {@At("HEAD")},
        require = 1
    )
    private void tracker$onPickUpItem(ServerLevel level, ItemEntity item, CallbackInfo ci) {
        Mob mob = (Mob)(Object)this;
        LegacyTracker.onDropTakenByMob(item, mob);
        PickedMobTracker.onPickup(mob, level, item);
    }
}
