package com.hybridcpvp.base.modules;

import com.hybridcpvp.base.core.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;

public class AutoPopTotem extends Module {
    private double range = 5.0; // min 1.0, max 25.0
    private String message = "pop totem {name}";

    public AutoPopTotem() {
        super("auto-pop-totem", "AutoPopTotem", "Announces when a nearby player pops a totem.");
    }

    public void setRange(double range) {
        this.range = Math.max(1.0, Math.min(25.0, range));
    }

    public void setMessage(String message) {
        if (message != null && !message.isBlank()) {
            this.message = message;
        }
    }

    public void onEntityStatus(EntityStatusS2CPacket packet) {
        if (!isEnabled() || packet.getStatus() != 35) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null || mc.getNetworkHandler() == null) return;

        Entity entity = packet.getEntity(mc.world);
        if (!(entity instanceof PlayerEntity target) || target == mc.player) return;
        if (target.distanceTo(mc.player) > range) return;

        String name = target.getName().getString();
        String text = message.contains("{name}")
                ? message.replace("{name}", name)
                : message + " " + name;

        text = text.trim();
        if (text.startsWith("/")) {
            mc.getNetworkHandler().sendChatCommand(text.substring(1));
        } else {
            mc.getNetworkHandler().sendChatMessage(text);
        }
    }
}
