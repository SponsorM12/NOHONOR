package zver.nohonor.mixin.custom_mechanics.item_lock;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zver.nohonor.item.ModDataComponents;

// Единая точка выброса предмета в мир. Сюда в итоге стекаются ВСЕ пути броска:
// Q/Ctrl+Q из открытого контейнера и клик мимо окна курсором (оба идут через
// AbstractContainerMenu#clicked -> Player#drop), а также обычный Q по хотбару
// вне контейнера, который ItemLockMenuMixin вообще не видит, т.к. не проходит
// через clicked() (обрабатывается напрямую пакетом дропа).
//
// itemStack на этом этапе - это уже ОТДЕЛЁННАЯ от инвентаря копия (Slot#remove /
// ItemStack#split создают новый объект и уменьшают исходный стак), поэтому снятие
// лока здесь никак не затрагивает то, что осталось в инвентаре игрока.
@Mixin(Player.class)
public abstract class PlayerDropUnlockMixin {

    @Inject(
            method = "drop(Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/entity/item/ItemEntity;",
            at = @At("HEAD")
    )
    private void nohonor$unlockOnDrop(ItemStack itemStack, boolean retainOwnership, CallbackInfoReturnable<ItemEntity> cir) {
        if (!itemStack.isEmpty() && itemStack.has(ModDataComponents.LOCKED)) {
            itemStack.remove(ModDataComponents.LOCKED);
        }
    }

}
