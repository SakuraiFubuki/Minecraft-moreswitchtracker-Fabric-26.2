package com.heishandashu.tracker.client.command;

import com.heishandashu.tracker.client.module.coords.CustomCoordTrackingClient;
import com.heishandashu.tracker.client.module.elite.EliteMobTrackingClient;
import com.heishandashu.tracker.client.module.gateway.EndGatewayTrackingClient;
import com.heishandashu.tracker.client.module.lag.LagSourceTrackingClient;
import com.heishandashu.tracker.client.module.legacy.LegacyGizmoRenderer;
import com.heishandashu.tracker.client.module.legacy.LegacyHighlightState;
import com.heishandashu.tracker.client.module.traders.TraderSounds;
import com.heishandashu.tracker.client.module.traders.TraderTrackingClient;
import com.heishandashu.tracker.net.DtpNetworking;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class TrackerClientCommands {
    private TrackerClientCommands() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT
            .register(
                (ClientCommandRegistrationCallback)(dispatcher, access) -> dispatcher.register(
                    (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)LiteralArgumentBuilder.literal(
                                                            "tracker"
                                                        )
                                                        .then(
                                                            LiteralArgumentBuilder.literal("show")
                                                                .then(
                                                                    RequiredArgumentBuilder.argument("id", StringArgumentType.word())
                                                                        .executes(
                                                                            ctx -> show(
                                                                                (FabricClientCommandSource)ctx.getSource(),
                                                                                StringArgumentType.getString(ctx, "id")
                                                                            )
                                                                        )
                                                                )
                                                        ))
                                                    .then(LiteralArgumentBuilder.literal("hide").executes(ctx -> {
                                                        LegacyHighlightState.hide();
                                                        ((FabricClientCommandSource)ctx.getSource())
                                                            .sendFeedback(Component.translatable("tracker.command.hidden"));
                                                        return 1;
                                                    })))
                                                .then(
                                                    LiteralArgumentBuilder.literal("list")
                                                        .executes(
                                                            ctx -> {
                                                                FabricClientCommandSource source = (FabricClientCommandSource)ctx.getSource();
                                                                if (!LegacyHighlightState.hasAnything()) {
                                                                    source.sendFeedback(Component.translatable("tracker.command.empty"));
                                                                    return 0;
                                                                } else {
                                                                    for (DtpNetworking.DeathSnap snap : LegacyHighlightState.all()) {
                                                                        source.sendFeedback(
                                                                            Component.translatable(
                                                                                "tracker.command.list_line",
                                                                                new Object[]{
                                                                                    snap.id(),
                                                                                    Component.literal(snap.x() + ", " + snap.y() + ", " + snap.z()),
                                                                                    LegacyGizmoRenderer.formatTime(snap.remainingTicks()),
                                                                                    snap.itemIds().size()
                                                                                }
                                                                            )
                                                                        );
                                                                    }

                                                                    return 1;
                                                                }
                                                            }
                                                        )
                                                ))
                                            .then(
                                                LiteralArgumentBuilder.literal("trader")
                                                    .then(
                                                        RequiredArgumentBuilder.argument("uuid", StringArgumentType.word())
                                                            .executes(ctx -> TraderTrackingClient.highlight(StringArgumentType.getString(ctx, "uuid")))
                                                    )
                                            ))
                                        .then(
                                            ((LiteralArgumentBuilder)LiteralArgumentBuilder.literal("lag").executes(ctx -> LagSourceTrackingClient.printList()))
                                                .then(
                                                    RequiredArgumentBuilder.argument("id", IntegerArgumentType.integer(1, 9999))
                                                        .executes(ctx -> LagSourceTrackingClient.highlight(IntegerArgumentType.getInteger(ctx, "id")))
                                                )
                                        ))
                                    .then(LiteralArgumentBuilder.literal("sound").executes(ctx -> {
                                        TraderSounds.playSpawnAlert();
                                        ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.translatable("tracker.trader.sound_test"));
                                        return 1;
                                    })))
                                .then(
                                    ((LiteralArgumentBuilder)LiteralArgumentBuilder.literal("elite").executes(ctx -> EliteMobTrackingClient.printList()))
                                        .then(
                                            RequiredArgumentBuilder.argument("uuid", StringArgumentType.word())
                                                .executes(ctx -> EliteMobTrackingClient.highlight(StringArgumentType.getString(ctx, "uuid")))
                                        )
                                ))
                            .then(LiteralArgumentBuilder.literal("gateway").executes(ctx -> EndGatewayTrackingClient.search(Minecraft.getInstance()))))
                        .then(
                            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)LiteralArgumentBuilder.literal("coord")
                                            .executes(ctx -> CustomCoordTrackingClient.show()))
                                        .then(LiteralArgumentBuilder.literal("off").executes(ctx -> CustomCoordTrackingClient.hide())))
                                    .then(LiteralArgumentBuilder.literal("clear").executes(ctx -> CustomCoordTrackingClient.clear())))
                                .then(
                                    RequiredArgumentBuilder.argument("x", StringArgumentType.word())
                                        .then(
                                            RequiredArgumentBuilder.argument("y", StringArgumentType.word())
                                                .then(
                                                    RequiredArgumentBuilder.argument("z", StringArgumentType.word())
                                                        .executes(
                                                            ctx -> CustomCoordTrackingClient.set(
                                                                StringArgumentType.getString(ctx, "x"),
                                                                StringArgumentType.getString(ctx, "y"),
                                                                StringArgumentType.getString(ctx, "z")
                                                            )
                                                        )
                                                )
                                        )
                                )
                        )
                )
            );
    }

    private static int show(FabricClientCommandSource source, String id) {
        if (LegacyHighlightState.show(id)) {
            source.sendFeedback(Component.translatable("tracker.command.showing", new Object[]{id}));
            return 1;
        } else {
            source.sendError(Component.translatable("tracker.command.unknown_id", new Object[]{id}));
            return 0;
        }
    }
}
