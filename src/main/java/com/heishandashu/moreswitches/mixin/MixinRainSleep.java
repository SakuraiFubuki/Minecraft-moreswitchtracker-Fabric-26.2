package com.heishandashu.moreswitches.mixin;

import com.heishandashu.moreswitches.sleep.RainSleepRule;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.world.clock.ClockTimeMarkers;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Player.BedSleepingProblem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 雨天也能睡觉。
 *
 * <p>26.2 与 26.3 的 {@code Player.startSleepInBed} 签名不同：26.2 只有 {@code (BlockPos)}，
 * 26.3 扩成 {@code (AbstractBedBlock, BlockState, BedRule, BlockPos)}。这里按 26.2 的单参数形式。
 */
@Mixin({Player.class})
public class MixinRainSleep {
    @Inject(
        method = {"startSleepInBed"},
        at = {@At("HEAD")},
        require = 1
    )
    private void moreswitches$allowRainSleep(BlockPos pos, CallbackInfoReturnable<Either<BedSleepingProblem, Unit>> cir) {
        Player player = (Player)(Object)this;
        if (!player.level().isClientSide()) {
            if (RainSleepRule.allowsSleep(player.level())) {
                long dayTime = player.level().getOverworldClockTime() % 24000L;
                if (dayTime < 12000L) {
                    ServerLevel level = (ServerLevel)player.level();
                    Holder<WorldClock> clock = level.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD);
                    level.clockManager().moveToTimeMarker(clock, ClockTimeMarkers.WAKE_UP_FROM_SLEEP);
                }
            }
        }
    }
}
