package com.theugry.worldalerts.network;

import com.theugry.worldalerts.WorldAlertsMod;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Versioned, strictly bounded S2C payload for world alerts.
 * Carries no coordinates, free-form text, URLs, commands, or raw audio paths.
 */
public record WorldAlertPayload(
        int protocolVersion,
        UUID eventId,
        ResourceLocation eventType,
        ResourceLocation themeId,
        long serverEpochMillis,
        int ttlMillis
) implements CustomPacketPayload {

    public static final int PROTOCOL_VERSION = 1;
    public static final int MAX_RL_LENGTH = 128;
    public static final int MIN_TTL_MILLIS = 1_000;
    public static final int MAX_TTL_MILLIS = 30_000;

    public static final Type<WorldAlertPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(WorldAlertsMod.MOD_ID, "world_alert"));

    public static final StreamCodec<FriendlyByteBuf, WorldAlertPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public WorldAlertPayload decode(FriendlyByteBuf buf) {
            int version = buf.readVarInt();
            if (version != PROTOCOL_VERSION) {
                throw new IllegalArgumentException("Unsupported world_alert protocol version: " + version);
            }
            UUID eventId = buf.readUUID();
            String eventTypeRaw = buf.readUtf(MAX_RL_LENGTH);
            ResourceLocation eventType = ResourceLocation.tryParse(eventTypeRaw);
            if (eventType == null) {
                throw new IllegalArgumentException("Invalid eventType resource location");
            }
            String themeRaw = buf.readUtf(MAX_RL_LENGTH);
            ResourceLocation themeId = ResourceLocation.tryParse(themeRaw);
            if (themeId == null) {
                throw new IllegalArgumentException("Invalid themeId resource location");
            }
            long serverEpochMillis = buf.readLong();
            int ttlMillis = Math.clamp(buf.readVarInt(), MIN_TTL_MILLIS, MAX_TTL_MILLIS);
            return new WorldAlertPayload(version, eventId, eventType, themeId, serverEpochMillis, ttlMillis);
        }

        @Override
        public void encode(FriendlyByteBuf buf, WorldAlertPayload value) {
            buf.writeVarInt(value.protocolVersion());
            buf.writeUUID(value.eventId());
            buf.writeUtf(value.eventType().toString(), MAX_RL_LENGTH);
            buf.writeUtf(value.themeId().toString(), MAX_RL_LENGTH);
            buf.writeLong(value.serverEpochMillis());
            buf.writeVarInt(Math.clamp(value.ttlMillis(), MIN_TTL_MILLIS, MAX_TTL_MILLIS));
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
