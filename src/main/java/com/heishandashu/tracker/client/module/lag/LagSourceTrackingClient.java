package com.heishandashu.tracker.client.module.lag;

import com.heishandashu.tracker.client.module.ClientTrackerModule;
import com.heishandashu.tracker.module.TrackerModules;
import com.heishandashu.tracker.net.LagNetworking;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class LagSourceTrackingClient implements ClientTrackerModule {
    private static final Pattern ID_ONLY = Pattern.compile("#[Ll](\\d{1,4})");
    private boolean registered;

    @Override
    public String id() {
        return "lag_source_tracking";
    }

    @Override
    public void registerClient() {
        if (!this.registered) {
            this.registered = true;
            ClientPlayNetworking.registerGlobalReceiver(
                LagNetworking.LagListPayload.TYPE, (payload, context) -> context.client().execute(() -> LagState.accept(payload))
            );
            ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> LagState.tick());
            LagOverlay.register();
        }
    }

    public static boolean onChatSent(String message) {
        if (enabled() && message != null) {
            Matcher matcher = ID_ONLY.matcher(message.trim());
            if (!matcher.matches()) {
                return false;
            } else {
                int id = Integer.parseInt(matcher.group(1));
                highlight(id);
                return true;
            }
        } else {
            return false;
        }
    }

    public static int highlight(int id) {
        Minecraft minecraft = Minecraft.getInstance();
        if (LagState.highlight(id)) {
            feedback(minecraft, Component.translatable("tracker.lag.highlighted", new Object[]{LagState.label(id)}));
            return 1;
        } else {
            feedback(minecraft, Component.translatable("tracker.lag.unknown_id", new Object[]{LagState.label(id)}));
            return 0;
        }
    }

    public static int printList() {
        Minecraft minecraft = Minecraft.getInstance();
        if (!LagState.hasSpots()) {
            feedback(minecraft, Component.translatable("tracker.lag.empty"));
            return 0;
        } else {
            feedback(minecraft, Component.translatable("tracker.lag.header_manual"));

            for (LagNetworking.LagSnap snap : LagState.spots()) {
                feedback(
                    minecraft,
                    Component.translatable(
                        "tracker.lag.line",
                        new Object[]{
                            LagState.label(snap.id()),
                            LagState.kind(snap.kind()),
                            Component.literal(LagState.displayName(snap)),
                            Integer.toString(snap.count()),
                            Component.literal(LagState.dimension(snap.dimension())),
                            Component.literal(String.format("%.0f, %.0f, %.0f", snap.x(), snap.y(), snap.z())),
                            String.format("%.2f", snap.millisPerTick()),
                            String.format("%.1f", snap.share())
                        }
                    )
                );
            }

            feedback(minecraft, Component.translatable("tracker.lag.hint_manual").withStyle(ChatFormatting.GRAY));
            return 1;
        }
    }

    private static boolean enabled() {
        return TrackerModules.isEnabled("lag_source_tracking");
    }

    private static void feedback(Minecraft minecraft, Component message) {
        minecraft.gui.hud.getChat().addClientSystemMessage(message);
    }

    @Override
    public void onEnabledChanged(boolean enabled) {
        if (!enabled) {
            LagState.clear();
        }
    }
}
