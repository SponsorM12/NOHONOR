package zver.nohonor.mixin.custom_mechanics.protocol.effects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zver.nohonor.custom_mechanics.protocol.ProtocolManager;
import zver.nohonor.protocol.ModProtocols;
import zver.nohonor.protocol.effect.custom.MaceFallDistanceBonusProtocolEffect;

@Mixin(MaceItem.class)
public abstract class MaceItemProtocolMixin {

    //ПРОТОКОЛ mace_fall_distance_bonus: смэш булавой считается так, будто игрок падал на N блоков дальше.
    //Ванильная булава считает бонус урона в getAttackDamageBonus по дистанции падения (fallDistance). Здесь, в конце метода,
    //формула ПОВТОРЯЕТСЯ с дистанцией падения + N (один в один как в MaceItem 26.2) и подменяет результат.
    //Ничего больше не меняется: смэш включает только настоящее падение (MaceItem.canSmashAttack), "тяжёлый" смэш и ванильный сброс
    //дистанции после удара считаются по настоящей дистанции падения.
    @Inject(method = "getAttackDamageBonus", at = @At("RETURN"), cancellable = true)
    private void nohonor$extraFallDistance(Entity victim, float ignoredDamage, DamageSource damageSource,
                                           CallbackInfoReturnable<Float> cir) {
        if (!(damageSource.getDirectEntity() instanceof ServerPlayer attacker) || !MaceItem.canSmashAttack(attacker)) {
            return;
        }
        float extra = MaceFallDistanceBonusProtocolEffect.extraFallDistance(
                ProtocolManager.entriesOf(attacker, ModProtocols.MACE_FALL_DISTANCE_BONUS));
        if (extra <= 0.0f) {
            return;
        }
        double fallDistance = attacker.fallDistance + (double) extra;
        double damage;
        if (fallDistance <= 3.0) {
            damage = 4.0 * fallDistance;
        } else if (fallDistance <= 8.0) {
            damage = 12.0 + 2.0 * (fallDistance - 3.0);
        } else {
            damage = 22.0 + fallDistance - 8.0;
        }
        //Чары на урон от падения (Плотность): как в ванили, умножаются на дистанцию падения
        if (attacker.level() instanceof ServerLevel level) {
            damage += (double) EnchantmentHelper.modifyFallBasedDamage(level, attacker.getWeaponItem(), victim, damageSource, 0.0F)
                    * fallDistance;
        }
        cir.setReturnValue((float) damage);
    }

}
