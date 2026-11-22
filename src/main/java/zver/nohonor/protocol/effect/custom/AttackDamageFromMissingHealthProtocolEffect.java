package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Attack Damage From Missing Health: чем меньше здоровья у САМОГО бьющего, тем сильнее его урон.
//Линейно, как решил Max: +1% урона за каждый 1% потерянного здоровья, но не больше max_damage_bonus_percent.
//Считается по здоровью бьющего в момент удара (золотые сердца не в счёт): 50% здоровья = +50%, 10% здоровья = +60% (потолок).
//Параметры:
//  max_damage_bonus_percent - потолок прибавки, %. По умолчанию 60
//Действует на любой урон игрока (ближний, стрелы и т.д.), кроме урона самому себе.
//Несколько флагов ПЕРЕМНОЖАЮТСЯ (каждый со своим потолком).
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"attack_damage_from_missing_health",params:{max_damage_bonus_percent:100f}}]}]
public class AttackDamageFromMissingHealthProtocolEffect implements ProtocolEffect {

    public static final ParamSpec MAX_DAMAGE_BONUS_PERCENT =
            ParamSpec.number("max_damage_bonus_percent", 60.0f, 0.0f, 10000.0f);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.attack_damage_from_missing_health.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(MAX_DAMAGE_BONUS_PERCENT);
    }

    @Override
    public float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                   float damage, List<ProtocolEffectEntry> entries) {
        float maxHealth = attacker.getMaxHealth();
        if (maxHealth <= 0.0f) {
            return damage;
        }
        float missingPercent = Mth.clamp((maxHealth - attacker.getHealth()) / maxHealth * 100.0f, 0.0f, 100.0f);
        for (ProtocolEffectEntry entry : entries) {
            float bonus = Math.min(missingPercent, entry.number(MAX_DAMAGE_BONUS_PERCENT));
            damage *= 1.0f + bonus / 100.0f;
        }
        return damage;
    }

}
