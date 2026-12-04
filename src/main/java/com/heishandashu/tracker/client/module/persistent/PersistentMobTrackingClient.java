package com.heishandashu.tracker.client.module.persistent;

import com.heishandashu.tracker.client.module.ClientTrackerModule;
import com.heishandashu.tracker.module.TrackerModules;
import com.heishandashu.tracker.net.PickedMobNetworking;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class PersistentMobTrackingClient implements ClientTrackerModule {
    private static final Pattern ID_ONLY = Pattern.compile("#(\\d{1,5})");
    private boolean registered;

    @Override
    public String id() {
        return "persistent_mob_tracking";
    }

    @Override
    public void registerClient() {
        if (!this.registered) {
            this.registered = true;
            ClientPlayNetworking.registerGlobalReceiver(
                PickedMobNetworking.PickedMobListPayload.TYPE, (payload, context) -> context.client().execute(() -> PickedMobHighlightState.accept(payload))
            );
            ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> PickedMobHighlightState.tick());
            PickedMobHighlightRenderer.register();
        }
    }

    public static boolean onChatSent(String message) {
        if (enabled() && message != null) {
            Matcher matcher = ID_ONLY.matcher(message.trim());
            if (!matcher.matches()) {
                return false;
            } else {
                int id = Integer.parseInt(matcher.group(1));
                Minecraft minecraft = Minecraft.getInstance();
                String label = String.format("#%05d", id);
                if (PickedMobHighlightState.highlight(id)) {
                    feedback(minecraft, Component.translatable("tracker.picked.highlighted", new Object[]{label}));
                } else {
                    feedback(minecraft, Component.translatable("tracker.picked.unknown_id", new Object[]{label}));
                }

                return true;
            }
        } else {
            return false;
        }
    }

    private static boolean enabled() {
        return TrackerModules.isEnabled("persistent_mob_tracking");
    }

    private static void feedback(Minecraft minecraft, Component message) {
        minecraft.gui.hud.getChat().addClientSystemMessage(message);
    }

    @Override
    public void onEnabledChanged(boolean enabled) {
        if (!enabled) {
            PickedMobHighlightState.clear();
        }
    }
}
