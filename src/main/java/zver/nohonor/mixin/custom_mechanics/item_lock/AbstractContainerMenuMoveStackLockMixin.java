package zver.nohonor.mixin.custom_mechanics.item_lock;

import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zver.nohonor.item.ModDataComponents;

//Сами добираем всё, что можем слить в стаки с ДРУГИМ статусом лока (тут ваниль
//бессильна из-за разницы компонентов), после чего отдаём остаток ванильному
//методу - он корректно доберёт его по пустым слотам/стакам с ТЕМ ЖЕ статусом лока.
//instanceof Inventory вместо сравнения с player.getInventory() - у moveItemStackTo
//нет параметра Player, а слоты самого игрока в ЛЮБОМ меню всегда идут именно через
//Inventory, чужие контейнеры - никогда
@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMoveStackLockMixin {

    @Inject(method = "moveItemStackTo", at = @At("HEAD"), cancellable = true)
    private void nohonor$forceLockedMergeOnMove(ItemStack itemStack, int startSlot, int endSlot, boolean backwards, CallbackInfoReturnable<Boolean> cir) {
        if (itemStack.isEmpty() || !itemStack.isStackable()) {
            return;
        }

        AbstractContainerMenu self = (AbstractContainerMenu) (Object) this;
        boolean sourceLocked = itemStack.has(ModDataComponents.LOCKED);

        int start = backwards ? endSlot - 1 : startSlot;
        int end = backwards ? startSlot - 1 : endSlot;
        int step = backwards ? -1 : 1;

        for (int i = start; i != end && !itemStack.isEmpty(); i += step) {
            Slot slot = self.slots.get(i);
            if (!(slot.container instanceof Inventory)) {
                continue; //чужой контейнер - не трогаем
            }

            ItemStack target = slot.getItem();
            if (target.isEmpty()) {
                continue;
            }

            boolean targetLocked = target.has(ModDataComponents.LOCKED);
            if (targetLocked == sourceLocked || !nohonor$sameIgnoringLock(itemStack, target) || !slot.mayPlace(itemStack)) {
                continue;
            }

            int room = slot.getMaxStackSize(target) - target.getCount();
            if (room <= 0) {
                continue;
            }

            int moved = Math.min(room, itemStack.getCount());
            target.grow(moved);
            itemStack.shrink(moved);
            if (!target.has(ModDataComponents.LOCKED)) {
                target.set(ModDataComponents.LOCKED, Unit.INSTANCE);
            }
            slot.setChanged();
        }

        if (itemStack.isEmpty()) {
            cir.setReturnValue(true);
            cir.cancel();
        }
    }

    @Unique
    private static boolean nohonor$sameIgnoringLock(ItemStack a, ItemStack b) {
        ItemStack strippedA = a.copy();
        strippedA.remove(ModDataComponents.LOCKED);
        ItemStack strippedB = b.copy();
        strippedB.remove(ModDataComponents.LOCKED);
        return ItemStack.isSameItemSameComponents(strippedA, strippedB);
    }

}