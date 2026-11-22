package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Bow Damage From Distance: урон стрел растёт с расстоянием до цели.
//За каждые distance_per_bonus блоков - прибавка bonus_per_distance_percent%: по умолчанию на 64 блоках +100% (урон x2),
//на 128 блоках +200% (x3), на 32 блоках +50%. Растёт непрерывно, потолка нет.
//Расстояние - между бьющим и целью В МОМЕНТ ПОПАДАНИЯ (от ног до ног): игра не помнит, откуда вылетела стрела,
//поэтому используется текущее место стрелка.
//"Стрела" = урон типа minecraft:arrow (стрелы из лука и арбалета, обычные, спектральные и с зельем). Трезубец, снежки и т.п. не считаются.
//Параметры:
//  distance_per_bonus          - за сколько блоков начисляется бонус. По умолчанию 64
//  bonus_per_distance_percent  - сколько процентов за эту дистанцию. По умолчанию 100
//Несколько флагов ПЕРЕМНОЖАЮТСЯ.
//Пример (+50% на каждые 32 блока): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"bow_damage_from_distance",params:{distance_per_bonus:32f,bonus_per_distance_percent:50f}}]}]
public class BowDamageFromDistanceProtocolEffect implements ProtocolEffect {

    public static final ParamSpec DISTANCE_PER_BONUS = ParamSpec.number("distance_per_bonus", 32.0f, 0.1f, 100000.0f);
    public static final ParamSpec BONUS_PER_DISTANCE_PERCENT =
            ParamSpec.number("bonus_per_distance_percent", 100.0f, -100.0f, 100000.0f);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.bow_damage_from_distance.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(DISTANCE_PER_BONUS, BONUS_PER_DISTANCE_PERCENT);
    }

    @Override
    public float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                   float damage, List<ProtocolEffectEntry> entries) {
        if (!source.is(DamageTypes.ARROW)) {
            return damage;
        }
        double distance = Math.sqrt(attacker.distanceToSqr(victim));
        for (ProtocolEffectEntry entry : entries) {
            double bonusPercent = distance / entry.number(DISTANCE_PER_BONUS) * entry.number(BONUS_PER_DISTANCE_PERCENT);
            damage *= (float) (1.0 + bonusPercent / 100.0);
        }
        return damage;
    }

}
