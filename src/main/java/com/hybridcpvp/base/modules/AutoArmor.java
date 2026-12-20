package com.hybridcpvp.base.modules;

import com.hybridcpvp.base.core.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

public class AutoArmor extends Module {
    private int dropDurabilityPercent = 15;
    private int delayTicks = 2;
    private int timer = 0;

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final int[] SCREEN_SLOTS = {5, 6, 7, 8};

    public AutoArmor() {
        super("auto-armor", "AutoArmor", "Equips armor and drops pieces below the durability threshold.");
    }

    public void setDropDurabilityPercent(int percent) {
        this.dropDurabilityPercent = Math.max(0, Math.min(99, percent));
    }

    public void setDelayTicks(int delayTicks) {
        this.delayTicks = Math.max(0, delayTicks);
    }

    @Override
    public void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.interactionManager == null) return;
        if (mc.currentScreen != null) return;

        if (timer > 0) {
            timer--;
            return;
        }

        for (int i = 0; i < ARMOR_SLOTS.length; i++) {
            EquipmentSlot equipSlot = ARMOR_SLOTS[i];
            int armorScreenSlot = SCREEN_SLOTS[i];
            ItemStack equipped = mc.player.getEquippedStack(equipSlot);

            boolean needReplace = equipped.isEmpty() || isBelowDurability(equipped);
            if (!needReplace) continue;

            int bestInvSlot = findBestReplacement(mc, equipSlot, equipped);
            if (bestInvSlot == -1) continue;

            int syncId = mc.player.playerScreenHandler.syncId;
            int invScreenSlot = bestInvSlot < 9 ? bestInvSlot + 36 : bestInvSlot;

            if (!equipped.isEmpty() && isBelowDurability(equipped)) {
                mc.interactionManager.clickSlot(syncId, armorScreenSlot, 1, SlotActionType.THROW, mc.player);
            }

            mc.interactionManager.clickSlot(syncId, invScreenSlot, 0, SlotActionType.QUICK_MOVE, mc.player);
            timer = delayTicks;
            return;
        }
    }

    private boolean isBelowDurability(ItemStack stack) {
        if (!stack.isDamageable() || stack.getMaxDamage() <= 0) return false;
        int remaining = stack.getMaxDamage() - stack.getDamage();
        double percent = (remaining * 100.0) / stack.getMaxDamage();
        return percent <= dropDurabilityPercent;
    }

    private int findBestReplacement(MinecraftClient mc, EquipmentSlot targetSlot, ItemStack current) {
        int bestSlot = -1;
        double bestScore = current.isEmpty() || isBelowDurability(current) ? -1.0 : getArmorScore(current);

        for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = mc.player.getInventory().getStack(slot);
            if (stack.isEmpty() || !(stack.getItem() instanceof ArmorItem armor)) continue;
            if (armor.getSlotType() != targetSlot) continue;
            if (isBelowDurability(stack)) continue;

            double score = getArmorScore(stack);
            if (score > bestScore) {
                bestScore = score;
                bestSlot = slot;
            }
        }
        return bestSlot;
    }

    private double getArmorScore(ItemStack stack) {
        if (!(stack.getItem() instanceof ArmorItem armor)) return 0.0;
        int remaining = stack.isDamageable() ? (stack.getMaxDamage() - stack.getDamage()) : 1000;
        return armor.getProtection() * 10.0 + armor.getToughness() * 4.0 + remaining * 0.001;
    }
}
