package zver.nohonor.mixin.custom_mechanics.protocol.effects.damage_boost;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import zver.nohonor.custom_mechanics.protocol.ProtocolManager;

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

}
