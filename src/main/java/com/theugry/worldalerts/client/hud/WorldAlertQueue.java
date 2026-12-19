package com.theugry.worldalerts.client.hud;

import com.theugry.worldalerts.client.audio.WorldAlertSoundPlayer;
import com.theugry.worldalerts.config.WorldAlertsClientConfig;
import com.theugry.worldalerts.network.WorldAlertPayload;
import com.theugry.worldalerts.registry.WorldAlertProfile;
import com.theugry.worldalerts.registry.WorldAlertRegistry;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;

/**
 * Client-side deduplicated, bounded queue (max 3 entries, 10s TTL, 8s menu defer).
 * Guarantees a single visible banner at a time and exact-once sound playback on OPEN.
 */
public final class WorldAlertQueue {
    public static final int MAX_QUEUE_SIZE = 3;
    public static final long MENU_DEFER_MAX_MILLIS = 8_000L;
    private static final long DEDUP_TTL_MILLIS = 60_000L;
    private static final int DEDUP_MAX_SIZE = 64;

    private static final Deque<QueuedAlert> QUEUE = new ArrayDeque<>();
    private static final Map<UUID, Long> RECENT_EVENTS = new LinkedHashMap<>();
    @Nullable
    private static ActiveAlert activeAlert = null;

    private WorldAlertQueue() {
    }

    public record QueuedAlert(
            UUID eventId,
            WorldAlertProfile profile,
            long receivedMillis,
            long expiresAtMillis,
            long menuDeferUntilMillis
    ) {
    }

    public static final class ActiveAlert {
        private final UUID eventId;
        private final WorldAlertProfile profile;
        private final long startedNanos;
        private int lockedTopY = -1;

        public ActiveAlert(UUID eventId, WorldAlertProfile profile, long startedNanos) {
            this.eventId = eventId;
            this.profile = profile;
            this.startedNanos = startedNanos;
        }

        public UUID eventId() {
            return eventId;
        }

        public WorldAlertProfile profile() {
            return profile;
        }

        public float elapsedSeconds(long nowNanos) {
            long diff = Math.max(0L, nowNanos - startedNanos);
            return diff / 1_000_000_000.0f;
        }

        public boolean isFinished(long nowNanos) {
            return elapsedSeconds(nowNanos) >= profile.totalDurationSeconds();
        }

        public int lockedTopY() {
            return lockedTopY;
        }

        public void lockTopYIfUnset(int y) {
            if (this.lockedTopY < 0) {
                this.lockedTopY = y;
            }
        }
    }

    public static synchronized void enqueue(WorldAlertPayload payload) {
        if (payload == null || payload.eventId() == null) {
            return;
        }
        long nowMillis = System.currentTimeMillis();
        pruneRecent(nowMillis);
        if (RECENT_EVENTS.containsKey(payload.eventId())) {
            return;
        }
        Optional<WorldAlertProfile> maybeProfile = WorldAlertRegistry.get(payload.eventType());
        if (maybeProfile.isEmpty()) {
            return;
        }

        RECENT_EVENTS.put(payload.eventId(), nowMillis);
        while (RECENT_EVENTS.size() > DEDUP_MAX_SIZE) {
            Iterator<UUID> it = RECENT_EVENTS.keySet().iterator();
            if (it.hasNext()) {
                it.next();
                it.remove();
            }
        }

        WorldAlertProfile profile = maybeProfile.get();

        // If HUD is disabled by user preference, still honor independent audio preference once.
        if (!WorldAlertsClientConfig.HUD_ENABLED.get()) {
            WorldAlertSoundPlayer.playBossAwaken();
            return;
        }

        long ttl = Math.clamp(payload.ttlMillis(), 1_000, 30_000);
        QueuedAlert entry = new QueuedAlert(
                payload.eventId(),
                profile,
                nowMillis,
                nowMillis + ttl,
                nowMillis + Math.min(ttl, MENU_DEFER_MAX_MILLIS)
        );

        while (QUEUE.size() >= MAX_QUEUE_SIZE) {
            QUEUE.pollFirst();
        }
        QUEUE.addLast(entry);
    }

    /**
     * Advances queue state and returns the single currently active alert (if any).
     *
     * @param screenOpen whether an interactive GUI screen is currently open
     * @param hudHidden  whether F1 (hideGui) is active
     */
    @Nullable
    public static synchronized ActiveAlert tickAndGetActive(boolean screenOpen, boolean hudHidden) {
        long nowNanos = System.nanoTime();
        long nowMillis = System.currentTimeMillis();

        if (activeAlert != null && activeAlert.isFinished(nowNanos)) {
            activeAlert = null;
        }

        if (activeAlert == null && !QUEUE.isEmpty()) {
            while (!QUEUE.isEmpty()) {
                QueuedAlert head = QUEUE.peekFirst();
                if (nowMillis > head.expiresAtMillis()) {
                    QUEUE.pollFirst();
                    continue;
                }
                if (screenOpen && nowMillis <= head.menuDeferUntilMillis()) {
                    // Defer display cleanly while user is in an interactive menu/inventory.
                    break;
                }
                if (screenOpen) {
                    // Menu defer window elapsed; drop silently rather than interrupting UI.
                    QUEUE.pollFirst();
                    continue;
                }
                QUEUE.pollFirst();
                activeAlert = new ActiveAlert(head.eventId(), head.profile(), nowNanos);
                // Audio fires exactly once at OPEN start, even if F1 hides visuals.
                WorldAlertSoundPlayer.playBossAwaken();
                break;
            }
        }

        if (hudHidden || screenOpen || !WorldAlertsClientConfig.HUD_ENABLED.get()) {
            return null;
        }
        return activeAlert;
    }

    public static synchronized void clearAll() {
        QUEUE.clear();
        activeAlert = null;
    }

    private static void pruneRecent(long nowMillis) {
        RECENT_EVENTS.entrySet().removeIf(e -> (nowMillis - e.getValue()) > DEDUP_TTL_MILLIS);
    }
}
