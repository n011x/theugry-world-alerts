package com.theugry.worldalerts.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server-side deduplication, rate-limit, and chat route configuration.
 */
public final class WorldAlertsServerConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue CHAT_DELIVERY_ENABLED;
    public static final ModConfigSpec.IntValue DEDUP_RETENTION_GAME_DAYS;
    public static final ModConfigSpec.IntValue DEDUP_MAX_ENTRIES;
    public static final ModConfigSpec.IntValue NATURAL_RATE_LIMIT_SECONDS;
    public static final ModConfigSpec.IntValue PREVIEW_THROTTLE_SECONDS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("chat");
        CHAT_DELIVERY_ENABLED = builder
                .comment("Deliver one localized system chat line per confirmed world event via verified THEUGRY system route.")
                .define("enabled", true);
        builder.pop();

        builder.push("dedup");
        DEDUP_RETENTION_GAME_DAYS = builder
                .comment("How many Minecraft game days (24000 ticks/day) to retain announced natural event IDs.")
                .defineInRange("retentionGameDays", 10, 1, 60);
        DEDUP_MAX_ENTRIES = builder
                .comment("Maximum number of persisted event IDs kept in SavedData.")
                .defineInRange("maxEntries", 512, 32, 4096);
        builder.pop();

        builder.push("rateLimit");
        NATURAL_RATE_LIMIT_SECONDS = builder
                .comment("Minimum seconds between natural broadcasts of the same event profile.")
                .defineInRange("naturalSeconds", 30, 1, 3600);
        PREVIEW_THROTTLE_SECONDS = builder
                .comment("Minimum seconds between operator preview invocations.")
                .defineInRange("previewSeconds", 2, 0, 60);
        builder.pop();

        SPEC = builder.build();
    }

    private WorldAlertsServerConfig() {
    }
}
