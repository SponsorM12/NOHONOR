package zver.nohonor.mixin.custom_mechanics.protocol.effects;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zver.nohonor.custom_mechanics.protocol.ProtocolManager;
import zver.nohonor.protocol.effect.util.AttackCharge;
import zver.nohonor.protocol.effect.util.AttackContext;

@Mixin(Player.class)
public abstract class PlayerAttackChargeMixin {

    //ПРОТОКОЛЫ: начало ближнего удара игрока (Player.attack). Не cancellable: отменой удара (Обезоруживание) не мешает.
    //  - запоминаем заряд атаки, пока ваниль не обнулила счётчик перезарядки: он нужен эффектам с "плоской" прибавкой к урону
    //    (Dual Wield, Trident, Hoe, Universal Smite, Pickaxe...), они масштабируют прибавку зарядом, как зелье Силы (см. AttackCharge);
    //  - открываем контекст удара: кто бьёт, кого, крит ли, очередь действий "после удара" (см. AttackContext)
    @Inject(method = "attack", at = @At("HEAD"))
    private void nohonor$rememberAttackCharge(Entity target, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player) {
            AttackCharge.begin(player, player.getAttackStrengthScale(0.5F));
            AttackContext.begin(player, target);
        }
    }

    //ПРОТОКОЛЫ: критический удар. Ваниль решает "крит ли" в canCriticalAttack (падение, не на земле, не в воде/на лестнице, не спринт...)
    //и только при заряде атаки больше 90%. Эффекты протоколов могут сделать удар критическим (Airborne Critical Hits,
    //Critical Hit Chance Bonus) или запретить крит совсем (Attack Speed Bonus Without Critical Hits): запрет сильнее всего.
    //Итог запоминается в контексте удара (AttackContext) - по нему работают "ответ на крит" и "Хрупкость от крита".
    //Если заряд меньше 90%, ваниль canCriticalAttack не вызывает - тогда крита нет, контекст так и остаётся "не крит"
    @Inject(method = "canCriticalAttack", at = @At("RETURN"), cancellable = true)
    private void nohonor$protocolCritical(Entity target, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ServerPlayer player) {
            boolean vanilla = cir.getReturnValue();
            boolean critical = ProtocolManager.decideCritical(player, target, vanilla);
            AttackContext.setCritical(player, critical);
            if (critical != vanilla) {
                cir.setReturnValue(critical);
            }
        }
    }

    //ПРОТОКОЛЫ: крит-множитель. В Player.attack критический удар умножает урон на 1.5F ("baseDamage *= 1.5F" - единственная такая
    //константа в методе). Подменяем её на 1.5 x множители протоколов (Critical Damage Bonus, Axe Critical Damage Bonus, ...)
    @ModifyConstant(method = "attack", constant = @Constant(floatValue = 1.5F))
    private float nohonor$criticalMultiplier(float vanilla) {
        if ((Object) this instanceof ServerPlayer player) {
            Entity target = AttackContext.targetOf(player);
            if (target != null) {
                return vanilla * ProtocolManager.criticalMultiplier(player, target);
            }
        }
        return vanilla;
    }

    //ПРОТОКОЛЫ: конец ближнего удара. Контекст закрывается, и выполняется очередь "после удара" (толчки Mace Wind Burst и т.п.):
    //ваниль к этому моменту уже отбросила цель и всё посчитала
    @Inject(method = "attack", at = @At("RETURN"))
    private void nohonor$finishAttack(Entity target, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player) {
            AttackContext.finish(player);
        }
    }

}
