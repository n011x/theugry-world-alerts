package com.theugry.worldalerts.client;

import com.theugry.worldalerts.WorldAlertsMod;
import com.theugry.worldalerts.client.hud.WorldAlertHudLayer;
import com.theugry.worldalerts.client.hud.WorldAlertQueue;
import com.theugry.worldalerts.network.WorldAlertsNetwork;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client-only bootstrap. Never classloaded on dedicated servers.
 */
@EventBusSubscriber(modid = WorldAlertsMod.MOD_ID, value = Dist.CLIENT)
public final class ClientBootstrap {
    private ClientBootstrap() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        WorldAlertsNetwork.setClientReceiver(WorldAlertQueue::enqueue);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut logout) ->
                WorldAlertQueue.clearAll());
    }

    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(
                VanillaGuiLayers.BOSS_OVERLAY,
                WorldAlertHudLayer.LAYER_ID,
                new WorldAlertHudLayer()
        );
    }
}
