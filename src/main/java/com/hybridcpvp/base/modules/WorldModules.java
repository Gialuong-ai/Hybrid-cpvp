package com.hybridcpvp.base.modules;

import com.hybridcpvp.base.core.Module;

public final class WorldModules {
    private WorldModules() {}

    public static class Scaffold extends Module {
        public Scaffold() { super("scaffold", "Scaffold", "Places blocks beneath the player."); }
    }
    public static class Timer extends Module {
        public Timer() { super("timer", "Timer", "Scales client tick speed."); }
    }
    public static class AutoMine extends Module {
        public AutoMine() { super("auto-mine", "AutoMine", "Mines targeted blocks in range."); }
    }
    public static class Nuker extends Module {
        public Nuker() { super("nuker", "Nuker", "Breaks blocks in a radius."); }
    }
    public static class PacketMine extends Module {
        public PacketMine() { super("packet-mine", "PacketMine", "Mines blocks using packet progress."); }
    }
    public static class XRay extends Module {
        public XRay() { super("xray", "XRay", "Filters visible blocks to ores."); }
    }
    public static class AutoSign extends Module {
        public AutoSign() { super("auto-sign", "AutoSign", "Fills sign lines automatically."); }
    }
    public static class ShulkerViewer extends Module {
        public ShulkerViewer() { super("shulker-viewer", "ShulkerViewer", "Previews shulker contents in tooltips."); }
    }
}
