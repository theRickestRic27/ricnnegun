package dev.rics.rinnegan_swap;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Registers the config screen with Mod Menu. Only loaded when Mod Menu is installed. */
public final class RinneganSwapModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return RinneganSwapConfigScreen::new;
    }
}
