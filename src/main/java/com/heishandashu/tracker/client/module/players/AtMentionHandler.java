package com.heishandashu.tracker.client.module.players;

import com.heishandashu.tracker.module.TrackerModules;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

public final class AtMentionHandler {
    private static final Pattern MENTION = Pattern.compile("@([A-Za-z0-9_]{1,16})");

    private AtMentionHandler() {
    }

    public static void onChatSent(String message) {
        if (TrackerModules.isEnabled("player_tracking") && message != null) {
            Matcher matcher = MENTION.matcher(message);

            while (matcher.find()) {
                highlightNow(matcher.group(1));
            }
        }
    }

    public static void highlightNow(String name) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && name != null && !name.isEmpty()) {
            PlayerInfo info = lookup(name);
            if (info == null) {
                feedback(minecraft, Component.translatable("tracker.players.unknown", new Object[]{name}));
            } else {
                String realName = info.getProfile().name();
                PlayerHighlightState.highlight(info.getProfile().id(), realName);
                feedback(minecraft, Component.translatable("tracker.players.highlighted", new Object[]{realName}));
            }
        }
    }

    private static PlayerInfo lookup(String name) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return connection == null ? null : connection.getPlayerInfoIgnoreCase(name);
    }

    private static void feedback(Minecraft minecraft, Component message) {
        minecraft.gui.hud.getChat().addClientSystemMessage(message);
    }
}
