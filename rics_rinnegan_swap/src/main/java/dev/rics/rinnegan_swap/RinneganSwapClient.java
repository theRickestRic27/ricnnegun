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

    /** Default KP_1 = SDL scancode 89. Old jars used GLFW 321 (shows as key.keyboard.321). */
    private static final int KP_1 = 89;
    private static final int LEGACY_GLFW_KP_1 = 321;
    private static KeyMapping openConfig;
    private static boolean migratedKey;

    @Override
    public void onInitializeClient() {
        openConfig = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.rics_rinnegan_swap.config",
            InputConstants.Type.KEYBOARD,
            KP_1,
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("rics_rinnegan_swap", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!migratedKey) {
                migratedKey = true;
                var legacy = InputConstants.Type.KEYBOARD.getOrCreate(LEGACY_GLFW_KP_1);
                if (openConfig.matches(legacy) || "key.keyboard.321".equals(openConfig.saveString())) {
                    openConfig.setKey(InputConstants.Type.KEYBOARD.getOrCreate(KP_1));
                    client.options.save();
                }
            }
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
