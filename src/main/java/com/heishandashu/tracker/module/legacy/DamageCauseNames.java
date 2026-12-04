package com.heishandashu.tracker.module.legacy;

import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

public final class DamageCauseNames {
    private DamageCauseNames() {
    }

    public static Component shortName(DamageSource source) {
        if (source == null) {
            return Component.translatable("tracker.cause.unknown");
        } else {
            String msgId = source.getMsgId();
            if (msgId != null && !msgId.isEmpty()) {
                return switch (msgId) {
                    case "lava" -> Component.translatable("tracker.cause.lava");
                    case "inFire" -> Component.translatable("tracker.cause.in_fire");
                    case "onFire" -> Component.translatable("tracker.cause.on_fire");
                    case "hotFloor" -> Component.translatable("tracker.cause.hot_floor");
                    case "campfire" -> Component.translatable("tracker.cause.campfire");
                    case "cactus" -> Component.translatable("tracker.cause.cactus");
                    case "stalagmite" -> Component.translatable("tracker.cause.stalagmite");
                    case "sweetBerryBush" -> Component.translatable("tracker.cause.sweet_berry_bush");
                    case "fellOutOfWorld" -> Component.translatable("tracker.cause.void");
                    case "explosion", "explosion.player" -> Component.translatable("tracker.cause.explosion");
                    case "lightningBolt" -> Component.translatable("tracker.cause.lightning");
                    case "freeze" -> Component.translatable("tracker.cause.freeze");
                    case "outsideBorder" -> Component.translatable("tracker.cause.world_border");
                    case "genericKill", "generic" -> Component.translatable("tracker.cause.generic");
                    default -> Component.literal(msgId);
                };
            } else {
                return Component.translatable("tracker.cause.unknown");
            }
        }
    }

    public static Component pickerName(Entity entity) {
        return (Component)(entity == null ? Component.translatable("tracker.cause.unknown") : entity.getDisplayName());
    }
}
