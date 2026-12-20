package com.hybridcpvp.base.modules;

import com.hybridcpvp.base.core.Module;

public final class MovementModules {
    private MovementModules() {}

    public static class Phase extends Module {
        public Phase() { super("phase", "Phase", "Clips through thin blocks or walls."); }
    }
    public static class PacketFly extends Module {
        public PacketFly() { super("packet-fly", "PacketFly", "Packet-based movement flight."); }
    }
    public static class Sprint extends Module {
        public Sprint() { super("sprint", "Sprint", "Maintains sprint state while moving."); }
    }
    public static class NoSlow extends Module {
        public NoSlow() { super("no-slow", "NoSlow", "Reduces slowdown from items and webs."); }
    }
    public static class Step extends Module {
        public Step() { super("step", "Step", "Steps up blocks above one block height."); }
    }
    public static class SafeWalk extends Module {
        public SafeWalk() { super("safe-walk", "SafeWalk", "Prevents walking off ledges."); }
    }
    public static class ElytraFly extends Module {
        public ElytraFly() { super("elytra-fly", "ElytraFly", "Assists elytra flight control."); }
    }
    public static class ReverseStep extends Module {
        public ReverseStep() { super("reverse-step", "ReverseStep", "Pulls downward onto ledges faster."); }
    }
}
