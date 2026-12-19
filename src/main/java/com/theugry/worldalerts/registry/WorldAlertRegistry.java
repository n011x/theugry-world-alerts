package com.theugry.worldalerts.registry;

import com.theugry.worldalerts.WorldAlertsMod;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceLocation;

/**
 * Allowlisted catalog of world alert profiles.
 * MVP ships with a single active profile: {@link #MALEFICENT_SPAWN_ID}.
 */
public final class WorldAlertRegistry {
    public static final ResourceLocation THEME_ARCANE_VIOLET =
            ResourceLocation.fromNamespaceAndPath(WorldAlertsMod.MOD_ID, "arcane_violet");

    public static final ResourceLocation MALEFICENT_SPAWN_ID =
            ResourceLocation.fromNamespaceAndPath(WorldAlertsMod.MOD_ID, "maleficent_spawn");

    public static final WorldAlertProfile MALEFICENT_SPAWN = new WorldAlertProfile(
            MALEFICENT_SPAWN_ID,
            THEME_ARCANE_VIOLET,
            "event.theugry_world_alerts.maleficent_spawn.title",
            "event.theugry_world_alerts.maleficent_spawn.subtitle",
            "event.theugry_world_alerts.maleficent_spawn.chat",
            ResourceLocation.fromNamespaceAndPath(WorldAlertsMod.MOD_ID, "textures/gui/bosses/maleficent.png"),
            0xD81C1726, // dark translucent charcoal-plum fill
            0xFF766494, // muted lavender-purple outer frame
            0xB02B223A, // subtle inner rim
            0xFFD4C2EE, // light lavender corner pixel accents
            0xD4B8F8,   // soft purple title
            0xE6E2F0,   // light cool subtitle
            0x9B6CE8,   // restrained violet icon reveal glow
            0.6f,       // OPEN
            4.0f,       // HOLD
            1.0f,       // CLOSE
            10_000      // 10s TTL
    );

    private static final Map<ResourceLocation, WorldAlertProfile> PROFILES = new ConcurrentHashMap<>();

    static {
        PROFILES.put(MALEFICENT_SPAWN.id(), MALEFICENT_SPAWN);
    }

    private WorldAlertRegistry() {
    }

    /**
     * Registers an additional allowlisted profile (for future bosses).
     * Existing IDs cannot be overwritten silently.
     */
    public static boolean register(WorldAlertProfile profile) {
        if (profile == null || profile.id() == null) {
            return false;
        }
        return PROFILES.putIfAbsent(profile.id(), profile) == null;
    }

    public static Optional<WorldAlertProfile> get(ResourceLocation id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(PROFILES.get(id));
    }

    public static boolean isAllowlisted(ResourceLocation id) {
        return id != null && PROFILES.containsKey(id);
    }

    public static Collection<WorldAlertProfile> all() {
        return Collections.unmodifiableCollection(PROFILES.values());
    }
}
