package dev.rics.rinnegan_swap;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

/** Client side: config keybind, world settings sync, local file on disconnect. */
public final class RinneganSwapClient implements ClientModInitializer {
    /** True while the values in memory come from a multiplayer world instead of the local file. */
    static volatile boolean fromWorld;

    /** Default KP_1 (321) per config-open-keybind.mdc. */
    private static KeyMapping openConfig;

    @Override
    public void onInitializeClient() {
        openConfig = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.rics_rinnegan_swap.config",
            InputConstants.Type.KEYBOARD,
            321,
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("rics_rinnegan_swap", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openConfig.consumeClick()) {
                client.gui.setScreen(new RinneganSwapConfigScreen(client.gui.screen()));
            }
        });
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
