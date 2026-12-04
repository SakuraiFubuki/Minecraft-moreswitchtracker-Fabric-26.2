package com.heishandashu.moreswitches.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.minecraft.client.Minecraft;

public final class ClientTickHook {
    private static final List<Consumer<Minecraft>> LISTENERS = new ArrayList<>();
    private static boolean registered;

    private ClientTickHook() {
    }

    public static void onEndTick(Consumer<Minecraft> listener) {
        LISTENERS.add(listener);
        if (!registered) {
            registered = true;
            ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
                for (Consumer<Minecraft> action : new ArrayList<>(LISTENERS)) {
                    action.accept(client);
                }
            });
        }
    }
}
