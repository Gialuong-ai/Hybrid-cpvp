package com.hybridcpvp.base.modules;

import com.hybridcpvp.base.core.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

import java.util.Locale;

public class AhSniperModule extends Module {

    public interface PriceParser {
        double parsePrice(ItemStack stack);
    }

    private String targetKeyword = "totem";
    private double maxPrice = 50000.0;
    private String openCommand = "/ah";
    private String refreshCommand = "/ah";

    private PriceParser priceParser = this::defaultParsePrice;
    private int scanDelayTicks = 6;
    private int reopenDelayTicks = 30;
    private int timer = 0;
    private boolean waitingReopen = false;

    public AhSniperModule() {
        super("ah-sniper", "AhSniper", "Opens AH, snips items below max price, and refreshes automatically.");
    }

    public void setTarget(String keyword, double maxPrice) {
        if (keyword != null && !keyword.isBlank()) {
            this.targetKeyword = keyword.trim().toLowerCase(Locale.ROOT);
        }
        this.maxPrice = Math.max(0.0, maxPrice);
    }

    public void setCommands(String openCommand, String refreshCommand) {
        if (openCommand != null && !openCommand.isBlank()) {
            this.openCommand = openCommand.trim();
        }
        if (refreshCommand != null && !refreshCommand.isBlank()) {
            this.refreshCommand = refreshCommand.trim();
        }
    }

    public void setPriceParser(PriceParser parser) {
        if (parser != null) {
            this.priceParser = parser;
        }
    }

    @Override
    protected void onEnable() {
        timer = 0;
        waitingReopen = false;
        sendCommand(openCommand);
    }

    @Override
    protected void onDisable() {
        timer = 0;
        waitingReopen = false;
    }

    @Override
    public void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.interactionManager == null || mc.getNetworkHandler() == null) return;

        if (timer > 0) {
            timer--;
            return;
        }

        if (!(mc.currentScreen instanceof GenericContainerScreen screen)) {
            if (!waitingReopen) {
                waitingReopen = true;
                timer = reopenDelayTicks;
                return;
            }
            waitingReopen = false;
            sendCommand(openCommand);
            timer = reopenDelayTicks;
            return;
        }

        waitingReopen = false;
        var handler = screen.getScreenHandler();
        int rows = handler.getRows();
        int listingSlots = rows * 9;

        for (int i = 0; i < listingSlots; i++) {
            Slot slot = handler.getSlot(i);
            ItemStack stack = slot.getStack();
            if (stack.isEmpty()) continue;

            String name = stack.getName().getString().toLowerCase(Locale.ROOT);
            if (!name.contains(targetKeyword)) continue;

            double price = priceParser.parsePrice(stack);
            if (price > 0 && price <= maxPrice) {
                mc.interactionManager.clickSlot(handler.syncId, slot.id, 0, SlotActionType.PICKUP, mc.player);
                timer = scanDelayTicks;
                return;
            }
        }

        mc.player.closeHandledScreen();
        sendCommand(refreshCommand);
        timer = reopenDelayTicks;
    }

    private double defaultParsePrice(ItemStack stack) {
        Text display = stack.getName();
        String raw = display.getString().replaceAll("[^0-9.]", "");
        if (raw.isEmpty()) return -1.0;
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            return -1.0;
        }
    }

    private void sendCommand(String cmd) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getNetworkHandler() == null || cmd == null || cmd.isBlank()) return;
        String clean = cmd.startsWith("/") ? cmd.substring(1) : cmd;
        mc.getNetworkHandler().sendChatCommand(clean);
    }
}
