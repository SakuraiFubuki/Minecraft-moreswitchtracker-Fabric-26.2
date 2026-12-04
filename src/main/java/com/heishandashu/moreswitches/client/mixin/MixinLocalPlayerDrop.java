package com.heishandashu.moreswitches.client.mixin;

import com.heishandashu.moreswitches.drop.DropKeyRule;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 屏蔽 Q 丢物品。
 *
 * <p>26.3 把丢物品的逻辑搬进了 {@code MultiPlayerGameMode.dropItem(LocalPlayer, boolean)}；
 * 26.2 里它仍在 {@code LocalPlayer.drop(boolean)}（26.2 的 Minecraft 仍调用该方法，已核对）。
 * 因此这里改为拦 LocalPlayer.drop，并用返回值 false 表示“没丢成”。
 */
@Mixin({LocalPlayer.class})
public class MixinLocalPlayerDrop {
    @Inject(
        method = {"drop"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void moreswitches$blockDrop(boolean all, CallbackInfoReturnable<Boolean> cir) {
        if (DropKeyRule.blocksDrop()) {
            cir.setReturnValue(false);
        }
    }
}
