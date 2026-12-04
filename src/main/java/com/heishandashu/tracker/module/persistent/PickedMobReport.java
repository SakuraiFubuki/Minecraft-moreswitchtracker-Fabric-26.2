package com.heishandashu.tracker.module.persistent;

import com.heishandashu.tracker.TrackerMod;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.OpenFile;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.LevelResource;

public final class PickedMobReport {
    static final int CHAT_LIMIT = 10;
    private static final String FILE_NAME = "tracker-picked-mobs.txt";

    private PickedMobReport() {
    }

    public static void report(MinecraftServer server, List<PickedMobRecord> records) {
        if (server != null && !records.isEmpty()) {
            List<ServerPlayer> players = server.getPlayerList().getPlayers();
            if (!players.isEmpty()) {
                if (records.size() < 10) {
                    for (ServerPlayer player : players) {
                        player.sendSystemMessage(Component.translatable("tracker.picked.header", new Object[]{records.size()}));

                        for (PickedMobRecord record : records) {
                            player.sendSystemMessage(line(record));
                        }

                        player.sendSystemMessage(Component.translatable("tracker.picked.hint").withStyle(ChatFormatting.GRAY));
                    }
                } else {
                    Path file = writeFile(server, records);
                    if (file != null) {
                        for (ServerPlayer player : players) {
                            player.sendSystemMessage(Component.translatable("tracker.picked.file_written", new Object[]{records.size(), fileLink(file)}));
                            player.sendSystemMessage(
                                Component.translatable("tracker.picked.file_path", new Object[]{file.toString()}).withStyle(ChatFormatting.GRAY)
                            );
                            player.sendSystemMessage(Component.translatable("tracker.picked.hint").withStyle(ChatFormatting.GRAY));
                        }
                    }
                }
            }
        }
    }

    private static Component line(PickedMobRecord record) {
        return Component.translatable(
            "tracker.picked.line",
            new Object[]{
                Component.literal(record.label()).withStyle(ChatFormatting.GOLD),
                mobName(record),
                record.stack().getHoverName(),
                record.stack().getCount(),
                dimensionName(record.dimension()),
                Component.literal(coords(record.pos()))
            }
        );
    }

    private static Component mobName(PickedMobRecord record) {
        if (!record.customName().isEmpty()) {
            return Component.literal(record.customName());
        } else {
            EntityType<?> type = (EntityType<?>)BuiltInRegistries.ENTITY_TYPE.getValue(record.typeId());
            return (Component)(type == null ? Component.literal(record.typeId().toString()) : type.getDescription());
        }
    }

    private static Component dimensionName(Identifier dimension) {
        String key = "tracker.dimension." + dimension.getNamespace() + "." + dimension.getPath();
        return Component.translatableWithFallback(key, dimension.toString());
    }

    private static String coords(BlockPos pos) {
        return pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
    }

    private static Component fileLink(Path file) {
        return Component.literal("tracker-picked-mobs.txt")
            .withStyle(
                Style.EMPTY
                    .withColor(ChatFormatting.AQUA)
                    .withUnderlined(true)
                    .withClickEvent(new OpenFile(file))
                    .withHoverEvent(new ShowText(Component.translatable("tracker.picked.file_hover")))
            );
    }

    private static Path writeFile(MinecraftServer server, List<PickedMobRecord> records) {
        Path file = server.getWorldPath(LevelResource.ROOT).resolve("tracker-picked-mobs.txt");
        List<String> lines = new ArrayList<>();
        lines.add("tracker - mobs holding picked-up items (" + records.size() + ")");
        lines.add("type a #id in chat to highlight that mob in game for 10 minutes");
        lines.add("");

        for (PickedMobRecord record : records) {
            lines.add(
                String.format(
                    "%s  %s  |  %s x%d  |  %s  %s",
                    record.label(),
                    mobName(record).getString(),
                    record.stack().getHoverName().getString(),
                    record.stack().getCount(),
                    record.dimension(),
                    coords(record.pos())
                )
            );
        }

        try {
            Files.createDirectories(file.getParent());
            Files.write(file, lines, StandardCharsets.UTF_8);
            return file;
        } catch (IOException var6) {
            TrackerMod.LOGGER.warn("[tracker] picked-mob: could not write {}", file, var6);
            return null;
        }
    }
}
