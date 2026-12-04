package com.heishandashu.tracker.net;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;

public final class LagNetworking {
    public static final Identifier LIST_ID = Identifier.fromNamespaceAndPath("tracker", "lag_sources");

    private LagNetworking() {
    }

    public record LagListPayload(List<LagNetworking.LagSnap> spots) implements CustomPacketPayload {
        public static final Type<LagNetworking.LagListPayload> TYPE = new Type(LagNetworking.LIST_ID);
        public static final StreamCodec<FriendlyByteBuf, LagNetworking.LagListPayload> STREAM_CODEC = CustomPacketPayload.codec(
            LagNetworking.LagListPayload::write, LagNetworking.LagListPayload::new
        );

        public LagListPayload(List<LagNetworking.LagSnap> spots) {
            spots = List.copyOf(spots);
            this.spots = spots;
        }

        public LagListPayload(FriendlyByteBuf buf) {
            this(read(buf));
        }

        private static List<LagNetworking.LagSnap> read(FriendlyByteBuf buf) {
            int size = buf.readVarInt();
            List<LagNetworking.LagSnap> out = new ArrayList<>(size);

            for (int i = 0; i < size; i++) {
                out.add(
                    new LagNetworking.LagSnap(
                        buf.readVarInt(),
                        buf.readUtf(32),
                        buf.readUtf(128),
                        buf.readVarInt(),
                        buf.readUtf(128),
                        buf.readDouble(),
                        buf.readDouble(),
                        buf.readDouble(),
                        buf.readDouble(),
                        buf.readDouble()
                    )
                );
            }

            return out;
        }

        private void write(FriendlyByteBuf buf) {
            buf.writeVarInt(this.spots.size());

            for (LagNetworking.LagSnap spot : this.spots) {
                buf.writeVarInt(spot.id());
                buf.writeUtf(spot.kind());
                buf.writeUtf(spot.typeId());
                buf.writeVarInt(spot.count());
                buf.writeUtf(spot.dimension());
                buf.writeDouble(spot.x());
                buf.writeDouble(spot.y());
                buf.writeDouble(spot.z());
                buf.writeDouble(spot.millisPerTick());
                buf.writeDouble(spot.share());
            }
        }

        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record LagSnap(int id, String kind, String typeId, int count, String dimension, double x, double y, double z, double millisPerTick, double share) {
    }
}
