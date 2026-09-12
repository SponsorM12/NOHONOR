package zver.nohonor.mixin.custom_mechanics.item_lock;

import net.minecraft.util.Unit;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zver.nohonor.item.ModDataComponents;

//ЛОК ПРЕДМЕТОВ - доминантный лок при слиянии через shift-клик (moveItemStackTo).
//Разбирать нужно ТОЛЬКО направление "источник был залочен" - если получатель УЖЕ
//залочен, он и так им остаётся: доливка растит count на существующем объекте,
//а не создаёт новый (см. комментарий в AbstractContainerMenuLockMergeMixin)
@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMoveStackLockMixin {

    @Unique private boolean nohonor$sourceWasLocked;
    @Unique private int[] nohonor$countsBefore;

    @Inject(method = "moveItemStackTo", at = @At("HEAD"))
    private void nohonor$captureBeforeMove(ItemStack itemStack, int startSlot, int endSlot, boolean backwards, CallbackInfoReturnable<Boolean> cir) {
        this.nohonor$sourceWasLocked = itemStack.has(ModDataComponents.LOCKED);

        AbstractContainerMenu self = (AbstractContainerMenu) (Object) this;
        this.nohonor$countsBefore = new int[endSlot - startSlot];
        for (int i = startSlot; i < endSlot; i++) {
            this.nohonor$countsBefore[i - startSlot] = self.slots.get(i).getItem().getCount();
        }
    }

    @Inject(method = "moveItemStackTo", at = @At("TAIL"))
    private void nohonor$fixLockAfterMove(ItemStack itemStack, int startSlot, int endSlot, boolean backwards, CallbackInfoReturnable<Boolean> cir) {
        if (!this.nohonor$sourceWasLocked) {
            return;
        }

        AbstractContainerMenu self = (AbstractContainerMenu) (Object) this;
        Item sourceItem = itemStack.getItem();

        for (int i = startSlot; i < endSlot; i++) {
            ItemStack current = self.slots.get(i).getItem();
            int before = this.nohonor$countsBefore[i - startSlot];
            //Слот "подрос" именно за счёт нашего itemStack и это всё ещё тот же предмет - слияние
            if (current.getCount() > before && current.is(sourceItem) && !current.has(ModDataComponents.LOCKED)) {
                current.set(ModDataComponents.LOCKED, Unit.INSTANCE);
            }
        }
    }

}