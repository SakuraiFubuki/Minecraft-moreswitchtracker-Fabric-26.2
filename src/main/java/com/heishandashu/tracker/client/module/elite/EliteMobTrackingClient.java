package com.heishandashu.tracker.client.module.elite;

import com.heishandashu.tracker.client.module.ClientTrackerModule;
import com.heishandashu.tracker.module.TrackerModules;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;

public final class EliteMobTrackingClient implements ClientTrackerModule {
    static final int HIGHLIGHT_TICKS = 12000;
    private static final int SCAN_INTERVAL = 20;
    private static final int ANNOUNCE_LIMIT = 30;
    private static final Map<UUID, EliteMobTrackingClient.Elite> ELITES = new LinkedHashMap<>();
    private static final Map<UUID, EliteMobTrackingClient.Highlight> HIGHLIGHTS = new LinkedHashMap<>();
    private static int scanTimer;
    private static int clientTicks;
    private static int announced;
    private boolean registered;

    @Override
    public String id() {
        return "elite_mob_tracking";
    }

    @Override
    public void registerClient() {
        if (!this.registered) {
            this.registered = true;
            ClientTickEvents.END_CLIENT_TICK.register(EliteMobTrackingClient::tick);
            EliteMobOverlay.register();
        }
    }

    private static void tick(Minecraft minecraft) {
        clientTicks++;
        HIGHLIGHTS.entrySet().removeIf(entry -> clientTicks >= entry.getValue().untilTick());
        if (!TrackerModules.isEnabled("elite_mob_tracking")) {
            ELITES.clear();
        } else if (++scanTimer < 20) {
            refreshHighlights(minecraft);
        } else {
            scanTimer = 0;
            scan(minecraft);
            refreshHighlights(minecraft);
        }
    }

    private static void scan(Minecraft minecraft) {
        ClientLevel level = minecraft.level;
        LocalPlayer self = minecraft.player;
        if (level != null && self != null) {
            String dimension = level.dimension().identifier().toString();
            Map<UUID, EliteMobTrackingClient.Elite> found = new LinkedHashMap<>();

            for (Entity entity : level.entitiesForRendering()) {
                if (entity instanceof Mob mob && mob instanceof Enemy && entity instanceof LivingEntity living) {
                    float maxHealth = living.getMaxHealth();
                    if (isElite(mob, maxHealth)) {
                        EliteMobTrackingClient.Elite elite = new EliteMobTrackingClient.Elite(
                            mob.getUUID(), mob.getName().getString(), living.getHealth(), maxHealth, dimension, mob.getX(), mob.getY(), mob.getZ()
                        );
                        found.put(elite.uuid(), elite);
                        if (!ELITES.containsKey(elite.uuid())) {
                            announce(elite, self);
                        }
                    }
                }
            }

            ELITES.clear();
            ELITES.putAll(found);
        } else {
            ELITES.clear();
        }
    }

    private static boolean isElite(Mob mob, float maxHealth) {
        if (maxHealth >= 100.0F) {
            return true;
        } else {
            AttributeSupplier supplier;
            try {
                // 26.2 的 Mob.getType() 泛型签名比 26.3 窄（返回 EntityType<? extends Entity>），
                // 这里显式窄化到 LivingEntity 才能喂给 DefaultAttributes.getSupplier。
                EntityType<? extends LivingEntity> type = (EntityType<? extends LivingEntity>)(EntityType<?>)mob.getType();
                supplier = DefaultAttributes.getSupplier(type);
            } catch (RuntimeException var5) {
                return false;
            }

            if (supplier == null) {
                return false;
            } else {
                double usual = supplier.getValue(Attributes.MAX_HEALTH);
                return usual > 0.0 && maxHealth >= usual * 3.0;
            }
        }
    }

    private static void announce(EliteMobTrackingClient.Elite elite, LocalPlayer self) {
        if (announced < 30 && elite.dimension() != null) {
            announced++;
            MutableComponent coordinates = Component.literal("[" + (int)elite.x() + ", " + (int)elite.y() + ", " + (int)elite.z() + "]")
                .withStyle(
                    Style.EMPTY
                        .withColor(ChatFormatting.GREEN)
                        .withBold(true)
                        .withClickEvent(new RunCommand("/tracker elite " + elite.uuid()))
                        .withHoverEvent(new ShowText(Component.translatable("tracker.elite.click_hint")))
                );
            Minecraft.getInstance()
                .gui
                .hud
                .getChat()
                .addClientSystemMessage(
                    Component.translatable(
                        "tracker.elite.found",
                        new Object[]{
                            Component.literal(elite.name()).withStyle(ChatFormatting.RED),
                            String.format("%.0f/%.0f", elite.health(), elite.maxHealth()),
                            coordinates
                        }
                    )
                );
        }
    }

    private static void refreshHighlights(Minecraft minecraft) {
        if (!HIGHLIGHTS.isEmpty() && minecraft.level != null) {
            for (Entry<UUID, EliteMobTrackingClient.Highlight> entry : HIGHLIGHTS.entrySet()) {
                Entity entity = minecraft.level.getEntity(entry.getKey());
                if (entity instanceof LivingEntity living) {
                    EliteMobTrackingClient.Highlight old = entry.getValue();
                    entry.setValue(
                        new EliteMobTrackingClient.Highlight(
                            old.name(),
                            living.getHealth(),
                            living.getMaxHealth(),
                            old.dimension(),
                            entity.getX(),
                            entity.getY(),
                            entity.getZ(),
                            old.untilTick()
                        )
                    );
                }
            }
        }
    }

    public static int highlight(String rawUuid) {
        Minecraft minecraft = Minecraft.getInstance();

        UUID uuid;
        try {
            uuid = UUID.fromString(rawUuid);
        } catch (IllegalArgumentException var4) {
            feedback(minecraft, Component.translatable("tracker.elite.unknown"));
            return 0;
        }

        EliteMobTrackingClient.Elite elite = ELITES.get(uuid);
        if (elite == null) {
            feedback(minecraft, Component.translatable("tracker.elite.unknown"));
            return 0;
        } else {
            HIGHLIGHTS.put(
                uuid,
                new EliteMobTrackingClient.Highlight(
                    elite.name(), elite.health(), elite.maxHealth(), elite.dimension(), elite.x(), elite.y(), elite.z(), clientTicks + 12000
                )
            );
            feedback(minecraft, Component.translatable("tracker.elite.highlighted", new Object[]{elite.name()}));
            return 1;
        }
    }

    public static int printList() {
        Minecraft minecraft = Minecraft.getInstance();
        if (ELITES.isEmpty()) {
            feedback(minecraft, Component.translatable("tracker.elite.empty"));
            return 0;
        } else {
            feedback(minecraft, Component.translatable("tracker.elite.header"));

            for (EliteMobTrackingClient.Elite elite : ELITES.values()) {
                feedback(
                    minecraft,
                    Component.translatable(
                        "tracker.elite.line",
                        new Object[]{
                            Component.literal(elite.name()),
                            String.format("%.0f/%.0f", elite.health(), elite.maxHealth()),
                            Component.literal(String.format("%.0f, %.0f, %.0f", elite.x(), elite.y(), elite.z()))
                        }
                    )
                );
            }

            feedback(minecraft, Component.translatable("tracker.elite.hint").withStyle(ChatFormatting.GRAY));
            return 1;
        }
    }

    static List<EliteMobTrackingClient.Highlight> highlights() {
        return new ArrayList<>(HIGHLIGHTS.values());
    }

    static List<EliteMobTrackingClient.Elite> elites() {
        return new ArrayList<>(ELITES.values());
    }

    static boolean withinRange(EliteMobTrackingClient.Highlight highlight, Vec3 eye) {
        return eye.distanceTo(new Vec3(highlight.x(), highlight.y(), highlight.z())) <= 30.0;
    }

    private static void feedback(Minecraft minecraft, Component message) {
        minecraft.gui.hud.getChat().addClientSystemMessage(message);
    }

    static String clock(int ticks) {
        int totalSeconds = Math.max(0, ticks) / 20;
        return String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60);
    }

    @Override
    public void onEnabledChanged(boolean enabled) {
        if (!enabled) {
            ELITES.clear();
            HIGHLIGHTS.clear();
        }
    }

    record Elite(UUID uuid, String name, float health, float maxHealth, String dimension, double x, double y, double z) {
    }

    record Highlight(String name, float health, float maxHealth, String dimension, double x, double y, double z, int untilTick) {
        int remaining() {
            return Math.max(0, this.untilTick - EliteMobTrackingClient.clientTicks);
        }
    }
}
