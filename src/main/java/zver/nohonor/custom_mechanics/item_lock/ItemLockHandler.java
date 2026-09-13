package zver.nohonor.custom_mechanics.item_lock;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zver.nohonor.item.ModDataComponents;

public final class ItemLockHandler {

    private ItemLockHandler() {}

    public static boolean isLocked(ItemStack stack) {
        return !stack.isEmpty() && stack.has(ModDataComponents.LOCKED);
    }

    public static void toggle(ServerPlayer player, int slotIndex) {
        if (slotIndex < 0) {
            return;
        }

        Slot targetSlot = null;

        // 1. Проверяем по прямому индексу меню (выживание, сундуки, верстаки)
        if (slotIndex < player.containerMenu.slots.size()) {
            Slot candidate = player.containerMenu.slots.get(slotIndex);
            if (candidate.container == player.getInventory()) {
                targetSlot = candidate;
            }
        }

        // 2. Фолбэк для Креатива: ищем слот в меню по локальному индексу инвентаря (getContainerSlot)
        if (targetSlot == null) {
            for (Slot s : player.containerMenu.slots) {
                if (s.container == player.getInventory() && s.getContainerSlot() == slotIndex) {
                    targetSlot = s;
                    break;
                }
            }
        }

        if (targetSlot == null || !targetSlot.hasItem()) {
            return;
        }

        ItemStack stack = targetSlot.getItem();
        if (stack.has(ModDataComponents.LOCKED)) {
            stack.remove(ModDataComponents.LOCKED);
        } else {
            stack.set(ModDataComponents.LOCKED, Unit.INSTANCE);
        }

        targetSlot.setChanged();
        player.containerMenu.broadcastChanges();
    }

}