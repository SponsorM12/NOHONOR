package zver.nohonor.mixin.custom_mechanics.item_lock;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zver.nohonor.item.ModDataComponents;

//ЛОК ПРЕДМЕТОВ - блокируем ЛЮБОЙ путь, которым залоченный предмет может ПОКИНУТЬ
//инвентарь игрока. Перемещение ВНУТРИ своего инвентаря (подобрать на курсор,
//переложить в другой свой слот, разделить стак) остаётся полностью разрешённым -
//это явное требование задачи. Все проверки идут в HEAD, ДО того как doClick
//реально что-то заберёт из слота/курсора - иначе рискуем не защитить, а удалить
//предмет (см. разбор ветки THROW/-999 выше).
@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuLockedTransferMixin {

    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void nohonor$blockLockedTransfer(int slotIndex, int buttonNum, ContainerInput containerInput, Player player, CallbackInfo ci) {
        AbstractContainerMenu self = (AbstractContainerMenu) (Object) this;
        ItemStack carriedBefore = self.getCarried();

        //Клик мимо окна с залоченным предметом на курсоре - не даём выбросить
        if (slotIndex == AbstractContainerMenu.SLOT_CLICKED_OUTSIDE) {
            if (!carriedBefore.isEmpty() && carriedBefore.has(ModDataComponents.LOCKED)) {
                ci.cancel();
            }
            return;
        }

        if (slotIndex < 0 || slotIndex >= self.slots.size()) {
            return;
        }
        Slot slot = self.slots.get(slotIndex);
        boolean slotIsForeign = slot.container != player.getInventory();

        //Пытаемся ПОЛОЖИТЬ залоченный предмет с курсора в чужой слот (например сундук) - запрещаем.
        //Забрать его С чужого слота обратно себе или переложить в свой слот - разрешено
        if (containerInput == ContainerInput.PICKUP && slotIsForeign
                && !carriedBefore.isEmpty() && carriedBefore.has(ModDataComponents.LOCKED)) {
            ci.cancel();
            return;
        }

        //Q/Ctrl+Q прямо над своим слотом в открытом окне контейнера - выбрасывает БЕЗ участия курсора
        if (containerInput == ContainerInput.THROW && !slotIsForeign) {
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty() && stack.has(ModDataComponents.LOCKED)) {
                ci.cancel();
            }
            return;
        }

        //Shift-клик - переносит в чужой контейнер, если такой открыт в этом же меню
        if (containerInput == ContainerInput.QUICK_MOVE && !slotIsForeign) {
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty() && stack.has(ModDataComponents.LOCKED)) {
                boolean hasForeignSlots = false;
                for (Slot other : self.slots) {
                    if (other.container != player.getInventory()) {
                        hasForeignSlots = true;
                        break;
                    }
                }
                if (hasForeignSlots) {
                    ci.cancel();
                }
            }
            return;
        }

        if (containerInput == ContainerInput.SWAP && slotIsForeign) {
            ItemStack hotbarStack = player.getInventory().getItem(buttonNum);
            if (!hotbarStack.isEmpty() && hotbarStack.has(ModDataComponents.LOCKED)) {
                ci.cancel();
            }
        }
    }

}