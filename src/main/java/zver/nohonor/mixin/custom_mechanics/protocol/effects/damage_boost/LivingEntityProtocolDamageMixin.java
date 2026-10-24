package zver.nohonor.mixin.custom_mechanics.protocol.effects.damage_boost;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zver.nohonor.custom_mechanics.protocol.ProtocolManager;
import zver.nohonor.protocol.ModProtocols;
import zver.nohonor.protocol.effect.custom.UndeadProtocolEffect;

@Mixin(LivingEntity.class)
public abstract class LivingEntityProtocolDamageMixin {

    //ПРОТОКОЛЫ: эффекты, меняющие исходящий урон игрока.
    //Меняем аргумент amount в самом начале hurtServer (а не глубже, в actuallyHurt):
    //тогда изменённый урон честно проходит окно неуязвимости (lastHurt), броню, чары и Стойкость,
    //а бонус не прибавляется повторно к "разнице" урона внутри окна неуязвимости.
    //Не cancellable - с чужими cancellable-инжектами на этом методе не конфликтует.
    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float nohonor$applyProtocolDamage(float amount, ServerLevel level, DamageSource source) {
        if (amount <= 0.0f || !(source.getEntity() instanceof ServerPlayer attacker)) {
            return amount;
        }
        return ProtocolManager.modifyDealtDamage(attacker, (LivingEntity) (Object) this, source, amount);
    }

    //ПРОТОКОЛЫ: эффекты, меняющие ВХОДЯЩИЙ урон игрока (игрок - жертва).
    //Тот же приём: аргумент amount в самом начале hurtServer, не cancellable
    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float nohonor$applyProtocolDefense(float amount, ServerLevel level, DamageSource source) {
        if (amount <= 0.0f || !((Object) this instanceof ServerPlayer victim)) {
            return amount;
        }
        return ProtocolManager.modifyIncomingDamage(victim, source, amount);
    }

    //ПРОТОКОЛ Undead: Мгновенное исцеление вредит, Мгновенный урон лечит - как у ванильной нежити.
    //Ваниль спрашивает об этом у isInvertedHealAndHarm() (тег #inverted_healing_and_harm), для игрока там всегда false
    @Inject(method = "isInvertedHealAndHarm", at = @At("HEAD"), cancellable = true)
    private void nohonor$undeadInvertedHealing(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ServerPlayer player && UndeadProtocolEffect.invertsHealAndHarm(ProtocolManager.entriesOf(player, ModProtocols.UNDEAD))) {
            cir.setReturnValue(true);
        }
    }

}
