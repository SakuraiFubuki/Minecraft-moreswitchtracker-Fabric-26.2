package com.heishandashu.moreswitches.client.mixin;

import com.heishandashu.moreswitches.client.outline.HighContrastOutline;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({LevelRenderer.class})
public class MixinLevelRendererOutline {
    @ModifyVariable(
        method = {"submitHitOutline(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/state/level/BlockOutlineRenderState;IFZ)V"},
        at = {@At("HEAD")},
        argsOnly = true,
        require = 1
    )
    private int moreswitches$customOutlineColor(int color) {
        return HighContrastOutline.colorFor(color);
    }
}
