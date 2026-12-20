package com.hybridcpvp.base.modules;

import com.hybridcpvp.base.core.Module;

public final class RenderModules {
    private RenderModules() {}

    public static class ESP extends Module {
        public ESP() { super("esp", "ESP", "Highlights entities through walls."); }
    }
    public static class HoleESP extends Module {
        public HoleESP() { super("hole-esp", "HoleESP", "Renders safe obsidian/bedrock holes."); }
    }
    public static class Nametags extends Module {
        public Nametags() { super("nametags", "Nametags", "Draws scaled player tags and gear."); }
    }
    public static class Tracers extends Module {
        public Tracers() { super("tracers", "Tracers", "Draws lines toward target players."); }
    }
    public static class Fullbright extends Module {
        public Fullbright() { super("fullbright", "Fullbright", "Maximizes gamma/light level."); }
    }
    public static class NoRender extends Module {
        public NoRender() { super("no-render", "NoRender", "Skips heavy particles or overlays."); }
    }
    public static class Freecam extends Module {
        public Freecam() { super("freecam", "Freecam", "Detaches camera for scouting."); }
    }
    public static class Trajectories extends Module {
        public Trajectories() { super("trajectories", "Trajectories", "Previews projectile flight paths."); }
    }
}
