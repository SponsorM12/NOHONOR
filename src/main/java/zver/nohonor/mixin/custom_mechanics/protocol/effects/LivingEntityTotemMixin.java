package zver.nohonor.mixin.custom_mechanics.protocol.effects;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DeathProtection;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zver.nohonor.custom_mechanics.protocol.ProtocolManager;
import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.ModProtocols;
import zver.nohonor.protocol.effect.TotemUse;
import zver.nohonor.protocol.effect.util.TotemUtil;

//Вся логика Тотема бессмертия в ОДНОМ миксине (раньше Блок воскрешения жил в отдельном LivingEntityNoReviveMixin - он удалён).
//Несколько миксинов, которые отменяют один и тот же метод в его начале, выполняются в неопределённом порядке, поэтому порядок решений записан здесь явно.
//Ваниль зовёт LivingEntity.checkTotemDeathProtection, когда удар убил существо (здоровье 0 или меньше); true = смерть отменена.
//Сверху вниз:
//  1. Удар пробивает неуязвимость (/kill, Пустота): тотем не спасает - ваниль сама вернёт false.
//  2. На существе висит Блок воскрешения (NO_REVIVE): ничто не спасает, включая псевдо-тотемы протоколов. false.
//  3. Игрок, протокол True Immortality (ProtocolEffect.preventDeath): спасает сам, предметы не трогает. true.
//  4. Игрок, протокол Inventory Preservation: тотемы-предметы не работают. false.
//  5. Тотем в руке (сначала главная, потом вторая): дальше всё делает ваниль - тратит предмет и накладывает эффекты тотема.
//  6. Игрок, протокол Inventory Totem Activation: тотем из инвентаря. Ту же последовательность действий (тратим предмет, статистика, критерий
//     advancements, здоровье 1, эффекты, событие 35 - анимация) выполняем сами: ваниль ищет только в руках.
//Когда тотем сработал (в п.5 или п.6) - ProtocolManager.onTotemUsed: так работают Auto Totem Equip, Nearby Totem Theft,
//Resurrection Block On Kill и Aura, Totem Effect Amplification, Death Explosion после тотема.
@Mixin(LivingEntity.class)
public abstract class LivingEntityTotemMixin {

    //Тотем, который ваниль возьмёт из руки в этом вызове проверки (копия, один предмет), и рука. Ставит начало проверки, читает её конец.
    //null - ваниль в этом вызове тотем из руки не берёт
    @Unique
    private ItemStack nohonor$handTotem;
    @Unique
    private InteractionHand nohonor$handTotemHand;

    @Inject(method = "checkTotemDeathProtection", at = @At("HEAD"), cancellable = true)
    private void nohonor$totemPipeline(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        this.nohonor$handTotem = null;
        this.nohonor$handTotemHand = null;
        LivingEntity self = (LivingEntity) (Object) this;

        //1. Пробивающий неуязвимость удар: пусть ваниль скажет false сама
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        //2. Блок воскрешения
        if (self.hasEffect(ModEffects.NO_REVIVE)) {
            cir.setReturnValue(false);
            return;
        }
        if (self instanceof ServerPlayer player) {
            //3. True Immortality и подобные: спасение без предмета
            if (ProtocolManager.preventDeath(player, source)) {
                cir.setReturnValue(true);
                return;
            }
            //4. Inventory Preservation: предметные тотемы выключены
            if (ProtocolManager.isActive(player, ModProtocols.INVENTORY_PRESERVATION)) {
                cir.setReturnValue(false);
                return;
            }
        }
        //5. Тотем в руке - ваниль. Запоминаем его (до того, как ваниль потратит предмет), чтобы по выходу из проверки сообщить протоколам
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack inHand = self.getItemInHand(hand);
            if (inHand.get(DataComponents.DEATH_PROTECTION) != null) {
                //Выбор - ровно как у ванили: первая рука, чья стопка даёт компонент защиты от смерти (так умеет не только тотем).
                //У пустой стопки copy() возвращает общий ItemStack.EMPTY: его менять нельзя
                ItemStack used = inHand.copy();
                if (!used.isEmpty()) {
                    used.setCount(1);
                }
                this.nohonor$handTotem = used;
                this.nohonor$handTotemHand = hand;
                return;
            }
        }
        //6. Тотем из инвентаря
        if (self instanceof ServerPlayer player && ProtocolManager.isActive(player, ModProtocols.INVENTORY_TOTEM_ACTIVATION)) {
            if (this.nohonor$useInventoryTotem(player, source)) {
                cir.setReturnValue(true);
            }
        }
    }

    //Конец проверки: если ваниль только что потратила тотем из руки - сообщаем протоколам
    @Inject(method = "checkTotemDeathProtection", at = @At("RETURN"))
    private void nohonor$afterHandTotem(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        ItemStack used = this.nohonor$handTotem;
        if (used == null) {
            return;
        }
        InteractionHand hand = this.nohonor$handTotemHand;
        this.nohonor$handTotem = null;
        this.nohonor$handTotemHand = null;
        if (Boolean.TRUE.equals(cir.getReturnValue())) {
            ProtocolManager.onTotemUsed(new TotemUse((LivingEntity) (Object) this, used, source, hand));
        }
    }

    //Ванильное срабатывание тотема (тело checkTotemDeathProtection), но предмет берётся из основного инвентаря, а не из рук.
    //true = тотем найден и сработал
    @Unique
    private boolean nohonor$useInventoryTotem(ServerPlayer player, DamageSource source) {
        int slot = TotemUtil.findInventoryTotem(player);
        if (slot < 0) {
            return false;
        }
        Inventory inventory = player.getInventory();
        ItemStack stack = inventory.getItem(slot);
        DeathProtection protection = stack.get(DataComponents.DEATH_PROTECTION);
        if (protection == null) {
            return false;
        }
        ItemStack protectionItem = stack.copy();
        stack.shrink(1);
        if (stack.isEmpty()) {
            inventory.setItem(slot, ItemStack.EMPTY);
        }

        player.awardStat(Stats.ITEM_USED.get(protectionItem.getItem()));
        CriteriaTriggers.USED_TOTEM.trigger(player, protectionItem);
        protectionItem.causeUseVibration(player, GameEvent.ITEM_INTERACT_FINISH);
        player.setHealth(1.0F);
        protection.applyEffects(protectionItem, player);
        player.level().broadcastEntityEvent(player, (byte) 35);

        ItemStack used = protectionItem.copy();
        used.setCount(1);
        ProtocolManager.onTotemUsed(new TotemUse(player, used, source, null));
        return true;
    }

}
