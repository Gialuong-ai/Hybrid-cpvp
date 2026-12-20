package com.hybridcpvp.base.modules;

import com.hybridcpvp.base.core.Module;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public class AutoBuildModule extends Module {

    public record Entry(BlockPos offset, Block block) {}

    private final List<Entry> schematic = new ArrayList<>();
    private BlockPos origin = null;
    private int cursor = 0;

    private boolean autoPullFromInv = true;
    private boolean autoBuy = false;
    private int placeDelayTicks = 2;
    private int buyCooldownTicks = 60;
    private int tickTimer = 0;
    private int buyTimer = 0;

    private String buyCommandTemplate = "/shop buy {block} 16";

    public AutoBuildModule() {
        super("auto-build", "AutoBuild", "Builds a schematic, pulls blocks from inv, and optionally buys them.");
    }

    public void setSchematic(List<Entry> entries) {
        schematic.clear();
        if (entries != null) {
            schematic.addAll(entries);
        }
        cursor = 0;
    }

    public void setAutoPullFromInv(boolean value) {
        this.autoPullFromInv = value;
    }

    public void setAutoBuy(boolean value) {
        this.autoBuy = value;
    }

    public void setPlaceDelayTicks(int ticks) {
        this.placeDelayTicks = Math.max(0, ticks);
    }

    public void setBuyCommandTemplate(String template) {
        if (template != null && !template.isBlank()) {
            this.buyCommandTemplate = template.trim();
        }
    }

    @Override
    protected void onEnable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        origin = (mc.player != null) ? mc.player.getBlockPos() : null;
        cursor = 0;
        tickTimer = 0;
        buyTimer = 0;
    }

    @Override
    protected void onDisable() {
        origin = null;
        cursor = 0;
    }

    @Override
    public void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (origin == null) origin = mc.player.getBlockPos();

        if (buyTimer > 0) buyTimer--;
        if (tickTimer > 0) {
            tickTimer--;
            return;
        }

        if (schematic.isEmpty()) return;

        Entry targetEntry = null;
        BlockPos targetPos = null;
        int checked = 0;
        while (checked < schematic.size()) {
            Entry e = schematic.get(cursor);
            BlockPos pos = origin.add(e.offset());
            if (mc.world.getBlockState(pos).isReplaceable() && !mc.world.getBlockState(pos).isOf(e.block())) {
                targetEntry = e;
                targetPos = pos;
                break;
            }
            cursor = (cursor + 1) % schematic.size();
            checked++;
        }

        if (targetEntry == null) return;

        int hotbarSlot = findHotbarSlot(mc, targetEntry.block());
        if (hotbarSlot == -1) {
            if (autoPullFromInv && pullToHotbar(mc, targetEntry.block())) {
                tickTimer = placeDelayTicks;
                return;
            }
            if (autoBuy && buyTimer == 0 && mc.getNetworkHandler() != null) {
                sendBuyCommand(mc, targetEntry.block());
                buyTimer = buyCooldownTicks;
            }
            return;
        }

        mc.player.getInventory().selectedSlot = hotbarSlot;
        BlockHitResult hit = new BlockHitResult(
                Vec3d.ofCenter(targetPos),
                Direction.UP,
                targetPos,
                false
        );
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
        mc.player.swingHand(Hand.MAIN_HAND);

        cursor = (cursor + 1) % schematic.size();
        tickTimer = placeDelayTicks;
    }

    private int findHotbarSlot(MinecraftClient mc, Block block) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof BlockItem bi && bi.getBlock() == block && stack.getCount() > 0) {
                return i;
            }
        }
        return -1;
    }

    private boolean pullToHotbar(MinecraftClient mc, Block block) {
        if (mc.currentScreen != null) return false;
        int invSlot = -1;
        for (int i = 9; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof BlockItem bi && bi.getBlock() == block && stack.getCount() > 0) {
                invSlot = i;
                break;
            }
        }
        if (invSlot == -1) return false;

        int targetHotbar = 8;
        int syncId = mc.player.playerScreenHandler.syncId;
        mc.interactionManager.clickSlot(syncId, invSlot, targetHotbar, SlotActionType.SWAP, mc.player);
        return true;
    }

    private void sendBuyCommand(MinecraftClient mc, Block block) {
        String blockId = block.getTranslationKey();
        int dot = blockId.lastIndexOf('.');
        String shortName = dot >= 0 ? blockId.substring(dot + 1) : blockId;
        String cmd = buyCommandTemplate.replace("{block}", shortName).trim();
        if (cmd.startsWith("/")) cmd = cmd.substring(1);
        mc.getNetworkHandler().sendChatCommand(cmd);
    }
}
