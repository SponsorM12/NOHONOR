package zver.nohonor.effect.custom;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import zver.nohonor.effect.ModEffects;

public class BleedingEffect extends MobEffect {
    //КРОВОТЕЧЕНИЕ - режет лечение: каждый уровень эффекта блокирует 20% любого лечения.
    //Уровень I = 20%, II = 40%, III = 60%, IV = 80%, V = 100% (лечение невозможно). Выше V - тоже 100%.
    //Сам эффект ничего не делает: лечение режет хук на LivingEntity.heal (LivingEntityProtocolDamageMixin), он зовёт reduceHealing.
    //Режется всё, что идёт через heal: естественная регенерация, Регенерация, Исцеление, еда, вампиризм (Nosferatu).
    //Прямая установка здоровья (setHealth: Тотем, True Immortality) Кровотечением не режется - это не лечение.
    //Режется ПОСЛЕ множителей протоколов (Healing Effectiveness Bonus и т.п.), поэтому на уровне V лечения нет вообще
    public static final float BLOCKED_PER_LEVEL = 0.20f;

    public BleedingEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    //Какую долю лечения блокирует эффект такого уровня (amplifier: 0 = уровень I): 0.2, 0.4, ... не больше 1.0
    public static float blockedFraction(int amplifier) {
        return Math.min(1.0f, BLOCKED_PER_LEVEL * (amplifier + 1));
    }

    //Лечение после Кровотечения. Нет эффекта (или лечить нечего) - amount возвращается как есть
    public static float reduceHealing(LivingEntity entity, float amount) {
        if (amount <= 0.0f) {
            return amount;
        }
        MobEffectInstance bleeding = entity.getEffect(ModEffects.BLEEDING);
        if (bleeding == null) {
            return amount;
        }
        return amount * (1.0f - blockedFraction(bleeding.getAmplifier()));
    }
}
