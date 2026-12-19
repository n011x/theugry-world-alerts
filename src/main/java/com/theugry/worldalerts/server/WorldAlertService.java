package com.theugry.worldalerts.server;

import com.theugry.worldalerts.WorldAlertsMod;
import com.theugry.worldalerts.api.WorldAlertOrigin;
import com.theugry.worldalerts.api.WorldAlertPublishResult;
import com.theugry.worldalerts.config.WorldAlertsServerConfig;
import com.theugry.worldalerts.network.WorldAlertPayload;
import com.theugry.worldalerts.network.WorldAlertsNetwork;
import com.theugry.worldalerts.registry.WorldAlertProfile;
import com.theugry.worldalerts.registry.WorldAlertRegistry;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Server-authoritative event validation, deduplication, rate limiting, and fanout service.
 */
public final class WorldAlertService {
    private static final Logger LOGGER = LoggerFactory.getLogger(WorldAlertsMod.MOD_ID);

    private static final Map<ResourceLocation, Long> LAST_NATURAL_MILLIS = new ConcurrentHashMap<>();
    private static final AtomicLong LAST_PREVIEW_MILLIS = new AtomicLong(0L);

    private static final AtomicLong METRIC_PUBLISHED = new AtomicLong(0L);
    private static final AtomicLong METRIC_DEDUPED = new AtomicLong(0L);
    private static final AtomicLong METRIC_RATE_LIMITED = new AtomicLong(0L);
    private static final AtomicLong METRIC_CHAT_DELIVERED = new AtomicLong(0L);

    private WorldAlertService() {
    }

    public static void resetRuntimeState() {
        LAST_NATURAL_MILLIS.clear();
        LAST_PREVIEW_MILLIS.set(0L);
    }

    public static WorldAlertPublishResult publishWorldEvent(
            MinecraftServer server,
            UUID eventId,
            ResourceLocation eventType,
            UUID encounterId,
            WorldAlertOrigin origin
    ) {
        if (server == null || !server.isRunning()) {
            return WorldAlertPublishResult.rejected(
                    WorldAlertPublishResult.Status.SERVER_NOT_READY, eventId, "Server is not running");
        }
        if (eventId == null || eventType == null || origin == null) {
            return WorldAlertPublishResult.rejected(
                    WorldAlertPublishResult.Status.INVALID_INPUT, eventId, "eventId, eventType, and origin are required");
        }
        Optional<WorldAlertProfile> maybeProfile = WorldAlertRegistry.get(eventType);
        if (maybeProfile.isEmpty()) {
            return WorldAlertPublishResult.rejected(
                    WorldAlertPublishResult.Status.UNKNOWN_EVENT_TYPE, eventId, "Event type not allowlisted: " + eventType);
        }

        WorldAlertProfile profile = maybeProfile.get();
        long nowMillis = System.currentTimeMillis();

        if (origin == WorldAlertOrigin.CONFIRMED_NATURAL_SPAWN) {
            long cooldownMillis = WorldAlertsServerConfig.NATURAL_RATE_LIMIT_SECONDS.get() * 1000L;
            Long lastSent = LAST_NATURAL_MILLIS.get(eventType);
            if (lastSent != null && (nowMillis - lastSent) < cooldownMillis) {
                METRIC_RATE_LIMITED.incrementAndGet();
                return WorldAlertPublishResult.rejected(
                        WorldAlertPublishResult.Status.RATE_LIMITED, eventId, "Profile rate-limited");
            }

            long overworldTick = server.overworld().getGameTime();
            WorldAlertDedupData dedup = WorldAlertDedupData.get(server);
            boolean recorded = dedup.markIfNew(
                    eventId,
                    overworldTick,
                    WorldAlertsServerConfig.DEDUP_RETENTION_GAME_DAYS.get(),
                    WorldAlertsServerConfig.DEDUP_MAX_ENTRIES.get()
            );
            if (!recorded) {
                METRIC_DEDUPED.incrementAndGet();
                return WorldAlertPublishResult.rejected(
                        WorldAlertPublishResult.Status.DUPLICATE_EVENT, eventId, "Event already announced");
            }
            LAST_NATURAL_MILLIS.put(eventType, nowMillis);
        }

        List<ServerPlayer> recipients = server.getPlayerList().getPlayers();
        return fanout(eventId, profile, recipients, nowMillis, true);
    }

    public static WorldAlertPublishResult previewToPlayers(
            MinecraftServer server,
            ResourceLocation eventType,
            Collection<ServerPlayer> targets,
            boolean includeChat
    ) {
        if (server == null || !server.isRunning()) {
            return WorldAlertPublishResult.rejected(
                    WorldAlertPublishResult.Status.SERVER_NOT_READY, null, "Server is not running");
        }
        if (eventType == null || targets == null || targets.isEmpty()) {
            return WorldAlertPublishResult.rejected(
                    WorldAlertPublishResult.Status.NO_RECIPIENTS, null, "No target players specified");
        }
        Optional<WorldAlertProfile> maybeProfile = WorldAlertRegistry.get(eventType);
        if (maybeProfile.isEmpty()) {
            return WorldAlertPublishResult.rejected(
                    WorldAlertPublishResult.Status.UNKNOWN_EVENT_TYPE, null, "Event type not allowlisted: " + eventType);
        }

        long nowMillis = System.currentTimeMillis();
        long throttleMillis = WorldAlertsServerConfig.PREVIEW_THROTTLE_SECONDS.get() * 1000L;
        long previous = LAST_PREVIEW_MILLIS.get();
        if (throttleMillis > 0 && (nowMillis - previous) < throttleMillis) {
            METRIC_RATE_LIMITED.incrementAndGet();
            return WorldAlertPublishResult.rejected(
                    WorldAlertPublishResult.Status.RATE_LIMITED, null, "Preview throttled");
        }
        LAST_PREVIEW_MILLIS.set(nowMillis);

        UUID previewEventId = UUID.randomUUID();
        return fanout(previewEventId, maybeProfile.get(), targets, nowMillis, includeChat);
    }

    private static WorldAlertPublishResult fanout(
            UUID eventId,
            WorldAlertProfile profile,
            Collection<ServerPlayer> recipients,
            long nowMillis,
            boolean includeChat
    ) {
        if (recipients.isEmpty()) {
            return new WorldAlertPublishResult(
                    WorldAlertPublishResult.Status.NO_RECIPIENTS, eventId, 0, 0, "No online players");
        }

        WorldAlertPayload payload = new WorldAlertPayload(
                WorldAlertPayload.PROTOCOL_VERSION,
                eventId,
                profile.id(),
                profile.themeId(),
                nowMillis,
                profile.ttlMillis()
        );

        int hudCount = 0;
        int chatCount = 0;
        for (ServerPlayer player : recipients) {
            if (player == null || player.hasDisconnected()) {
                continue;
            }
            if (WorldAlertsNetwork.sendToPlayer(player, payload)) {
                hudCount++;
            }
            if (includeChat && TheugryChatAdapter.sendSystemAlert(player, profile)) {
                chatCount++;
            }
        }

        METRIC_PUBLISHED.incrementAndGet();
        METRIC_CHAT_DELIVERED.addAndGet(chatCount);
        LOGGER.info("Published world alert {} (eventId={}) -> hud={}, chat={}",
                profile.id(), eventId, hudCount, chatCount);

        return new WorldAlertPublishResult(
                WorldAlertPublishResult.Status.PUBLISHED,
                eventId,
                hudCount,
                chatCount,
                "Delivered"
        );
    }

    public static String formatMetrics(MinecraftServer server) {
        int dedupCount = server != null ? WorldAlertDedupData.get(server).size() : 0;
        return "published=" + METRIC_PUBLISHED.get()
                + ", deduped=" + METRIC_DEDUPED.get()
                + ", rateLimited=" + METRIC_RATE_LIMITED.get()
                + ", chatLines=" + METRIC_CHAT_DELIVERED.get()
                + ", persistedDedupEntries=" + dedupCount
                + ", chatRoute=" + (TheugryChatAdapter.isEnabled() ? "theugry_system_message" : "disabled");
    }
}
