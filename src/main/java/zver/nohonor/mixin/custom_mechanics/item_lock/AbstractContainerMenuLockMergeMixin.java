package zver.nohonor.mixin.custom_mechanics.item_lock;

import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zver.nohonor.item.ModDataComponents;

//ЛОК ПРЕДМЕТОВ - поведение при РАЗДЕЛЕНИИ и СЛИЯНИИ курсор<->слот на обычном клике.
//
//РАЗДЕЛЕНИЕ (ПКМ пустым курсором по стаку - "взять половину"): оторванная на курсор
//часть теряет лок, остаток в слоте лок сохраняет.
//
//СЛИЯНИЕ (курсор и слот содержат один и тот же предмет, объединяются): лок ДОМИНАНТНЫЙ -
//если хотя бы одна сторона была залочена, результат объединения залочен целиком,
//независимо от направления слияния. Ловим через снимок "до" и сверку "после" -
//внутренности safeInsert/tryRemove знать не нужно, они просто растят count
//на уже существующем объекте, а не создают новый
@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuLockMergeMixin {

    @Unique private ItemStack nohonor$carriedBefore = ItemStack.EMPTY;
    @Unique private ItemStack nohonor$slotItemBefore = ItemStack.EMPTY;

    @Inject(method = "clicked", at = @At("HEAD"))
    private void nohonor$captureBeforeClick(int slotIndex, int buttonNum, ContainerInput containerInput, Player player, CallbackInfo ci) {
        AbstractContainerMenu self = (AbstractContainerMenu) (Object) this;
        this.nohonor$carriedBefore = self.getCarried().copy(); //copy() ОБЯЗАТЕЛЕН - иначе снимок "до" мутирует вместе с оригиналом

        this.nohonor$slotItemBefore = (slotIndex >= 0 && slotIndex < self.slots.size())
                ? self.slots.get(slotIndex).getItem().copy()
                : ItemStack.EMPTY;
    }

    @Inject(method = "clicked", at = @At("TAIL"))
    private void nohonor$fixLockAfterClick(int slotIndex, int buttonNum, ContainerInput containerInput, Player player, CallbackInfo ci) {
        if (containerInput != ContainerInput.PICKUP) {
            return; //split и слияние курсор<->слот случаются только на PICKUP-клике
        }

        AbstractContainerMenu self = (AbstractContainerMenu) (Object) this;
        ItemStack carriedAfter = self.getCarried();

        //--- РАЗДЕЛЕНИЕ: ПКМ по слоту пустым курсором = "взять половину"
        boolean wasSplit = buttonNum == 1 && this.nohonor$carriedBefore.isEmpty()
                && !carriedAfter.isEmpty() && !this.nohonor$slotItemBefore.isEmpty();
        if (wasSplit) {
            if (carriedAfter.has(ModDataComponents.LOCKED)) {
                carriedAfter.remove(ModDataComponents.LOCKED);
            }
            return; //split и слияние в одном клике не совмещаются
        }

        //--- СЛИЯНИЕ "слот -> курсор" (например ПКМ докидывает по 1 из слота в уже занятый курсор)
        if (!this.nohonor$slotItemBefore.isEmpty() && this.nohonor$slotItemBefore.has(ModDataComponents.LOCKED)
                && !carriedAfter.isEmpty() && carriedAfter.is(this.nohonor$slotItemBefore.getItem())
                && !carriedAfter.has(ModDataComponents.LOCKED)) {
            carriedAfter.set(ModDataComponents.LOCKED, Unit.INSTANCE);
        }

        //--- СЛИЯНИЕ "курсор -> слот"
        if (slotIndex >= 0 && slotIndex < self.slots.size()) {
            ItemStack slotItemAfter = self.slots.get(slotIndex).getItem();
            if (this.nohonor$carriedBefore.has(ModDataComponents.LOCKED)
                    && !slotItemAfter.isEmpty() && slotItemAfter.is(this.nohonor$carriedBefore.getItem())
                    && !slotItemAfter.has(ModDataComponents.LOCKED)) {
                slotItemAfter.set(ModDataComponents.LOCKED, Unit.INSTANCE);
            }
        }
    }
}