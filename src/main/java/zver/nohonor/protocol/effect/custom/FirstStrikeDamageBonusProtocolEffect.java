package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//First Strike Damage Bonus: урон по цели, у которой почти всё здоровье, растёт.
//Бонус действует, пока у цели здоровья СТРОГО больше порога. Порог считается ДО удара: по здоровью цели в момент попадания.
//Параметры:
//  health_threshold_percent - порог здоровья цели, % от её максимума. По умолчанию 90
//  damage_bonus_percent     - прибавка к урону, %. По умолчанию 90 (то есть урон x1.9)
//Действует на любой урон игрока (ближний, стрелы и т.д.) по любой живой цели, кроме самого игрока.
//Несколько флагов ПЕРЕМНОЖАЮТСЯ (x1.9 и x1.9 = x3.61), каждый флаг сам смотрит на свой порог.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"first_strike_damage_bonus",params:{health_threshold_percent:50f,damage_bonus_percent:30f}}]}]
public class FirstStrikeDamageBonusProtocolEffect implements ProtocolEffect {

    public static final ParamSpec HEALTH_THRESHOLD_PERCENT =
            ParamSpec.number("health_threshold_percent", 90.0f, 0.0f, 100.0f);
    public static final ParamSpec DAMAGE_BONUS_PERCENT =
            ParamSpec.number("damage_bonus_percent", 90.0f, -100.0f, 10000.0f);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.first_strike_damage_bonus.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(HEALTH_THRESHOLD_PERCENT, DAMAGE_BONUS_PERCENT);
    }

    @Override
    public float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                   float damage, List<ProtocolEffectEntry> entries) {
        float maxHealth = victim.getMaxHealth();
        if (maxHealth <= 0.0f) {
            return damage;
        }
        float healthPercent = victim.getHealth() / maxHealth * 100.0f;
        for (ProtocolEffectEntry entry : entries) {
            if (healthPercent > entry.number(HEALTH_THRESHOLD_PERCENT)) {
                damage *= 1.0f + entry.number(DAMAGE_BONUS_PERCENT) / 100.0f;
            }
        }
        return damage;
    }

}
