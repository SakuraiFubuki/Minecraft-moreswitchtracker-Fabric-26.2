package com.heishandashu.tracker.net;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;

public final class DtpNetworking {
    public static final Identifier LEGACY_SYNC_ID = Identifier.fromNamespaceAndPath("tracker", "legacy_sync");

    private DtpNetworking() {
    }

    public record DeathSnap(String id, String dimension, int x, int y, int z, int remainingTicks, List<UUID> itemIds) {
        public DeathSnap(String id, String dimension, int x, int y, int z, int remainingTicks, List<UUID> itemIds) {
            itemIds = List.copyOf(itemIds);
            this.id = id;
            this.dimension = dimension;
            this.x = x;
            this.y = y;
            this.z = z;
            this.remainingTicks = remainingTicks;
            this.itemIds = itemIds;
        }
    }

    public record LegacySyncPayload(List<DtpNetworking.DeathSnap> deaths) implements CustomPacketPayload {
        public static final Type<DtpNetworking.LegacySyncPayload> TYPE = new Type(DtpNetworking.LEGACY_SYNC_ID);
        public static final StreamCodec<FriendlyByteBuf, DtpNetworking.LegacySyncPayload> STREAM_CODEC = CustomPacketPayload.codec(
            DtpNetworking.LegacySyncPayload::write, DtpNetworking.LegacySyncPayload::new
        );

        public LegacySyncPayload(List<DtpNetworking.DeathSnap> deaths) {
            deaths = List.copyOf(deaths);
            this.deaths = deaths;
        }

        public LegacySyncPayload(FriendlyByteBuf buf) {
            this(read(buf));
        }

        private static List<DtpNetworking.DeathSnap> read(FriendlyByteBuf buf) {
            int count = buf.readVarInt();
            List<DtpNetworking.DeathSnap> deaths = new ArrayList<>(count);

            for (int i = 0; i < count; i++) {
                String id = buf.readUtf(32);
                String dimension = buf.readUtf(128);
                int x = buf.readVarInt();
                int y = buf.readVarInt();
                int z = buf.readVarInt();
                int remaining = buf.readVarInt();
                int itemCount = buf.readVarInt();
                List<UUID> items = new ArrayList<>(itemCount);

                for (int j = 0; j < itemCount; j++) {
                    items.add(buf.readUUID());
                }

                deaths.add(new DtpNetworking.DeathSnap(id, dimension, x, y, z, remaining, items));
            }

            return deaths;
        }

        private void write(FriendlyByteBuf buf) {
            buf.writeVarInt(this.deaths.size());

            for (DtpNetworking.DeathSnap death : this.deaths) {
                buf.writeUtf(death.id());
                buf.writeUtf(death.dimension());
                buf.writeVarInt(death.x());
                buf.writeVarInt(death.y());
                buf.writeVarInt(death.z());
                buf.writeVarInt(death.remainingTicks());
                buf.writeVarInt(death.itemIds().size());

                for (UUID uuid : death.itemIds()) {
                    buf.writeUUID(uuid);
                }
            }
        }

        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static DtpNetworking.LegacySyncPayload empty() {
            return new DtpNetworking.LegacySyncPayload(Collections.emptyList());
        }
    }
}
