package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Healing Effectiveness Bonus: всё лечение, которое получает игрок, сильнее.
//Множит каждое лечение через LivingEntity.heal (миксин LivingEntityProtocolDamageMixin): Регенерацию, Мгновенное исцеление,
//естественное лечение от сытости, золотые яблоки и лечение других протоколов (Stationary Healing, Healing From Harmful Effects, ...).
//Тотем бессмертия: его Регенерация лечит через heal и множится, а само воскрешение (здоровье ставится сразу в 1) - нет.
//Не множится: прямая установка здоровья (setHealth), золотые сердца (Поглощение).
//Параметры:
//  bonus_percent - прибавка к лечению, %. По умолчанию 100 (лечение x2)
//Несколько флагов (и другие множители лечения, например Undead Lich Transformation) ПЕРЕМНОЖАЮТСЯ: +100% и Лич -50% дают x1.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"healing_effectiveness_bonus",params:{bonus_percent:50f}}]}]
public class HealingEffectivenessBonusProtocolEffect implements ProtocolEffect {

    public static final ParamSpec BONUS_PERCENT = ParamSpec.number("bonus_percent", 100.0f, -100.0f, 1000.0f);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.healing_effectiveness_bonus.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(BONUS_PERCENT);
    }

    @Override
    public float modifyHealing(ServerPlayer player, float amount, List<ProtocolEffectEntry> entries) {
        for (ProtocolEffectEntry entry : entries) {
            amount *= 1.0f + entry.number(BONUS_PERCENT) / 100.0f;
        }
        return amount;
    }

}
