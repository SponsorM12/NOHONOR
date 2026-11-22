package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.AttackContext;
import zver.nohonor.protocol.effect.util.EffectUtil;

import java.util.List;

//Fragility On Critical Hit: критический ближний удар игрока накладывает на цель Хрупкость и дополнительно отбрасывает её.
//  1) Хрупкость: после урона (только если удар прошёл и цель жива). Крит - любой: прыжком, Airborne Critical Hits, шанс от Critical Hit Chance Bonus.
//     Смэш булавой тоже крит, если игрок падал и бил с полным зарядом (как в ванили).
//  2) Отбрасывание: добавка к ванильному отбрасыванию удара, как у зачарования Отбрасывание. Цель отлетает по взгляду бьющего,
//     с теми же правилами, что у зачарования (сопротивление отбрасыванию цели, сброс спринта бьющего). Работает через
//     ванильный расчёт отбрасывания удара (LivingEntity.getKnockback), поэтому цели-игроки получают его так же, как от чар.
//Параметры:
//  duration_seconds - длительность Хрупкости, секунд. По умолчанию 4
//  amplifier        - уровень Хрупкости с нуля, как в ванили: 0 = Хрупкость I, 1 = Хрупкость II. По умолчанию 0
//  knockback_level  - сила отбрасывания в уровнях зачарования Отбрасывание (1 = Отбрасывание I; 0 = без отбрасывания). По умолчанию 1
//Несколько флагов: Хрупкость накладывается от каждого (ванильные правила слияния), отбрасывание складывается.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"fragility_on_critical_hit",params:{duration_seconds:6f,amplifier:1f}}]}]
public class FragilityOnCriticalHitProtocolEffect implements ProtocolEffect {

    public static final ParamSpec DURATION_SECONDS = ParamSpec.number("duration_seconds", 4.0f, 0.05f, 3600.0f);
    public static final ParamSpec AMPLIFIER = ParamSpec.number("amplifier", 0.0f, 0.0f, 255.0f);
    public static final ParamSpec KNOCKBACK_LEVEL = ParamSpec.number("knockback_level", 1.0f, 0.0f, 100.0f);

    //Сколько отбрасывания даёт один уровень Отбрасывания (LivingEntity.getKnockback: Отбрасывание I даёт 1, делится на 2)
    private static final float KNOCKBACK_PER_LEVEL = 0.5f;

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.fragility_on_critical_hit.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(DURATION_SECONDS, AMPLIFIER, KNOCKBACK_LEVEL);
    }

    @Override
    public void afterDamageDealt(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                 float damage, float dealt, List<ProtocolEffectEntry> entries) {
        if (!victim.isAlive() || !AttackContext.isCritical(attacker, victim)) {
            return;
        }
        for (ProtocolEffectEntry entry : entries) {
            int ticks = Math.max(1, EffectUtil.ticks(entry.number(DURATION_SECONDS)));
            int amplifier = Math.round(entry.number(AMPLIFIER));
            victim.addEffect(new MobEffectInstance(ModEffects.FRAGILITY, ticks, amplifier), attacker);
        }
    }

    @Override
    public float criticalKnockback(ServerPlayer attacker, Entity target, List<ProtocolEffectEntry> entries) {
        float total = 0.0f;
        for (ProtocolEffectEntry entry : entries) {
            total += entry.number(KNOCKBACK_LEVEL) * KNOCKBACK_PER_LEVEL;
        }
        return total;
    }

}
