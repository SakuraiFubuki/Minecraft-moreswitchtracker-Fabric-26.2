package com.heishandashu.tracker.client.module.players;

import java.util.UUID;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;

final class PlayerPositions {
    private static final double EYE_HEIGHT = 1.6;

    private PlayerPositions() {
    }

    static Vec3 resolve(ClientLevel level, String dimension, UUID uuid) {
        AbstractClientPlayer entity = find(level, uuid);
        if (entity != null) {
            return entity.getEyePosition();
        } else {
            PlayerHighlightState.SyncedPosition synced = PlayerHighlightState.position(uuid);
            return PlayerHighlightState.sameDimension(synced, dimension) ? synced.pos().add(0.0, 1.6, 0.0) : null;
        }
    }

    private static AbstractClientPlayer find(ClientLevel level, UUID uuid) {
        for (AbstractClientPlayer player : level.players()) {
            if (player.getUUID().equals(uuid)) {
                return player;
            }
        }

        return null;
    }
}
