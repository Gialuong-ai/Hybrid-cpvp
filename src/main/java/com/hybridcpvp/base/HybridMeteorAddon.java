package com.hybridcpvp.base;

import com.hybridcpvp.base.core.ConfigManager;
import com.hybridcpvp.base.core.Module;
import com.hybridcpvp.base.core.ModuleManager;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.orbit.EventHandler;

/**
 * Loaded ONLY by Meteor Client itself, through the "meteor" entrypoint
 * declared in fabric.mod.json. Fabric Loader never instantiates this class
 * on its own — only Meteor's addon loader queries that entrypoint type —
 * and Java never classloads a class nobody references. So on a game
 * without Meteor installed, this file (and every meteor-client API type it
 * imports) is simply never loaded.
 *
 * <p>That is exactly what makes the {@code modCompileOnly} dependency in
 * build.gradle safe: Meteor's classes only need to exist at <i>compile</i>
 * time to write this file against the real API, never at runtime.</p>
 *
 * <p>Each core {@link Module} is wrapped in a {@link HybridMeteorModule}
 * adapter and handed to Meteor's own module system, which then owns
 * ticking it, toggling it, and showing it in Meteor's module list, HUD and
 * bind UI. {@code HybridMod} detects Meteor is present and skips its own
 * tick loop and keybind entirely (see its javadoc), so nothing here ever
 * runs twice.</p>
 *
 * <p><b>Note:</b> Meteor's internal API (package paths, the exact
 * {@code Module}/{@code TickEvent} shape) can shift between Meteor Client
 * builds. Check this file against the meteor-client source for the
 * version pinned in {@code meteor_version} (gradle.properties) before you
 * build against a different one.</p>
 */
public class HybridMeteorAddon extends MeteorAddon {

    public static final Category CATEGORY = new Category("Hybrid CPvP");

    @Override
    public void onInitialize() {
        for (Module module : ModuleManager.get().getAll()) {
            Modules.get().add(new HybridMeteorModule(module));
        }
        // Config was already loaded by HybridMod.onInitializeClient() before
        // this entrypoint ran, so modules come in pre-restored; HybridMeteorModule
        // persists from here on whenever Meteor activates/deactivates one.
    }

    @Override
    public void onRegisterCategories() {
        Categories.add(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "com.hybridcpvp.base";
    }

    /**
     * Thin bridge: a real Meteor {@code Module} whose activate/deactivate/tick
     * just delegate to one of our core modules, so the module's own feature
     * logic stays identical between standalone and addon mode.
     */
    private static final class HybridMeteorModule extends meteordevelopment.meteorclient.systems.modules.Module {

        private final Module delegate;

        private HybridMeteorModule(Module delegate) {
            super(CATEGORY, delegate.getName(), delegate.getDescription());
            this.delegate = delegate;
        }

        @Override
        public void onActivate() {
            delegate.setEnabled(true);
            ConfigManager.get().save();
        }

        @Override
        public void onDeactivate() {
            delegate.setEnabled(false);
            ConfigManager.get().save();
        }

        @EventHandler
        private void onTick(TickEvent.Post event) {
            delegate.tick();
        }
    }
}
