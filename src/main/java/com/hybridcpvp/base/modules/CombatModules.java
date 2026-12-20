package com.hybridcpvp.base.modules;

import com.hybridcpvp.base.core.Module;

public final class CombatModules {
    private CombatModules() {}

    public static class CrystalAura extends Module {
        public CrystalAura() { super("crystal-aura", "CrystalAura", "Places and detonates end crystals."); }
    }
    public static class AutoTotem extends Module {
        public AutoTotem() { super("auto-totem", "AutoTotem", "Keeps totems in offhand or active slot."); }
    }
    public static class AnchorMacro extends Module {
        public AnchorMacro() { super("anchor-macro", "AnchorMacro", "Charges and detonates respawn anchors."); }
    }
    public static class Surround extends Module {
        public Surround() { super("surround", "Surround", "Protects feet with obsidian blocks."); }
    }
    public static class AutoTrap extends Module {
        public AutoTrap() { super("auto-trap", "AutoTrap", "Traps nearby targets in blocks."); }
    }
    public static class AutoWeb extends Module {
        public AutoWeb() { super("auto-web", "AutoWeb", "Places cobwebs on enemy feet."); }
    }
    public static class AutoHitCrystal extends Module {
        public AutoHitCrystal() { super("auto-hit-crystal", "AutoHitCrystal", "Hits crystals right after placing."); }
    }
    public static class KillAura extends Module {
        public KillAura() { super("kill-aura", "KillAura", "Attacks nearby entities automatically."); }
    }
    public static class Criticals extends Module {
        public Criticals() { super("criticals", "Criticals", "Forces critical hits on attacks."); }
    }
    public static class Offhand extends Module {
        public Offhand() { super("offhand", "Offhand", "Manages offhand items by combat state."); }
    }
}
