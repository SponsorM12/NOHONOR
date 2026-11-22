package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Full Health Damage Reduction: пока здоровье полное, получаемый урон меньше.
//Полное = здоровье равно максимуму (золотые сердца не в счёт); проверяется в момент попадания, ДО удара.
//Срез идёт в начале hurtServer, ДО брони и чар (как у Bulletproof и Small Body Bonus): дальше работают все ваниль-расчёты.
//Режет любой урон (не только удары). Как только здоровье упало ниже максимума, срез пропадает (до следующего полного лечения).
//Параметры:
//  damage_reduction_percent - на сколько процентов меньше урон. По умолчанию 40
//Несколько флагов ПЕРЕМНОЖАЮТСЯ: два по 40% дают x0.36 (-64%), а не неуязвимость.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"full_health_damage_reduction",params:{damage_reduction_percent:25f}}]}]
public class FullHealthDamageReductionProtocolEffect implements ProtocolEffect {

    public static final ParamSpec DAMAGE_REDUCTION_PERCENT =
            ParamSpec.number("damage_reduction_percent", 40.0f, 0.0f, 100.0f);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.full_health_damage_reduction.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(DAMAGE_REDUCTION_PERCENT);
    }

    @Override
    public float modifyIncomingDamage(ServerPlayer victim, DamageSource source,
                                      float damage, List<ProtocolEffectEntry> entries) {
        if (victim.getHealth() < victim.getMaxHealth()) {
            return damage;
        }
        for (ProtocolEffectEntry entry : entries) {
            damage *= 1.0f - entry.number(DAMAGE_REDUCTION_PERCENT) / 100.0f;
        }
        return damage;
    }

}
