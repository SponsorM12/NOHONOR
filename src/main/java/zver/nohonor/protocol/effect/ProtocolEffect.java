package zver.nohonor.protocol.effect;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

public interface ProtocolEffect {
    String descriptionKey();

    //null по умолчанию - у эффекта просто нет расширенного описания,
    //существующие DamageBoostProtocolEffect/UndeadProtocolEffect/заглушки
    //трогать не нужно вообще
    default String extendedDescriptionKey() {
        return null;
    }

    //Значение, которое берётся, если во флаге не задано value (value == 0, см. ProtocolEffectEntry.CODEC).
    //Им же заполняется стак в креатив-вкладке (ProtocolRegistration.createStack)
    default float defaultValue() {
        return 0.0f;
    }

    //Итоговое value одного флага с учётом значения по умолчанию
    default float valueOf(ProtocolEffectEntry entry) {
        return entry.value() != 0.0f ? entry.value() : defaultValue();
    }

    //ХУК: игрок с этим протоколом наносит урон.
    //Вызывается на сервере из LivingEntityProtocolDamageMixin ДО брони/чар/Стойкости
    //(в самом начале hurtServer), поэтому изменённый урон честно проходит все ваниль-расчёты.
    //  entries - ВСЕ флаги именно этого эффекта у атакующего (по всем 5 слотам, в порядке слотов):
    //            так эффект сам решает, как складывать дубликаты (сумма, максимум, ...)
    //Вернуть нужно новое значение урона (по умолчанию - без изменений).
    default float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                    float damage, List<ProtocolEffectEntry> entries) {
        return damage;
    }

}