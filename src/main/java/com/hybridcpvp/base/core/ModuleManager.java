package com.hybridcpvp.base.core;

import com.hybridcpvp.base.modules.AhSniperModule;
import com.hybridcpvp.base.modules.AutoArmor;
import com.hybridcpvp.base.modules.AutoBuildModule;
import com.hybridcpvp.base.modules.AutoEZ;
import com.hybridcpvp.base.modules.AutoPopTotem;
i​mport com.hybridcpvp.base.modules.CombatModules;
import com.hybridcpvp.base.modules.MovementModules;
import com.hybridcpvp.base.modules.PlayerModules;
import com.hybridcpvp.base.modules.RenderModules;
import com.hybridcpvp.base.modules.Velocity;
import com.hybridcpvp.base.modules.WorldModules;
import com.hybridcpvp.base.modules.​PacketMine;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class ModuleManager {

    private static final ModuleManager INSTANCE = new ModuleManager();

    private final Map<String, Module> modules = new LinkedHashMap<>();
    private boolean defaultsRegistered = false;

    private ModuleManager() {
    }

    public static ModuleManager get() {
        return INSTANCE;
    }

    public void register(Module module) {
        Objects.requireNonNull(module, "module");
        modules.put(module.getId(), module);
    }

    public Module getById(String id) {
        return modules.get(id);
    }

    public Collection<Module> getAll() {
        return Collections.unmodifiableCollection(modules.values());
    }

    public void registerDefaults() {
        if (defaultsRegistered) return;
        defaultsRegistered = true;

        // 7 module c贸 logic s岷祅
        register(new AutoEZ());
        register(new SongModule());
        register(new AutoPopTotem());
        register(new AutoArmor());
        register(new Velocity());
        register(new AutoBuildModule());
        register(new AhSniperModule());

        // Nh贸m Combat (10)
        register(new CombatModules.CrystalAura());
        register(new CombatModules.AutoTotem());
        register(new CombatModules.AnchorMacro());
        register(new CombatModules.Surround());
        register(new CombatModules.AutoTrap());
        register(new CombatModules.AutoWeb());
        register(new CombatModules.AutoHitCrystal());
        register(new CombatModules.KillAura());
        register(new CombatModules.Criticals());
        register(new CombatModules.Offhand());

        // Nh贸m Movement (8)
        register(new MovementModules.Phase());
        register(new MovementModules.PacketFly());
        register(new MovementModules.Sprint());
        register(new MovementModules.NoSlow());
        register(new MovementModules.Step());
        register(new MovementModules.SafeWalk());
        register(new MovementModules.ElytraFly());
        register(new MovementModules.ReverseStep());

        // Nh贸m Player (10)
        register(new PlayerModules.AutoReplenish());
        register(new PlayerModules.FastUse());
        register(new PlayerModules.AutoTool());
        register(new PlayerModules.XCarry());
        register(new PlayerModules.AntiHunger());
        register(new PlayerModules.AutoEat());
        register(new PlayerModules.ChestStealer());
        register(new PlayerModules.InventoryCleaner());
        register(new PlayerModules.AntiAim());
        register(new PlayerModules.Blink());

        // Nh贸m Render (8)
        register(new RenderModules.ESP());
        register(new RenderModules.HoleESP());
        register(new RenderModules.Nametags());
        register(new RenderModules.Tracers());
        register(new RenderModules.Fullbright());
        register(new RenderModules.NoRender());
        register(new RenderModules.Freecam());
        register(new RenderModules.Trajectories());

        // Nh贸m World (8)
        register(new WorldModules.Scaffold());
        register(new WorldModules.Timer());
        register(new WorldModules.AutoMine());
        register(new WorldModules.Nuker());
        register(new WorldModules.PacketMine());
        register(new WorldModules.XRay());
        register(new WorldModules.AutoSign());
        register(new WorldModules.ShulkerViewer());
    }

    public void tick() {
        for (Module module : modules.values()) {
            if (module.isEnabled()) {
                module.tick();
            }
        }
    }
}
module.tick();
            }
        }
    }
}
