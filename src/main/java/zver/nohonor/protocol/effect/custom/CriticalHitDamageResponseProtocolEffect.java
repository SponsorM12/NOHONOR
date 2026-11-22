package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.AttackContext;
import zver.nohonor.protocol.effect.util.EffectUtil;

import java.util.List;

//Critical Hit Damage Response ("антикрит"): ответ на критический удар и смэш булавой.
//Срабатывает, когда по игроку попадают:
//  - ближним КРИТИЧЕСКИМ ударом другого игрока (прыжок, Airborne Critical Hits, Critical Hit Chance Bonus - неважно откуда крит);
//  - смэшем булавой (урон типа mace_smash, от игрока или моба).
//Что происходит:
//  1) такой удар наносит меньше урона (срез в начале hurtServer, ДО брони и чар, как у Full Health Damage Reduction);
//  2) после попадания игрок лечится на процент от максимума здоровья (через LivingEntity.heal: лечение множится/режется
//     протоколами Healing Effectiveness Bonus и Lich, как любое другое);
//  3) после попадания снимаются все вредные эффекты (категория HARMFUL: Яд, Слабость, Раскол, Хрупкость и т.д.).
//     Вредные эффекты, которые удар накладывает САМ (Fragility On Critical Hit, Mace Wind Burst), накладываются раньше и тоже снимаются.
//Лечение и снятие - только если игрок выжил после удара. Крит стрелами и другие не-ближние криты не считаются.
//Параметры:
//  damage_reduction_percent - на сколько процентов меньше урон от крита/смэша. По умолчанию 50
//  heal_percent             - сколько процентов максимума здоровья вернуть. По умолчанию 10 (0 - не лечить)
//  clear_debuffs            - да (по умолчанию): снимать вредные эффекты; нет: не снимать
//Несколько флагов: срезы ПЕРЕМНОЖАЮТСЯ, лечение складывается, снятие - если включено хотя бы у одного.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"critical_hit_damage_response",params:{heal_percent:20f}}]}]
public class CriticalHitDamageResponseProtocolEffect implements ProtocolEffect {

    public static final ParamSpec DAMAGE_REDUCTION_PERCENT = ParamSpec.number("damage_reduction_percent", 50.0f, 0.0f, 100.0f);
    public static final ParamSpec HEAL_PERCENT = ParamSpec.number("heal_percent", 10.0f, 0.0f, 100.0f);
    public static final ParamSpec CLEAR_DEBUFFS = ParamSpec.toggle("clear_debuffs", true);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.critical_hit_damage_response.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(DAMAGE_REDUCTION_PERCENT, HEAL_PERCENT, CLEAR_DEBUFFS);
    }

    //Удар по игроку - критический ближний удар игрока или смэш булавой
    private static boolean isCriticalOrSmash(ServerPlayer victim, DamageSource source) {
        if (source.is(DamageTypes.MACE_SMASH)) {
            return true;
        }
        return source.getEntity() instanceof ServerPlayer attacker && AttackContext.isCritical(attacker, victim);
    }

    @Override
    public float modifyIncomingDamage(ServerPlayer victim, DamageSource source,
                                      float damage, List<ProtocolEffectEntry> entries) {
        if (!isCriticalOrSmash(victim, source)) {
            return damage;
        }
        for (ProtocolEffectEntry entry : entries) {
            damage *= 1.0f - entry.number(DAMAGE_REDUCTION_PERCENT) / 100.0f;
        }
        return damage;
    }

    @Override
    public void afterDamageTaken(ServerPlayer victim, DamageSource source, List<ProtocolEffectEntry> entries) {
        if (!isCriticalOrSmash(victim, source)) {
            return;
        }
        float healPercent = 0.0f;
        boolean clear = false;
        for (ProtocolEffectEntry entry : entries) {
            healPercent += entry.number(HEAL_PERCENT);
            clear |= entry.toggle(CLEAR_DEBUFFS);
        }
        if (healPercent > 0.0f) {
            victim.heal(victim.getMaxHealth() * healPercent / 100.0f);
        }
        if (clear) {
            for (MobEffectInstance effect : EffectUtil.harmfulEffects(victim)) {
                victim.removeEffect(effect.getEffect());
            }
        }
    }

}
