package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.EffectUtil;

import java.util.List;

//Shatter On Heavy Hit: сильный удар игрока накладывает на цель Раскол.
//Порядок такой, как просил Max: сначала урон НАНЕСЁН, потом (только если удар прошёл) накладывается эффект.
//Хук afterDamageDealt: он срабатывает после hurtServer и только если удар состоялся (цель не неуязвима, удар не отбит щитом целиком).
//Параметры:
//  damage_threshold - порог урона: срабатывает, если урон СТРОГО больше. По умолчанию 14
//  duration_seconds - длительность Раскола, секунд. По умолчанию 6
//  amplifier        - уровень Раскола с нуля, как в ванили: 0 = Раскол I, 1 = Раскол II. По умолчанию 0
//  after_armor      - какой урон сравнивать с порогом. 1 (по умолчанию) = ФАКТИЧЕСКИЙ: сколько цель реально потеряла
//                     (здоровье + золотые сердца) после брони, чар, Стойкости и окна неуязвимости;
//                     0 = урон удара на входе, ДО брони (с бонусами других протоколов самого бьющего)
//Цель не убита (мёртвым Раскол не нужен). Иммунитет цели к Расколу (shatter_immunity и т.п.) отменяет наложение сам.
//Несколько флагов: каждый со своими числами; если они накладывают Раскол разных уровней, действуют ванильные правила слияния.
//Известное ограничение: если удар поднял цель на Тотеме бессмертия, фактический урон считается уже после воскрешения
//(здоровье вернулось к 1), и Раскол может не наложиться - для этого случая поставь after_armor:0f.
//Пример (порог 5, Раскол II на 10 секунд): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"shatter_on_heavy_hit",params:{damage_threshold:5f,duration_seconds:10f,amplifier:1f}}]}]
public class ShatterOnHeavyHitProtocolEffect implements ProtocolEffect {

    public static final ParamSpec DAMAGE_THRESHOLD = ParamSpec.number("damage_threshold", 14.0f, 0.0f, 100000.0f);
    public static final ParamSpec DURATION_SECONDS = ParamSpec.number("duration_seconds", 6.0f, 0.05f, 3600.0f);
    public static final ParamSpec AMPLIFIER = ParamSpec.number("amplifier", 0.0f, 0.0f, 255.0f);
    public static final ParamSpec AFTER_ARMOR = ParamSpec.toggle("after_armor", true);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.shatter_on_heavy_hit.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(DAMAGE_THRESHOLD, DURATION_SECONDS, AMPLIFIER, AFTER_ARMOR);
    }

    @Override
    public void afterDamageDealt(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                 float damage, float dealt, List<ProtocolEffectEntry> entries) {
        if (!victim.isAlive()) {
            return;
        }
        for (ProtocolEffectEntry entry : entries) {
            float measured = entry.toggle(AFTER_ARMOR) ? dealt : damage;
            if (measured > entry.number(DAMAGE_THRESHOLD)) {
                int ticks = Math.max(1, EffectUtil.ticks(entry.number(DURATION_SECONDS)));
                int amplifier = Math.round(entry.number(AMPLIFIER));
                victim.addEffect(new MobEffectInstance(ModEffects.SHATTER, ticks, amplifier), attacker);
            }
        }
    }

}