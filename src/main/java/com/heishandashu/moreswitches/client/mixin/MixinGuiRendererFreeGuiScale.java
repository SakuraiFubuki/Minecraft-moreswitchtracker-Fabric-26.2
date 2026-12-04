package com.heishandashu.moreswitches.client.mixin;

import com.heishandashu.moreswitches.client.gui.FreeGuiScale;
import com.mojang.blaze3d.systems.RenderPass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.state.WindowRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GuiRenderer.class})
public class MixinGuiRendererFreeGuiScale {
    @ModifyArg(
        method = {"draw"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/Projection;setupOrtho(FFFFZ)V"
        )},
        index = 2
    )
    private float moreswitches$projectionWidth(float original) {
        return !FreeGuiScale.active() ? original : Minecraft.getInstance().getWindow().getWidth() / FreeGuiScale.scale();
    }

    @ModifyArg(
        method = {"draw"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/Projection;setupOrtho(FFFFZ)V"
        )},
        index = 3
    )
    private float moreswitches$projectionHeight(float original) {
        return !FreeGuiScale.active() ? original : Minecraft.getInstance().getWindow().getHeight() / FreeGuiScale.scale();
    }

    @Inject(
        method = {"enableScissor"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void moreswitches$fractionalScissor(ScreenRectangle rectangle, RenderPass renderPass, CallbackInfo cir) {
        if (FreeGuiScale.active()) {
            WindowRenderState window = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState;
            double scale = FreeGuiScale.scale();
            double left = rectangle.left() * scale;
            double top = rectangle.top() * scale;
            double right = Math.min(rectangle.right() * scale, (double)window.width);
            double bottom = Math.min(rectangle.bottom() * scale, (double)window.height);
            renderPass.enableScissor((int)left, window.height - (int)bottom, Math.max(0, (int)(right - left)), Math.max(0, (int)(bottom - top)));
            cir.cancel();
        }
    }
}
