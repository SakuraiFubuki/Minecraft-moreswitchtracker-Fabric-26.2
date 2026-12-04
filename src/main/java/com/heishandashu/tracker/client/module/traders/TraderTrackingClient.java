package com.heishandashu.tracker.client.module.traders;

import com.heishandashu.tracker.client.module.ClientTrackerModule;
import com.heishandashu.tracker.net.TraderNetworking;
import java.util.UUID;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class TraderTrackingClient implements ClientTrackerModule {
    private boolean registered;

    @Override
    public String id() {
        return "wandering_trader_tracking";
    }

    @Override
    public void registerClient() {
        if (!this.registered) {
            this.registered = true;
            ClientPlayNetworking.registerGlobalReceiver(
                TraderNetworking.TraderListPayload.TYPE, (payload, context) -> context.client().execute(() -> TraderState.accept(payload))
            );
            ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> TraderState.tick());
            TraderOverlay.register();
        }
    }

    public static int highlight(String rawUuid) {
        Minecraft minecraft = Minecraft.getInstance();

        UUID uuid;
        try {
            uuid = UUID.fromString(rawUuid);
        } catch (IllegalArgumentException var4) {
            feedback(minecraft, Component.translatable("tracker.trader.not_found"));
            return 0;
        }

        if (TraderState.highlight(uuid)) {
            feedback(minecraft, Component.translatable("tracker.trader.highlighted"));
            return 1;
        } else {
            feedback(minecraft, Component.translatable("tracker.trader.not_found"));
            return 0;
        }
    }

    private static void feedback(Minecraft minecraft, Component message) {
        minecraft.gui.hud.getChat().addClientSystemMessage(message);
    }

    @Override
    public void onEnabledChanged(boolean enabled) {
        if (!enabled) {
            TraderState.clear();
        }
    }
}
