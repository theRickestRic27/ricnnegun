package dev.rics.rinnegan_swap;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Own Mod Menu entrypoint so the config screen shows in Mod Menu regardless of Common Lib factory wiring. */
public final class RinneganSwapModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return RinneganSwapConfigScreen::new;
    }
}
