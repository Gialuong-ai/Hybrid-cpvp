package com.hybridcpvp.base.modules;

import com.hybridcpvp.base.core.Module;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SongModule extends Module {
    private final List<Path> playlist = new ArrayList<>();
    private int currentIndex = 0;
    private boolean paused = false;

    public SongModule() {
        super("song", "Song", "Plays .ogg tracks from config/hybrid-cpvp/songs/.");
    }

    @Override
    protected void onEnable() {
        reloadSongs();
        paused = false;
        playCurrent();
    }

    @Override
    protected void onDisable() {
        stopAudio();
    }

    public void reloadSongs() {
        playlist.clear();
        Path folder = FabricLoader.getInstance()
                .getConfigDir()
                .resolve("hybrid-cpvp/songs");
        try {
            Files.createDirectories(folder);
            try (var stream = Files.list(folder)) {
                stream.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().toLowerCase().endsWith(".ogg"))
                        .sorted(Comparator.comparing(p -> p.getFileName().toString().toLowerCase()))
                        .forEach(playlist::add);
            }
        } catch (IOException ignored) {
        }
        if (currentIndex >= playlist.size()) {
            currentIndex = 0;
        }
    }

    public void nextTrack() {
        if (playlist.isEmpty()) return;
        currentIndex = (currentIndex + 1) % playlist.size();
        playCurrent();
    }

    public void prevTrack() {
        if (playlist.isEmpty()) return;
        currentIndex = (currentIndex - 1 + playlist.size()) % playlist.size();
        playCurrent();
    }

    public void togglePause() {
        paused = !paused;
    }

    private void playCurrent() {
        if (playlist.isEmpty()) return;
        Path current = playlist.get(currentIndex);
    }

    private void stopAudio() {
        paused = false;
    }
}
