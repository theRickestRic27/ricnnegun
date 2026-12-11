package dev.rics.rinnegan_swap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Client side: takes the settings of a multiplayer world and goes back to the local file on disconnect. */
public final class RinneganSwapClient implements ClientModInitializer {
    /** True while the values in memory come from a multiplayer world instead of the local file. */
    static volatile boolean fromWorld;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ConfigPacket.TYPE, (packet, context) -> {
            if (context.client().getSingleplayerServer() != null || !packet.valid()) return;
            RinneganSwapConfig.set(packet.maxDistance(), packet.maxCost(), packet.minCost(), packet.cooldownSeconds(),
                packet.playerDelaySeconds(), packet.allowPlayerSwap());
            fromWorld = true;
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            if (!fromWorld) return;
            fromWorld = false;
            RinneganSwapConfig.load();
        });
    }
}
