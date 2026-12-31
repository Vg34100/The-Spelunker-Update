package net.vg.spelunkery.fabric.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.vg.spelunkery.client.config.SpelunkeryConfigScreen;

/** Mod Menu's config button. Only loaded when Mod Menu is installed. */
public class SpelunkeryModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return SpelunkeryConfigScreen::new;
    }
}
