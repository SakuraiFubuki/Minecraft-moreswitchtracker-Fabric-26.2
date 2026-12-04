package com.heishandashu.tracker.mixin;

import com.heishandashu.tracker.module.legacy.LegacyTracker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ItemEntity.class})
public abstract class MixinItemEntity {
    @Inject(
        method = {"hurtServer"},
        at = {@At("HEAD")},
        require = 0
    )
    private void tracker$onHurtServer(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LegacyTracker.onDropDamaged((ItemEntity)(Object)this, source);
    }

    @Inject(
        method = {"playerTouch"},
        at = {@At("HEAD")},
        require = 0
    )
    private void tracker$onPlayerTouch(Player player, CallbackInfo ci) {
        LegacyTracker.onDropTakenByPlayer((ItemEntity)(Object)this, player);
    }

    @Inject(
        method = {"tryToMerge"},
        at = {@At("RETURN")},
        require = 0
    )
    private void tracker$onTryToMerge(ItemEntity other, CallbackInfo ci) {
        LegacyTracker.onMergeResolved((ItemEntity)(Object)this, other);
    }
}
