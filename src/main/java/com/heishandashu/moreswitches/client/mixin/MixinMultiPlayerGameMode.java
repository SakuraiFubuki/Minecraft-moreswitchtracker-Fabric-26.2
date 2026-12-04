package com.heishandashu.moreswitches.client.mixin;

import com.heishandashu.moreswitches.client.feature.ClientFeatures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({MultiPlayerGameMode.class})
public class MixinMultiPlayerGameMode {
    @Inject(
        method = {"useItem"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void moreswitches$blockFireworkUse(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (ClientFeatures.blocksItemUse(Minecraft.getInstance(), player, hand)) {
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }

    @Inject(
        method = {"useItemOn"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void moreswitches$blockFireworkPlacement(
        LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (ClientFeatures.blocksItemUse(Minecraft.getInstance(), player, hand)) {
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }
}
