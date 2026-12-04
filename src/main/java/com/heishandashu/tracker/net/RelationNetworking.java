package com.heishandashu.tracker.net;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;

public final class RelationNetworking {
    public static final Identifier LIST_ID = Identifier.fromNamespaceAndPath("tracker", "relations");
    public static final String VILLAGER_BED = "villager_bed";
    public static final String VILLAGER_JOB = "villager_job";
    public static final String ZOMBIE_AGGRO = "zombie_aggro";
    public static final String DRAGON_AGGRO = "dragon_aggro";
    private static boolean payloadRegistered;

    private RelationNetworking() {
    }

    public static void registerPayload() {
        if (!payloadRegistered) {
            payloadRegistered = true;
            PayloadTypeRegistry.clientboundPlay().register(RelationNetworking.RelationListPayload.TYPE, RelationNetworking.RelationListPayload.STREAM_CODEC);
        }
    }

    public record RelationListPayload(List<RelationNetworking.RelationSnap> relations) implements CustomPacketPayload {
        public static final Type<RelationNetworking.RelationListPayload> TYPE = new Type(RelationNetworking.LIST_ID);
        public static final StreamCodec<FriendlyByteBuf, RelationNetworking.RelationListPayload> STREAM_CODEC = CustomPacketPayload.codec(
            RelationNetworking.RelationListPayload::write, RelationNetworking.RelationListPayload::new
        );

        public RelationListPayload(List<RelationNetworking.RelationSnap> relations) {
            relations = List.copyOf(relations);
            this.relations = relations;
        }

        public RelationListPayload(FriendlyByteBuf buf) {
            this(read(buf));
        }

        private static List<RelationNetworking.RelationSnap> read(FriendlyByteBuf buf) {
            int size = buf.readVarInt();
            List<RelationNetworking.RelationSnap> out = new ArrayList<>(size);

            for (int i = 0; i < size; i++) {
                out.add(
                    new RelationNetworking.RelationSnap(
                        buf.readUtf(32),
                        buf.readUUID(),
                        buf.readUtf(128),
                        buf.readDouble(),
                        buf.readDouble(),
                        buf.readDouble(),
                        buf.readUtf(64),
                        buf.readDouble(),
                        buf.readDouble(),
                        buf.readDouble()
                    )
                );
            }

            return out;
        }

        private void write(FriendlyByteBuf buf) {
            buf.writeVarInt(this.relations.size());

            for (RelationNetworking.RelationSnap snap : this.relations) {
                buf.writeUtf(snap.kind());
                buf.writeUUID(snap.source());
                buf.writeUtf(snap.dimension());
                buf.writeDouble(snap.sx());
                buf.writeDouble(snap.sy());
                buf.writeDouble(snap.sz());
                buf.writeUtf(snap.targetId());
                buf.writeDouble(snap.tx());
                buf.writeDouble(snap.ty());
                buf.writeDouble(snap.tz());
            }
        }

        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record RelationSnap(String kind, UUID source, String dimension, double sx, double sy, double sz, String targetId, double tx, double ty, double tz) {
    }
}
