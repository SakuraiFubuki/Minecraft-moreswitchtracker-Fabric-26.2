package com.heishandashu.tracker.net;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;

public final class PickedMobNetworking {
    public static final Identifier LIST_ID = Identifier.fromNamespaceAndPath("tracker", "picked_mobs");

    private PickedMobNetworking() {
    }

    public record PickedMobListPayload(List<PickedMobNetworking.PickedMobSnap> mobs) implements CustomPacketPayload {
        public static final Type<PickedMobNetworking.PickedMobListPayload> TYPE = new Type(PickedMobNetworking.LIST_ID);
        public static final StreamCodec<FriendlyByteBuf, PickedMobNetworking.PickedMobListPayload> STREAM_CODEC = CustomPacketPayload.codec(
            PickedMobNetworking.PickedMobListPayload::write, PickedMobNetworking.PickedMobListPayload::new
        );

        public PickedMobListPayload(List<PickedMobNetworking.PickedMobSnap> mobs) {
            mobs = List.copyOf(mobs);
            this.mobs = mobs;
        }

        public PickedMobListPayload(FriendlyByteBuf buf) {
            this(read(buf));
        }

        private static List<PickedMobNetworking.PickedMobSnap> read(FriendlyByteBuf buf) {
            int size = buf.readVarInt();
            List<PickedMobNetworking.PickedMobSnap> out = new ArrayList<>(size);

            for (int i = 0; i < size; i++) {
                out.add(
                    new PickedMobNetworking.PickedMobSnap(
                        buf.readVarInt(),
                        buf.readUUID(),
                        buf.readUtf(128),
                        buf.readDouble(),
                        buf.readDouble(),
                        buf.readDouble(),
                        buf.readUtf(128),
                        buf.readUtf(128),
                        buf.readVarInt(),
                        buf.readUtf(64)
                    )
                );
            }

            return out;
        }

        private void write(FriendlyByteBuf buf) {
            buf.writeVarInt(this.mobs.size());

            for (PickedMobNetworking.PickedMobSnap mob : this.mobs) {
                buf.writeVarInt(mob.id());
                buf.writeUUID(mob.uuid());
                buf.writeUtf(mob.dimension());
                buf.writeDouble(mob.x());
                buf.writeDouble(mob.y());
                buf.writeDouble(mob.z());
                buf.writeUtf(mob.typeId());
                buf.writeUtf(mob.itemId());
                buf.writeVarInt(mob.count());
                buf.writeUtf(mob.customName());
            }
        }

        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record PickedMobSnap(int id, UUID uuid, String dimension, double x, double y, double z, String typeId, String itemId, int count, String customName) {
    }
}
