package com.theugry.worldalerts;

import static org.junit.jupiter.api.Assertions.*;

import com.theugry.worldalerts.api.WorldAlertsApi;
import com.theugry.worldalerts.client.hud.WorldAlertHudLayer;
import com.theugry.worldalerts.network.WorldAlertPayload;
import com.theugry.worldalerts.registry.WorldAlertProfile;
import com.theugry.worldalerts.registry.WorldAlertRegistry;
import com.theugry.worldalerts.server.WorldAlertDedupData;
import io.netty.buffer.Unpooled;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

class WorldAlertsCoreTest {

    @Test
    void stableEventIdIsDeterministic() {
        UUID encounter = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID first = WorldAlertsApi.computeStableEventId(encounter, WorldAlertRegistry.MALEFICENT_SPAWN_ID);
        UUID second = WorldAlertsApi.computeStableEventId(encounter, WorldAlertRegistry.MALEFICENT_SPAWN_ID);
        assertEquals(first, second);
    }

    @Test
    void payloadRoundTripAndProtocolValidation() {
        UUID eventId = UUID.randomUUID();
        WorldAlertPayload original = new WorldAlertPayload(
                WorldAlertPayload.PROTOCOL_VERSION,
                eventId,
                WorldAlertRegistry.MALEFICENT_SPAWN_ID,
                WorldAlertRegistry.THEME_ARCANE_VIOLET,
                1766154000000L,
                10_000
        );

        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        WorldAlertPayload.STREAM_CODEC.encode(buf, original);
        WorldAlertPayload decoded = WorldAlertPayload.STREAM_CODEC.decode(buf);

        assertEquals(original, decoded);

        FriendlyByteBuf badBuf = new FriendlyByteBuf(Unpooled.buffer());
        badBuf.writeVarInt(99);
        assertThrows(IllegalArgumentException.class, () -> WorldAlertPayload.STREAM_CODEC.decode(badBuf));
    }

    @Test
    void dedupRejectsDuplicatesAndRespectsRetentionWindow() {
        WorldAlertDedupData dedup = new WorldAlertDedupData();
        UUID id = UUID.randomUUID();

        assertTrue(dedup.markIfNew(id, 1000L, 10, 64));
        assertFalse(dedup.markIfNew(id, 2000L, 10, 64));
        // After > 10 game days (240,000 ticks), entry expires
        assertTrue(dedup.markIfNew(id, 250_000L, 10, 64));
    }

    @Test
    void motionCurveMatchesSpecTimingsAndReducedMotion() {
        WorldAlertProfile p = WorldAlertRegistry.MALEFICENT_SPAWN;

        // Mid-open: unfolding from center
        WorldAlertHudLayer.MotionState midOpen = WorldAlertHudLayer.computeMotion(0.3f, p, false);
        assertTrue(midOpen.widthFactor() > 0.5f && midOpen.widthFactor() < 1.0f);

        // Hold: full width & full alpha
        WorldAlertHudLayer.MotionState hold = WorldAlertHudLayer.computeMotion(2.0f, p, false);
        assertEquals(1.0f, hold.widthFactor(), 1e-4f);
        assertEquals(1.0f, hold.contentAlpha(), 1e-4f);

        // Close: content fades before container collapses completely
        WorldAlertHudLayer.MotionState closeMid = WorldAlertHudLayer.computeMotion(4.6f + 0.4f, p, false);
        assertEquals(0.0f, closeMid.contentAlpha(), 1e-4f);
        assertTrue(closeMid.widthFactor() > 0.5f);

        // Reduced motion: full width throughout, fade-only
        WorldAlertHudLayer.MotionState reducedOpen = WorldAlertHudLayer.computeMotion(0.3f, p, true);
        assertEquals(1.0f, reducedOpen.widthFactor(), 1e-4f);
        assertTrue(reducedOpen.contentAlpha() > 0.0f && reducedOpen.contentAlpha() < 1.0f);

        // Finished
        WorldAlertHudLayer.MotionState done = WorldAlertHudLayer.computeMotion(6.0f, p, false);
        assertEquals(0.0f, done.frameAlpha(), 1e-4f);
    }
}
