package com.hybridcpvp.base.modules;

import com.hybridcpvp.base.core.Module;

public final class PlayerModules {
    private PlayerModules() {}

    public static class AutoReplenish extends Module {
        public AutoReplenish() { super("auto-replenish", "AutoReplenish", "Refills hotbar stacks from inventory."); }
    }
    public static class FastUse extends Module {
        public FastUse() { super("fast-use", "FastUse", "Reduces item use cooldown."); }
    }
    public static class AutoTool extends Module {
        public AutoTool() { super("auto-tool", "AutoTool", "Switches to the fastest mining tool."); }
    }
    public static class XCarry extends Module {
        public XCarry() { super("xcarry", "XCarry", "Stores items in crafting slots."); }
    }
    public static class AntiHunger extends Module {
        public AntiHunger() { super("anti-hunger", "AntiHunger", "Reduces hunger drain packets."); }
    }
    public static class AutoEat extends Module {
        public AutoEat() { super("auto-eat", "AutoEat", "Eats food when hunger drops."); }
    }
    public static class ChestStealer extends Module {
        public ChestStealer() { super("chest-stealer", "ChestStealer", " loots container slots automatically."); }
    }
    public static class InventoryCleaner extends Module {
        public InventoryCleaner() { super("inventory-cleaner", "InventoryCleaner", "Drops junk items from inventory."); }
    }
    public static class AntiAim extends Module {
        public AntiAim() { super("anti-aim", "AntiAim", "Spoofs client yaw/pitch rotations."); }
    }
    public static class Blink extends Module {
        public Blink() { super("blink", "Blink", "Holds movement packets temporarily."); }
    }
}
