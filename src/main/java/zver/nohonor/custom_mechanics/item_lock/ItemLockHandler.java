package zver.nohonor.custom_mechanics.item_lock;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import zver.nohonor.item.ModDataComponents;

public final class ItemLockHandler {

    private ItemLockHandler() {}

    public static boolean isLocked(ItemStack stack) {
        return !stack.isEmpty() && stack.has(ModDataComponents.LOCKED);
    }

    //Клиент присылает только ИНДЕКС слота - какой предмет там реально лежит,
    //сервер решает сам (тот же принцип, что и у QuickStackRequestC2S - не доверяем контенту от клиента)
    public static void toggle(ServerPlayer player, int slotIndex) {
        Inventory inventory = player.getInventory();
        if (slotIndex < 0 || slotIndex >= inventory.getContainerSize()) {
            return;
        }

        ItemStack stack = inventory.getItem(slotIndex);
        if (stack.isEmpty()) {
            return;
        }

        if (stack.has(ModDataComponents.LOCKED)) {
            stack.remove(ModDataComponents.LOCKED);
        } else {
            stack.set(ModDataComponents.LOCKED, Unit.INSTANCE);
        }

        inventory.setChanged();
    }

}