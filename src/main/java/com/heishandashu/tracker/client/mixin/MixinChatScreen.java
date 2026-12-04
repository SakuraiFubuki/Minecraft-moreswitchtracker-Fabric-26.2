package com.heishandashu.tracker.client.mixin;

import com.heishandashu.tracker.client.module.players.MentionInput;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ChatScreen.class})
public abstract class MixinChatScreen {
    @Inject(
        method = {"extractRenderState"},
        at = {@At("RETURN")},
        require = 1
    )
    private void tracker$drawMentionList(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        MentionInput.draw((Screen)(Object)this, graphics, mouseX, mouseY);
    }

    @Inject(
        method = {"keyPressed"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void tracker$mentionKeys(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (MentionInput.keyPressed((Screen)(Object)this, event)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
        method = {"mouseClicked"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void tracker$mentionClick(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (MentionInput.mouseClicked((Screen)(Object)this, event)) {
            cir.setReturnValue(true);
        }
    }
}
