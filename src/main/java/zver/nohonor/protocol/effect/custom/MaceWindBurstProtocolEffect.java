package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.AttackContext;
import zver.nohonor.protocol.effect.util.CombatUtil;
import zver.nohonor.protocol.effect.util.EffectUtil;
import zver.nohonor.protocol.effect.util.MotionUtil;

import java.util.List;

//Mace Wind Burst: смэш булавой подбрасывает цель вверх, как порыв ветра, и накладывает на неё Хрупкость.
//Срабатывает, когда игрок попал смэшем булавой (урон типа mace_smash: падение больше 1.5 блоков) по живой цели и удар прошёл:
//  1) Хрупкость на цель (после урона);
//  2) подброс: цель получает вертикальную скорость launch_speed - как от взрыва снаряда ветра прямо под ногами.
//     Это просто толчок, самого снаряда ветра нет (ни частиц, ни звука взрыва, ни толчка по соседям).
//     Толчок делается ПОСЛЕ всей ванильной обработки удара (иначе её отбрасывание затёрло бы подброс) - см. AttackContext.afterAttack.
//     Ванильный толчок смэша булавой по СОСЕДЯМ цели (радиус 3.5) остаётся как есть.
//     Сопротивление взрывному отбрасыванию цели (атрибут explosion_knockback_resistance) ослабляет подброс, как и взрыв.
//     Урон от падения подброшенной цели ваниль считает как обычно (протокол его не гасит).
//Параметры:
//  launch_speed        - вертикальная скорость подброса, блоков за тик; она ПРИБАВЛЯЕТСЯ к скорости цели после удара.
//                        Сам по себе подброс 1.0 - около 6 блоков высоты; цель, стоявшая на земле, уже получила от удара
//                        0.4 вверх, поэтому взлетает примерно на 11 блоков. По умолчанию 1.0
//  fragility_seconds   - длительность Хрупкости, секунд. По умолчанию 8
//  fragility_amplifier - уровень Хрупкости с нуля: 0 = Хрупкость I, 1 = Хрупкость II. По умолчанию 1
//Несколько флагов: подбросы складываются, Хрупкость накладывается от каждого (ванильные правила слияния).
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"mace_wind_burst",params:{launch_speed:1.4f}}]}]
public class MaceWindBurstProtocolEffect implements ProtocolEffect {

    public static final ParamSpec LAUNCH_SPEED = ParamSpec.number("launch_speed", 1.0f, 0.0f, 10.0f);
    public static final ParamSpec FRAGILITY_SECONDS = ParamSpec.number("fragility_seconds", 8.0f, 0.05f, 3600.0f);
    public static final ParamSpec FRAGILITY_AMPLIFIER = ParamSpec.number("fragility_amplifier", 1.0f, 0.0f, 255.0f);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.mace_wind_burst.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(LAUNCH_SPEED, FRAGILITY_SECONDS, FRAGILITY_AMPLIFIER);
    }

    @Override
    public void afterDamageDealt(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                 float damage, float dealt, List<ProtocolEffectEntry> entries) {
        if (!source.is(DamageTypes.MACE_SMASH) || !CombatUtil.isMelee(attacker, source) || !victim.isAlive()) {
            return;
        }
        float launch = 0.0f;
        for (ProtocolEffectEntry entry : entries) {
            int ticks = Math.max(1, EffectUtil.ticks(entry.number(FRAGILITY_SECONDS)));
            int amplifier = Math.round(entry.number(FRAGILITY_AMPLIFIER));
            victim.addEffect(new MobEffectInstance(ModEffects.FRAGILITY, ticks, amplifier), attacker);
            launch += entry.number(LAUNCH_SPEED);
        }
        if (launch > 0.0f) {
            float speed = launch;
            AttackContext.afterAttack(attacker, () -> launch(victim, speed));
        }
    }

    private static void launch(LivingEntity victim, float speed) {
        if (!victim.isAlive()) {
            return;
        }
        double resistance = Math.max(0.0, Math.min(1.0, victim.getAttributeValue(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE)));
        double power = speed * (1.0 - resistance);
        if (power > 0.0) {
            MotionUtil.push(victim, 0.0, power, 0.0);
        }
    }

}
