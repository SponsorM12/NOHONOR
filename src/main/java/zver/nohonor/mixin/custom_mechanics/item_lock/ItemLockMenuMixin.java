package zver.nohonor.mixin.custom_mechanics.item_lock;

import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zver.nohonor.item.ModDataComponents;

@Mixin(AbstractContainerMenu.class)
public abstract class ItemLockMenuMixin {

    @Unique private ItemStack nohonor$carriedBefore = ItemStack.EMPTY;
    @Unique private ItemStack nohonor$slotItemBefore = ItemStack.EMPTY;

    @Inject(method = "clicked", at = @At("HEAD"))
    private void nohonor$captureBeforeClick(int slotIndex, int buttonNum, ContainerInput containerInput, Player player, CallbackInfo ci) {
        AbstractContainerMenu self = (AbstractContainerMenu) (Object) this;
        this.nohonor$carriedBefore = self.getCarried().copy();
        this.nohonor$slotItemBefore = (slotIndex >= 0 && slotIndex < self.slots.size())
                ? self.slots.get(slotIndex).getItem().copy()
                : ItemStack.EMPTY;
    }

    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void nohonor$handleLockedClick(int slotIndex, int buttonNum, ContainerInput containerInput, Player player, CallbackInfo ci) {
        AbstractContainerMenu self = (AbstractContainerMenu) (Object) this;
        ItemStack carriedBefore = self.getCarried();

        // Двойной клик (PICKUP_ALL): если на курсоре ЗАЛОЧЕННЫЙ предмет — собираем И залоченные, И незалоченные
        if (containerInput == ContainerInput.PICKUP_ALL && !carriedBefore.isEmpty() && carriedBefore.has(ModDataComponents.LOCKED)) {
            for (Slot s : self.slots) {
                if (s != null && s.hasItem() && s.mayPickup(player)) {
                    ItemStack slotItem = s.getItem();
                    if (nohonor$sameIgnoringLock(carriedBefore, slotItem)) {
                        int space = carriedBefore.getMaxStackSize() - carriedBefore.getCount();
                        if (space <= 0) break;

                        int take = Math.min(space, slotItem.getCount());
                        slotItem.shrink(take);
                        carriedBefore.grow(take);
                        s.setChanged();
                    }
                }
            }
            self.broadcastChanges();
            ci.cancel();
            return;
        }

        if (slotIndex < 0 || slotIndex >= self.slots.size()) {
            return;
        }
        Slot slot = self.slots.get(slotIndex);
        boolean slotIsForeign = slot.container != player.getInventory();

        // Класть залоченный предмет с курсора в чужой слот (включая перетаскивание)
        if ((containerInput == ContainerInput.PICKUP || containerInput == ContainerInput.QUICK_CRAFT) && slotIsForeign
                && !carriedBefore.isEmpty() && carriedBefore.has(ModDataComponents.LOCKED)) {
            ci.cancel();
            return;
        }

        // Shift-клик залоченного предмета
        if (containerInput == ContainerInput.QUICK_MOVE && !slotIsForeign) {
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty() && stack.has(ModDataComponents.LOCKED)) {
                if (!(self instanceof InventoryMenu) && !(self instanceof CraftingMenu)) {
                    ci.cancel();
                }
            }
            return;
        }

        // Числовая клавиша (SWAP) над чужим слотом с залоченным предметом в хотбаре
        if (containerInput == ContainerInput.SWAP && slotIsForeign) {
            ItemStack hotbarStack = player.getInventory().getItem(buttonNum);
            if (!hotbarStack.isEmpty() && hotbarStack.has(ModDataComponents.LOCKED)) {
                ci.cancel();
            }
            return;
        }

        // Принудительное слияние курсор<->слот при разном статусе лока - строго в своём инвентаре
        if (containerInput == ContainerInput.PICKUP && !slotIsForeign && (buttonNum == 0 || buttonNum == 1)) {
            ItemStack carried = self.getCarried();
            ItemStack slotItem = slot.getItem();
            if (carried.isEmpty() || slotItem.isEmpty()) {
                return;
            }

            boolean carriedLocked = carried.has(ModDataComponents.LOCKED);
            boolean slotLocked = slotItem.has(ModDataComponents.LOCKED);
            if (carriedLocked == slotLocked) {
                return;
            }
            if (!nohonor$sameIgnoringLock(carried, slotItem) || !slot.mayPlace(carried)) {
                return;
            }

            int room = slot.getMaxStackSize(slotItem) - slotItem.getCount();
            if (room <= 0) {
                return;
            }

            int amountToMove = buttonNum == 0 ? carried.getCount() : 1;
            int moved = Math.min(amountToMove, room);

            slotItem.grow(moved);
            carried.shrink(moved);
            if (!slotItem.has(ModDataComponents.LOCKED)) {
                slotItem.set(ModDataComponents.LOCKED, Unit.INSTANCE);
            }
            if (carried.isEmpty()) {
                self.setCarried(ItemStack.EMPTY);
            }
            slot.setChanged();
            ci.cancel();
        }
    }

    // Разделение (ПКМ по стаку пустым курсором) - оторванная половина теряет лок
    @Inject(method = "clicked", at = @At("TAIL"))
    private void nohonor$stripLockFromSplitPortion(int slotIndex, int buttonNum, ContainerInput containerInput, Player player, CallbackInfo ci) {
        boolean wasSplit = containerInput == ContainerInput.PICKUP && buttonNum == 1
                && this.nohonor$carriedBefore.isEmpty() && !this.nohonor$slotItemBefore.isEmpty();
        if (!wasSplit) {
            return;
        }
        ItemStack carriedAfter = ((AbstractContainerMenu) (Object) this).getCarried();
        if (!carriedAfter.isEmpty() && carriedAfter.has(ModDataComponents.LOCKED)) {
            carriedAfter.remove(ModDataComponents.LOCKED);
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