package com.heishandashu.tracker.client.mixin;

import com.heishandashu.tracker.client.module.lag.LagSourceTrackingClient;
import com.heishandashu.tracker.client.module.persistent.PersistentMobTrackingClient;
import com.heishandashu.tracker.client.module.players.AtMentionHandler;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPacketListener.class})
public abstract class MixinClientPacketListener {
    @Inject(
        method = {"sendChat"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void tracker$onSendChat(String message, CallbackInfo ci) {
        AtMentionHandler.onChatSent(message);
        if (PersistentMobTrackingClient.onChatSent(message) || LagSourceTrackingClient.onChatSent(message)) {
            ci.cancel();
        }
    }
}
