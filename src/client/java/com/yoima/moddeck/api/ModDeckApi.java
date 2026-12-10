package com.yoima.moddeck.api;

import com.yoima.moddeck.client.screen.ModListScreen;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Client entry point for direct navigation from Mod Menu, commands, hubs, or a mod's own UI. */
public final class ModDeckApi {
    private ModDeckApi() {}

    public static Screen createConfigScreen(String modId, Screen parentScreen) {
        ConfigRegistry.get(Objects.requireNonNull(modId, "modId")).orElseThrow(() ->
                new IllegalArgumentException("No Mod Deck config is registered for " + modId));
        return new ModListScreen(parentScreen, modId);
    }

    public static Screen createConfigScreen(ConfigRoute route, Screen parentScreen) {
        ConfigDefinition definition = ConfigRegistry.get(Objects.requireNonNull(route, "route")).orElseThrow(() ->
                new IllegalArgumentException("No Mod Deck config is registered for route " + route));
        return new ModListScreen(parentScreen, definition.modId());
    }

    public static void openConfigScreen(String modId, Screen parentScreen) {
        Minecraft.getInstance().setScreenAndShow(createConfigScreen(modId, parentScreen));
    }

    public static void openConfigScreen(ConfigRoute route, Screen parentScreen) {
        Minecraft.getInstance().setScreenAndShow(createConfigScreen(route, parentScreen));
    }

    /**
     * Refreshes the currently open Mod Deck config screen after its definition is replaced, for
     * example with {@code ConfigScreenApi.registerOrReplace(newDefinition)}. Call this after
     * registering the replacement to rebuild the selected screen in place while preserving its
     * parent and compatible UI state.
     *
     * <p>If called off the client render thread, the refresh is scheduled and this method returns
     * {@code true} to indicate that it was scheduled. On the render thread it returns {@code true}
     * only when the matching Mod Deck screen was refreshed.
     *
     * @param modId the mod whose currently open config screen should be refreshed
     * @return whether the screen was refreshed or the refresh was scheduled
     * @throws NullPointerException if {@code modId} is {@code null}
     */
    public static boolean refreshConfigScreen(String modId) {
        String id = Objects.requireNonNull(modId, "modId");
        Minecraft minecraft = Minecraft.getInstance();
        if (!minecraft.isSameThread()) {
            minecraft.execute(() -> refreshConfigScreen(id));
            return true;
        }
        Screen screen = minecraft.gui.screen();
        return screen instanceof ModListScreen modListScreen && modListScreen.refreshIfShowing(id);
    }
}
