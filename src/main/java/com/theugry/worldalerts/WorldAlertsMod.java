package com.theugry.worldalerts;

import com.theugry.worldalerts.config.WorldAlertsClientConfig;
import com.theugry.worldalerts.config.WorldAlertsServerConfig;
import com.theugry.worldalerts.network.WorldAlertsNetwork;
import com.theugry.worldalerts.registry.ModSounds;
import com.theugry.worldalerts.server.WorldAlertService;
import com.theugry.worldalerts.server.WorldAlertsCommands;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

/**
 * Main entry point for THEUGRY World Alerts.
 * Strictly avoids referencing any client-only classes so dedicated servers load cleanly.
 */
@Mod(WorldAlertsMod.MOD_ID)
public final class WorldAlertsMod {
    public static final String MOD_ID = "theugry_world_alerts";

    public WorldAlertsMod(IEventBus modEventBus, ModContainer modContainer) {
        ModSounds.SOUND_EVENTS.register(modEventBus);
        modEventBus.addListener(WorldAlertsNetwork::registerPayloads);

        modContainer.registerConfig(ModConfig.Type.CLIENT, WorldAlertsClientConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.SERVER, WorldAlertsServerConfig.SPEC);

        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                WorldAlertsCommands.register(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((ServerStartingEvent event) ->
                WorldAlertService.resetRuntimeState());
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent event) ->
                WorldAlertService.resetRuntimeState());
    }
}
