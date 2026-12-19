package com.theugry.worldalerts.api;

import com.theugry.worldalerts.server.WorldAlertService;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Public, versioned server-side API (v1) for publishing confirmed world events.
 * <p>
 * Producer mods (e.g. {@code theugry_maleficent}) should treat this mod as an optional
 * dependency and invoke {@link #publishNaturalBossSpawn(MinecraftServer, ResourceLocation, UUID)}
 * or {@link #publishWorldEvent(MinecraftServer, UUID, ResourceLocation, UUID, WorldAlertOrigin)}
 * strictly once after durable natural encounter registration.
 */
public final class WorldAlertsApi {
    public static final int API_VERSION = 1;

    private WorldAlertsApi() {
    }

    /**
     * Derives a deterministic, stable event UUID from an encounter UUID and event type key.
     */
    public static UUID computeStableEventId(UUID encounterId, ResourceLocation eventType) {
        if (encounterId == null || eventType == null) {
            throw new IllegalArgumentException("encounterId and eventType must not be null");
        }
        String seed = "theugry_world_alerts:v1:" + eventType + ":" + encounterId;
        return UUID.nameUUIDFromBytes(seed.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Convenience helper for boss mods publishing a confirmed natural spawn with a persistent encounter UUID.
     */
    public static WorldAlertPublishResult publishNaturalBossSpawn(
            MinecraftServer server,
            ResourceLocation eventType,
            UUID encounterId
    ) {
        if (encounterId == null || eventType == null) {
            return WorldAlertPublishResult.rejected(
                    WorldAlertPublishResult.Status.INVALID_INPUT,
                    null,
                    "encounterId and eventType are required"
            );
        }
        UUID eventId = computeStableEventId(encounterId, eventType);
        return publishWorldEvent(server, eventId, eventType, encounterId, WorldAlertOrigin.CONFIRMED_NATURAL_SPAWN);
    }

    /**
     * Publishes a server-authoritative world event to all eligible connected players across all dimensions.
     */
    public static WorldAlertPublishResult publishWorldEvent(
            MinecraftServer server,
            UUID eventId,
            ResourceLocation eventType,
            UUID encounterId,
            WorldAlertOrigin origin
    ) {
        return WorldAlertService.publishWorldEvent(server, eventId, eventType, encounterId, origin);
    }

    /**
     * Sends an operator-scoped preview to the specified players without spawning any entity
     * and without polluting the persisted natural-spawn deduplication log.
     */
    public static WorldAlertPublishResult previewToPlayers(
            MinecraftServer server,
            ResourceLocation eventType,
            Collection<ServerPlayer> targets,
            boolean includeChat
    ) {
        return WorldAlertService.previewToPlayers(server, eventType, targets, includeChat);
    }
}
