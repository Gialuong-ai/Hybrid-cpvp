package com.hybridcpvp.base.modules;

import com.hybridcpvp.base.core.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class AutoEZ extends Module {
    private double range = 5.0; // min 1.0, max 25.0
    private String message = "ez";
    private final Set<UUID> trackedInRange = new HashSet<>();

    public AutoEZ() {
        super("auto-ez", "AutoEZ", "Sends a message when a nearby player dies.");
    }

    public void setRange(double range) {
        this.range = Math.max(1.0, Math.min(25.0, range));
    }

    public void setMessage(String message) {
        if (message != null && !message.isBlank()) {
            this.message = message;
        }
    }

    @Override
    protected void onDisable() {
        trackedInRange.clear();
    }

    @Override
    public void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        Set<UUID> currentNear = new HashSet<>();
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player) continue;
            if (player.distanceTo(mc.player) <= range) {
                currentNear.add(player.getUuid());
                if (!player.isAlive() && trackedInRange.contains(player.getUuid())) {
                    sendEz(mc, player.getName().getString());
                    trackedInRange.remove(player.getUuid());
                }
            }
        }
        trackedInRange.retainAll(currentNear);
        trackedInRange.addAll(currentNear);
    }

    private void sendEz(MinecraftClient mc, String targetName) {
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        String text = message.replace("{name}", targetName).trim();
        if (text.isEmpty()) return;
        if (text.startsWith("/")) {
            mc.getNetworkHandler().sendChatCommand(text.substring(1));
        } else {
            mc.getNetworkHandler().sendChatMessage(text);
        }
    }
}
