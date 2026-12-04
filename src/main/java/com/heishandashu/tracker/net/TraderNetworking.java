package com.heishandashu.tracker.net;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;

public final class TraderNetworking {
    public static final Identifier LIST_ID = Identifier.fromNamespaceAndPath("tracker", "traders");

    private TraderNetworking() {
    }

    public record TraderListPayload(List<TraderNetworking.TraderSnap> traders) implements CustomPacketPayload {
        public static final Type<TraderNetworking.TraderListPayload> TYPE = new Type(TraderNetworking.LIST_ID);
        public static final StreamCodec<FriendlyByteBuf, TraderNetworking.TraderListPayload> STREAM_CODEC = CustomPacketPayload.codec(
            TraderNetworking.TraderListPayload::write, TraderNetworking.TraderListPayload::new
        );

        public TraderListPayload(List<TraderNetworking.TraderSnap> traders) {
            traders = List.copyOf(traders);
            this.traders = traders;
        }

        public TraderListPayload(FriendlyByteBuf buf) {
            this(read(buf));
        }

        private static List<TraderNetworking.TraderSnap> read(FriendlyByteBuf buf) {
            int size = buf.readVarInt();
            List<TraderNetworking.TraderSnap> out = new ArrayList<>(size);

            for (int i = 0; i < size; i++) {
                out.add(
                    new TraderNetworking.TraderSnap(
                        buf.readUUID(), buf.readUtf(128), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readVarInt(), buf.readBoolean()
                    )
                );
            }

            return out;
        }

        private void write(FriendlyByteBuf buf) {
            buf.writeVarInt(this.traders.size());

            for (TraderNetworking.TraderSnap trader : this.traders) {
                buf.writeUUID(trader.uuid());
                buf.writeUtf(trader.dimension());
                buf.writeDouble(trader.x());
                buf.writeDouble(trader.y());
                buf.writeDouble(trader.z());
                buf.writeVarInt(trader.despawnTicks());
                buf.writeBoolean(trader.justDetected());
            }
        }

        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record TraderSnap(UUID uuid, String dimension, double x, double y, double z, int despawnTicks, boolean justDetected) {
    }
}
