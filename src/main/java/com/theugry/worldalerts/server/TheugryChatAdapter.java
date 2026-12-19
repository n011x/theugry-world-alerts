package com.theugry.worldalerts.server;

import com.theugry.worldalerts.WorldAlertsMod;
import com.theugry.worldalerts.config.WorldAlertsServerConfig;
import com.theugry.worldalerts.registry.WorldAlertProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Verified single server-side chat delivery route for THEUGRY.
 * <p>
 * Audited against {@code theugry/guard/Chat.java} and {@code ChatDelivery.java}:
 * THEUGRY Guard's {@code ChatDelivery} mixin only intercepts player-authored signed chat
 * ({@code PlayerList.broadcastChatMessage}). All server-generated system notices in THEUGRY
 * use {@link ServerPlayer#sendSystemMessage(Component, boolean)} with {@code overlay = false}.
 * <p>
 * This delivers exactly one localized system line into the player's chat history, without
 * player impersonation, duplicate prefixes, coordinates, or secondary audio triggers, while
 * respecting vanilla/THEUGRY chat visibility and mute settings.
 */
public final class TheugryChatAdapter {
    private static final Logger LOGGER = LoggerFactory.getLogger(WorldAlertsMod.MOD_ID);
    private static volatile long lastErrorLogMillis = 0L;

    private TheugryChatAdapter() {
    }

    public static boolean isEnabled() {
        return WorldAlertsServerConfig.CHAT_DELIVERY_ENABLED.get();
    }

    public static boolean sendSystemAlert(ServerPlayer player, WorldAlertProfile profile) {
        if (player == null || profile == null || !isEnabled()) {
            return false;
        }
        try {
            MutableComponent message = Component.translatable(profile.chatTranslationKey())
                    .withStyle(Style.EMPTY.withColor(profile.titleColorRgb()));
            // overlay = false -> routes cleanly to chat box & history, never actionbar, no sound trigger.
            player.sendSystemMessage(message, false);
            return true;
        } catch (RuntimeException ex) {
            long now = System.currentTimeMillis();
            if (now - lastErrorLogMillis > 30_000L) {
                lastErrorLogMillis = now;
                LOGGER.warn("Failed to deliver world alert chat line for {}: {}", profile.id(), ex.getMessage());
            }
            return false;
        }
    }
}
