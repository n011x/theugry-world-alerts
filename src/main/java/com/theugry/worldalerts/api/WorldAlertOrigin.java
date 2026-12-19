package com.theugry.worldalerts.api;

/**
 * Origin of a world alert publication request.
 */
public enum WorldAlertOrigin {
    /**
     * Confirmed natural boss encounter spawn after durable encounter registration.
     */
    CONFIRMED_NATURAL_SPAWN,

    /**
     * Operator-triggered preview (never spawns entities, never persisted to natural dedup).
     */
    OPERATOR_PREVIEW
}
