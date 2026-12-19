package com.theugry.worldalerts.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Client-side accessibility, audio, and HUD preferences.
 * Always respects vanilla Master Volume and F1 (hideGui).
 */
public final class WorldAlertsClientConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue HUD_ENABLED;
    public static final ModConfigSpec.BooleanValue SOUND_ENABLED;
    public static final ModConfigSpec.DoubleValue SOUND_VOLUME;
    public static final ModConfigSpec.BooleanValue REDUCED_MOTION;
    public static final ModConfigSpec.DoubleValue HUD_TOP_INSET_FRACTION;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("hud");
        HUD_ENABLED = builder
                .comment("Show the animated upper-center World Alerts HUD banner.")
                .define("enabled", true);
        REDUCED_MOTION = builder
                .comment("Use fade-only animation instead of horizontal unfold/collapse.")
                .define("reducedMotion", false);
        HUD_TOP_INSET_FRACTION = builder
                .comment("Default top vertical inset as a fraction of viewport height (0.025..0.04 per v0.4 spec).")
                .defineInRange("topInsetFraction", 0.032, 0.020, 0.160);
        builder.pop();

        builder.push("audio");
        SOUND_ENABLED = builder
                .comment("Play the unified magical boss-awakening sound cue once when an alert opens.")
                .define("enabled", true);
        SOUND_VOLUME = builder
                .comment("Relative volume (0.0..1.0) within vanilla Master volume. Never forces volume.")
                .defineInRange("volume", 0.35, 0.0, 1.0);
        builder.pop();

        SPEC = builder.build();
    }

    private WorldAlertsClientConfig() {
    }
}
