package com.heishandashu.tracker.net;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;

public final class PlayerTrackNetworking {
    public static final Identifier WATCH_ID = Identifier.fromNamespaceAndPath("tracker", "player_watch");
    public static final Identifier POSITION_ID = Identifier.fromNamespaceAndPath("tracker", "player_position");

    private PlayerTrackNetworking() {
    }

    public record Position(UUID uuid, String dimension, double x, double y, double z) {
    }

    public record PositionPayload(List<PlayerTrackNetworking.Position> positions) implements CustomPacketPayload {
        public static final Type<PlayerTrackNetworking.PositionPayload> TYPE = new Type(PlayerTrackNetworking.POSITION_ID);
        public static final StreamCodec<FriendlyByteBuf, PlayerTrackNetworking.PositionPayload> STREAM_CODEC = CustomPacketPayload.codec(
            PlayerTrackNetworking.PositionPayload::write, PlayerTrackNetworking.PositionPayload::new
        );

        public PositionPayload(List<PlayerTrackNetworking.Position> positions) {
            positions = List.copyOf(positions);
            this.positions = positions;
        }

        public PositionPayload(FriendlyByteBuf buf) {
            this(read(buf));
        }

        private static List<PlayerTrackNetworking.Position> read(FriendlyByteBuf buf) {
            int count = buf.readVarInt();
            List<PlayerTrackNetworking.Position> out = new ArrayList<>(count);

            for (int i = 0; i < count; i++) {
                out.add(new PlayerTrackNetworking.Position(buf.readUUID(), buf.readUtf(128), buf.readDouble(), buf.readDouble(), buf.readDouble()));
            }

            return out;
        }

        private void write(FriendlyByteBuf buf) {
            buf.writeVarInt(this.positions.size());

            for (PlayerTrackNetworking.Position position : this.positions) {
                buf.writeUUID(position.uuid());
                buf.writeUtf(position.dimension());
                buf.writeDouble(position.x());
                buf.writeDouble(position.y());
                buf.writeDouble(position.z());
            }
        }

        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record WatchPayload(List<UUID> targets) implements CustomPacketPayload {
        public static final Type<PlayerTrackNetworking.WatchPayload> TYPE = new Type(PlayerTrackNetworking.WATCH_ID);
        public static final StreamCodec<FriendlyByteBuf, PlayerTrackNetworking.WatchPayload> STREAM_CODEC = CustomPacketPayload.codec(
            PlayerTrackNetworking.WatchPayload::write, PlayerTrackNetworking.WatchPayload::new
        );

        public WatchPayload(List<UUID> targets) {
            targets = List.copyOf(targets);
            this.targets = targets;
        }

        public WatchPayload(FriendlyByteBuf buf) {
            this(read(buf));
        }

        private static List<UUID> read(FriendlyByteBuf buf) {
            int count = buf.readVarInt();
            List<UUID> ids = new ArrayList<>(count);

            for (int i = 0; i < count; i++) {
                ids.add(buf.readUUID());
            }

            return ids;
        }

        private void write(FriendlyByteBuf buf) {
            buf.writeVarInt(this.targets.size());

            for (UUID id : this.targets) {
                buf.writeUUID(id);
            }
        }

        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
