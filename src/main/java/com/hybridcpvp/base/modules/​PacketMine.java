package com.hybridcpvp.base.modules;

import com.hybridcpvp.base.core.Module;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayDeque;
import java.util.Deque;

public class PacketMine extends Module {

    private final Deque<BlockPos> queue = new ArrayDeque<>();

    private BlockPos targetPos = null;
    private Direction targetSide = Direction.UP;

    private float progress = 0.0f;
    private int ticksMining = 0;
    private int previousSlot = -1;
    private boolean started = false;
    private boolean swapped = false;

    // Cấu hình nâng cấp
    private double maxRange = 5.2;
    private int maxTicksPerBlock = 200;
    private float breakThreshold = 1.0f;     // 0.7f - 1.0f tùy độ trễ mạng
    private float swapThreshold = 0.85f;     // đổi tool trước khi vỡ
    private boolean autoSwap = true;
    private boolean swapBack = true;
    private boolean instantRemine = true;
    private boolean autoTargetCrosshair = false;
    private boolean swingHand = true;

    public PacketMine() {
        super("packet-mine", "PacketMine", "Advanced packet breaker with progress tracking, auto-swap, and queue.");
    }

    // --- Cấu hình ---
    public void setMaxRange(double range) { this.maxRange = Math.max(1.0, range); }
    public void setBreakThreshold(float v) { this.breakThreshold = clamp(v, 0.1f, 1.0f); }
    public void setSwapThreshold(float v) { this.swapThreshold = clamp(v, 0.0f, 1.0f); }
    public void setAutoSwap(boolean v) { this.autoSwap = v; }
    public void setSwapBack(boolean v) { this.swapBack = v; }
    public void setInstantRemine(boolean v) { this.instantRemine = v; }
    public void setAutoTargetCrosshair(boolean v) { this.autoTargetCrosshair = v; }
    public void setSwingHand(boolean v) { this.swingHand = v; }

    public BlockPos getTargetPos() { return targetPos; }
    public float getProgress() { return Math.min(1.0f, progress); }

    // --- Hook từ Mixin / sự kiện ---
    public void enqueue(BlockPos pos) {
        if (pos == null) return;
        if (!pos.equals(targetPos) && !queue.contains(pos)) {
            queue.addLast(pos.toImmutable());
        }
    }

    public void startMining(BlockPos pos, Direction side) {
        if (pos == null) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;

        BlockState state = mc.world.getBlockState(pos);
        if (state.isAir() || state.getHardness(mc.world, pos) < 0) return;

        if (!pos.equals(targetPos)) {
            abortCurrent(mc, false);
            targetPos = pos.toImmutable();
            targetSide = side != null ? side : Direction.UP;
            progress = 0.0f;
            ticksMining = 0;
            started = false;
        }
    }

    @Override
    protected void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        abortCurrent(mc, true);
        queue.clear();
    }

    @Override
    public void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.getNetworkHandler() == null) return;

        if (targetPos == null) {
            if (!queue.isEmpty()) {
                startMining(queue.pollFirst(), Direction.UP);
            } else if (autoTargetCrosshair && mc.crosshairTarget instanceof BlockHitResult hit
                    && hit.getType() == HitResult.Type.BLOCK) {
                startMining(hit.getBlockPos(), hit.getSide());
            }
            if (targetPos == null) return;
        }

        Vec3d eye = mc.player.getEyePos();
        if (targetPos.toCenterPos().distanceTo(eye) > maxRange || ticksMining > maxTicksPerBlock) {
            abortCurrent(mc, true);
            return;
        }

        BlockState state = mc.world.getBlockState(targetPos);
        if (state.isAir() || state.getHardness(mc.world, targetPos) < 0) {
            restoreSlotIfNeeded(mc);
            targetPos = null;
            started = false;
            progress = 0.0f;
            ticksMining = 0;
            return;
        }

        if (!started) {
            sendAction(mc, PlayerActionC2SPacket.Action.START_DESTROY_BLOCK, targetPos, targetSide);
            started = true;
        }

        int bestSlot = findBestToolSlot(mc, state);
        float delta = computeDeltaWithSlot(mc, state, bestSlot >= 0 ? bestSlot : mc.player.getInventory().selectedSlot);
        progress += delta;
        ticksMining++;

        if (autoSwap && bestSlot >= 0 && progress >= swapThreshold) {
            if (!swapped) {
                previousSlot = mc.player.getInventory().selectedSlot;
                swapped = true;
            }
            mc.player.getInventory().selectedSlot = bestSlot;
        }

        if (progress >= breakThreshold) {
            sendAction(mc, PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, targetPos, targetSide);
            if (swingHand) {
                mc.player.swingHand(Hand.MAIN_HAND);
            }
            restoreSlotIfNeeded(mc);

            if (instantRemine) {
                // Giữ target để đào lại ngay khi server đặt lại block, hoặc đổi sang queue nếu có
                if (!queue.isEmpty()) {
                    BlockPos next = queue.pollFirst();
                    targetPos = next.toImmutable();
                    progress = 0.0f;
                    ticksMining = 0;
                    started = false;
                } else {
                    progress = 0.0f;
                    ticksMining = 0;
                    started = false;
                }
            } else {
                targetPos = null;
                started = false;
                progress = 0.0f;
                ticksMining = 0;
            }
        }
    }

    private void abortCurrent(MinecraftClient mc, boolean clearTarget) {
        if (targetPos != null && started && mc.getNetworkHandler() != null) {
            sendAction(mc, PlayerActionC2SPacket.Action.ABORT_DESTROY_BLOCK, targetPos, targetSide);
        }
        restoreSlotIfNeeded(mc);
        started = false;
        progress = 0.0f;
        ticksMining = 0;
        if (clearTarget) {
            targetPos = null;
        }
    }

    private void restoreSlotIfNeeded(MinecraftClient mc) {
        if (swapped && swapBack && previousSlot >= 0 && previousSlot < 9 && mc.player != null) {
            mc.player.getInventory().selectedSlot = previousSlot;
        }
        swapped = false;
        previousSlot = -1;
    }

    private int findBestToolSlot(MinecraftClient mc, BlockState state) {
        int bestSlot = -1;
        float bestSpeed = 1.0f;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isEmpty()) continue;
            float speed = stack.getMiningSpeedMultiplier(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = i;
            }
        }
        return bestSlot;
    }

    private float computeDeltaWithSlot(MinecraftClient mc, BlockState state, int slot) {
        float hardness = state.getHardness(mc.world, targetPos);
        if (hardness <= 0.0f) return 1.0f;

        int oldSlot = mc.player.getInventory().selectedSlot;
        mc.player.getInventory().selectedSlot = slot;
        float delta = state.calcBlockBreakingDelta(mc.player, mc.world, targetPos);
        mc.player.getInventory().selectedSlot = oldSlot;
        return Math.max(0.0f, delta);
    }

    private void sendAction(MinecraftClient mc, PlayerActionC2SPacket.Action action, BlockPos pos, Direction side) {
        mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(action, pos, side));
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
