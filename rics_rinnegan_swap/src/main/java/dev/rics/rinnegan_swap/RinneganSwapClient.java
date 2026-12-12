package dev.rics.rinnegan_swap;

import com.mojang.blaze3d.platform.InputConstants;
import dev.rics.common_lib.client.ConfigKeybinds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;

/**
 * Client side: config keybind via Ric's Common Lib (Mod Menu factories come from the lib).
 * One-shot migration from the old GLFW 321 binding to SDL Keypad 1.
 */
public final class RinneganSwapClient implements ClientModInitializer {
    private static final int LEGACY_GLFW_KP_1 = 321;
    private static boolean migratedKey;

    @Override
    public void onInitializeClient() {
        ConfigKeybinds.registerOpenConfig(
            "rics_rinnegan_swap",
            ConfigKeybinds.KP_1,
            RinneganSwapConfigScreen::new);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (migratedKey) return;
            migratedKey = true;
            KeyMapping key = KeyMapping.get("key.rics_rinnegan_swap.config");
            if (key == null) return;
            var legacy = InputConstants.Type.KEYBOARD.getOrCreate(LEGACY_GLFW_KP_1);
            if (key.matches(legacy) || "key.keyboard.321".equals(key.saveString())) {
                key.setKey(InputConstants.Type.KEYBOARD.getOrCreate(ConfigKeybinds.KP_1));
                client.options.save();
            }
        });
    }
}
