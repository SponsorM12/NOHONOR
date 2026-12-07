package zver.nohonor.mixin.damage_type;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zver.nohonor.damage_type.ModDamageTypes;

@Mixin(LivingEntity.class)
public abstract class LivingEntityPureDamageMixin {
    //Логика Чистого урона
    //Игнорируем броню
    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("HEAD"), cancellable = true)
    private void nohonor$bypassArmorForPure(DamageSource source, float damage, CallbackInfoReturnable<Float> cir) {
        if (source.is(ModDamageTypes.PURE)) {
            //Возвращаем полный урон без расчета снижения от брони
            cir.setReturnValue(damage);
        }
    }

    //Игнорируем чары Защиты и зелья Сопротивления
    @Inject(method = "getDamageAfterMagicAbsorb", at = @At("HEAD"), cancellable = true)
    private void nohonor$bypassMagicForPure(DamageSource source, float damage, CallbackInfoReturnable<Float> cir) {
        if (source.is(ModDamageTypes.PURE)) {
            //Возвращаем полный урон без расчета снижения от чар
            cir.setReturnValue(damage);
        }
    }

    //Чистый урон БЕЗ существа-виновника (Ихор и подобное) не отбрасывает цель. У ванильных "тихих" типов урона (магия - Яд, иссушение)
    //для этого есть тег no_knockback, а у нашего pure его нет: без этой защиты каждый тик Ихора толкал бы цель в случайную сторону
    //и подбрасывал вверх. Чистый урон от существа (удар, стрела) отбрасывает как раньше.
    //В 26.2 у LivingEntity.knockback шесть аргументов, источник урона - четвёртый; метод указан с полным дескриптором на случай перегрузок
    @Inject(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V", at = @At("HEAD"), cancellable = true)
    private void nohonor$noKnockbackFromBlamelessPure(double power, double xd, double zd, DamageSource source, float damage,
                                                      boolean comesFromEffect, CallbackInfo ci) {
        if (source != null && source.is(ModDamageTypes.PURE) && source.getEntity() == null && source.getDirectEntity() == null) {
            ci.cancel();
        }
    }
}
