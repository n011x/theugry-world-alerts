package com.theugry.worldalerts.server;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Bounded, persisted deduplication ledger stored in Overworld {@code DimensionDataStorage}.
 * Guarantees chunk reloads, dimension transitions, and server restarts never replay
 * an already-announced natural world event.
 */
public final class WorldAlertDedupData extends SavedData {
    public static final String DATA_NAME = "theugry_world_alerts_dedup";
    public static final long TICKS_PER_GAME_DAY = 24_000L;

    private final LinkedHashMap<UUID, Long> announcedTicks = new LinkedHashMap<>();

    public WorldAlertDedupData() {
    }

    public static WorldAlertDedupData get(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        return overworld.getDataStorage().computeIfAbsent(
                new Factory<>(WorldAlertDedupData::new, WorldAlertDedupData::load),
                DATA_NAME
        );
    }

    /**
     * Records an event ID if not already present (within retention window).
     *
     * @return {@code true} if newly recorded (eligible to publish), {@code false} if duplicate.
     */
    public synchronized boolean markIfNew(UUID eventId, long currentGameTick, int retentionGameDays, int maxEntries) {
        prune(currentGameTick, retentionGameDays, maxEntries);
        if (announcedTicks.containsKey(eventId)) {
            return false;
        }
        announcedTicks.put(eventId, currentGameTick);
        enforceCap(maxEntries);
        setDirty();
        return true;
    }

    public synchronized boolean contains(UUID eventId) {
        return announcedTicks.containsKey(eventId);
    }

    public synchronized int size() {
        return announcedTicks.size();
    }

    private void prune(long currentGameTick, int retentionGameDays, int maxEntries) {
        long maxAgeTicks = Math.max(1L, retentionGameDays) * TICKS_PER_GAME_DAY;
        boolean changed = false;
        Iterator<Map.Entry<UUID, Long>> it = announcedTicks.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Long> entry = it.next();
            long age = currentGameTick - entry.getValue();
            if (age > maxAgeTicks || age < -TICKS_PER_GAME_DAY) {
                it.remove();
                changed = true;
            }
        }
        if (enforceCap(maxEntries) || changed) {
            setDirty();
        }
    }

    private boolean enforceCap(int maxEntries) {
        int limit = Math.max(16, maxEntries);
        boolean removed = false;
        Iterator<UUID> it = announcedTicks.keySet().iterator();
        while (announcedTicks.size() > limit && it.hasNext()) {
            it.next();
            it.remove();
            removed = true;
        }
        return removed;
    }

    @Override
    public synchronized CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, Long> entry : announcedTicks.entrySet()) {
            CompoundTag item = new CompoundTag();
            item.putUUID("id", entry.getKey());
            item.putLong("tick", entry.getValue());
            list.add(item);
        }
        tag.put("entries", list);
        return tag;
    }

    public static WorldAlertDedupData load(CompoundTag tag, HolderLookup.Provider registries) {
        WorldAlertDedupData data = new WorldAlertDedupData();
        ListTag list = tag.getList("entries", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag item = list.getCompound(i);
            if (item.hasUUID("id")) {
                data.announcedTicks.put(item.getUUID("id"), item.getLong("tick"));
            }
        }
        return data;
    }
}
