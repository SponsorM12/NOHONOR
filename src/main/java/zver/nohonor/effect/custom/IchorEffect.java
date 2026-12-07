package zver.nohonor.effect.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import zver.nohonor.damage_type.ModDamageTypes;

public class IchorEffect extends MobEffect {
    //ИХОР - периодический урон ЧИСТЫМ уроном (ModDamageTypes.PURE: броня, чары Защиты и Сопротивление не работают).
    //Устроен как Иссушение: раз в (40 >> уровень) тиков наносит 1.0 урона (полсердца): уровень I - раз в 2 с, II - раз в 1 с,
    //III - дважды в секунду. Дальше (IV и выше) попытки идут ещё чаще, но ваниль пропускает повторный удар по тому же существу
    //не чаще, чем раз в 10 тиков (окно неуязвимости после удара), так что быстрее двух ударов в секунду не получится - как у Иссушения.
    //Убивает, как Иссушение (Яд, в отличие от него, оставляет 1 здоровье).
    //Урон идёт через обычный hurtServer, поэтому протоколы жертвы, режущие ВХОДЯЩИЙ урон (modifyIncomingDamage), на него действуют.
    //Множители ИСХОДЯЩЕГО урона (в т.ч. удвоение Чистого урона протоколом) не действуют: у Ихора нет атакующего, кто его наложил, не запоминается.
    //Без существа-виновника: отбрасывания нет (LivingEntityPureDamageMixin), сложность мира урон не масштабирует.
    //Сердечки в HUD при этом эффекте - HudIchorHeartsMixin (клиент)
    public static final int BASE_INTERVAL_TICKS = 40;
    public static final float DAMAGE = 1.0f;

    public IchorEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        entity.hurtServer(level, ModDamageTypes.create(level, ModDamageTypes.PURE), DAMAGE);
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplifier) {
        //Min(.., 30): сдвиг int на 32 и больше "заворачивается" (40 >> 32 == 40), а нужно, чтобы с ростом уровня интервал только падал
        int interval = BASE_INTERVAL_TICKS >> Math.min(amplifier, 30);
        return interval <= 0 || tickCount % interval == 0;
    }
}
