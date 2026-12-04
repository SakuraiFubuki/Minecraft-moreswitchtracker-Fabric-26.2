package com.heishandashu.tracker.mixin;

import com.heishandashu.tracker.module.lag.LagProfiler;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
    targets = {"net.minecraft.world.level.chunk.LevelChunk$BoundTickingBlockEntity"}
)
public abstract class MixinBoundTickingBlockEntity {
    @Shadow
    @Final
    private BlockEntity blockEntity;

    @Inject(
        method = {"tick"},
        at = {@At("HEAD")},
        require = 1
    )
    private void tracker$lagBlockEntityStart(CallbackInfo ci) {
        LagProfiler.blockEntityStart();
    }

    @Inject(
        method = {"tick"},
        at = {@At("RETURN")},
        require = 1
    )
    private void tracker$lagBlockEntityEnd(CallbackInfo ci) {
        LagProfiler.blockEntityEnd((TickingBlockEntity)this, this.blockEntity.getLevel());
    }
}
