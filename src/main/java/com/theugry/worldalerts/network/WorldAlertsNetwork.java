package com.theugry.worldalerts.network;

import com.theugry.worldalerts.WorldAlertsMod;
import com.theugry.worldalerts.registry.WorldAlertRegistry;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Registers the versioned, optional S2C payload channel.
 * No C2S broadcast packets exist — server is strictly authoritative.
 */
public final class WorldAlertsNetwork {
    private static final Logger LOGGER = LoggerFactory.getLogger(WorldAlertsMod.MOD_ID);
    private static volatile Consumer<WorldAlertPayload> clientReceiver = payload -> {};

    private WorldAlertsNetwork() {
    }

    /**
     * Called exclusively by client bootstrap on {@code Dist.CLIENT}.
     */
    public static void setClientReceiver(Consumer<WorldAlertPayload> receiver) {
        clientReceiver = receiver != null ? receiver : payload -> {};
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(WorldAlertsMod.MOD_ID)
                .versioned(String.valueOf(WorldAlertPayload.PROTOCOL_VERSION))
                .optional();

        registrar.playToClient(
                WorldAlertPayload.TYPE,
                WorldAlertPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (payload.protocolVersion() != WorldAlertPayload.PROTOCOL_VERSION) {
                        return;
                    }
                    if (!WorldAlertRegistry.isAllowlisted(payload.eventType())) {
                        LOGGER.debug("Ignoring non-allowlisted world alert type: {}", payload.eventType());
                        return;
                    }
                    clientReceiver.accept(payload);
                })
        );
    }

    /**
     * Sends the bounded S2C alert payload only if the target player's client negotiated the channel.
     */
    public static boolean sendToPlayer(ServerPlayer player, WorldAlertPayload payload) {
        if (player == null || player.connection == null) {
            return false;
        }
        if (!player.connection.hasChannel(WorldAlertPayload.TYPE)) {
            return false;
        }
        PacketDistributor.sendToPlayer(player, payload);
        return true;
    }
}
