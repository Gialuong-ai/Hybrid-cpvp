package com.hybridcpvp.base;

import com.hybridcpvp.base.core.ConfigManager;
import com.hybridcpvp.base.core.ModuleManager;
import com.hybridcpvp.base.gui.CompactScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Always-loaded standalone entrypoint. Fabric Loader starts this on every
 * launch, Meteor Client installed or not.
 *
 * <p>The split that makes dual-mode work happens inside
 * {@link #onInitializeClient()}: module registration and config loading
 * always run here, but the standalone tick loop and keybind are only
 * registered when Meteor Client is <b>not</b> loaded. When it is,
 * {@code HybridMeteorAddon} — loaded separately through the "meteor"
 * entrypoint in fabric.mod.json, and only ever touched by Meteor itself —
 * takes over driving the exact same {@link ModuleManager} instead, so no
 * tick loop and no keybind are ever registered twice.</p>
 */
public class HybridMod implements ClientModInitializer {

    public static final String MOD_ID = "hybrid-cpvp-base";
    public static final String METEOR_MOD_ID = "meteor-client";

    private static KeyBinding openScreenKey;

    @Override
    public void onInitializeClient() {
        // Runs in both modes: the same Module instances get reused whether
        // Meteor ends up driving them or we do ourselves below.
        registerModules();
        ConfigManager.get().load();

        if (FabricLoader.getInstance().isModLoaded(METEOR_MOD_ID)) {
            // HybridMeteorAddon owns ticking, toggling and UI from here on.
            return;
        }

        registerStandaloneTickLoop();
        registerStandaloneKeybind();
    }

    /**
     * Register every module your addon provides here, e.g.:
     * {@code ModuleManager.get().register(new YourModule());}
     * This scaffold intentionally ships with none — it's the plumbing, not
     * the features.
     */
    private void registerModules() {
        // ModuleManager.get().register(new YourModule());
    }

    private void registerStandaloneTickLoop() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> ModuleManager.get().tick());
    }

    private void registerStandaloneKeybind() {
        openScreenKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key." + MOD_ID + ".open_screen",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category." + MOD_ID
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openScreenKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new CompactScreen());
                }
            }
        });
    }
}
