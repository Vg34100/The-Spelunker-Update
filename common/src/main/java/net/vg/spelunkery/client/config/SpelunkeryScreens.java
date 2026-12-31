package net.vg.spelunkery.client.config;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** One place for the call that moved in 26.2 (Minecraft#setScreen became Minecraft.gui#setScreen). */
public final class SpelunkeryScreens {
    private SpelunkeryScreens() {
    }

    public static void open(Screen screen) {
        Minecraft.getInstance().setScreen(screen);
    }
}
