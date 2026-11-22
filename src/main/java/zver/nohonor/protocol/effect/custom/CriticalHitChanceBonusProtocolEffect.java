package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import zver.nohonor.protocol.effect.CritVote;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.CritRules;

import java.util.List;

//Critical Hit Chance Bonus: шанс критического удара без прыжка и усиление всех критов.
//  1) Шанс: каждый ближний удар с полным зарядом (>90%), который в ванили НЕ был бы критом, с вероятностью chance_percent
//     становится критическим. Прыгать не нужно, спринт не мешает. Остальные ванильные запреты остаются:
//     нет крита на лестнице и лианах, в воде, при Слепоте и верхом.
//  2) Усиление: пока протокол надет, ВСЕ криты игрока (и ванильные, и по шансу) бьют на crit_damage_bonus_percent % сильнее.
//     Как и Critical Damage Bonus, это множитель крит-множителя ванили (x1.5), и они перемножаются.
//Параметры:
//  chance_percent            - шанс крита без прыжка, %. По умолчанию 20
//  crit_damage_bonus_percent - прибавка к урону всех критов, %. По умолчанию 20
//Несколько флагов: шансы бросаются отдельно (два по 20% дают 36%), усиления перемножаются.
//Запрет крита (Attack Speed Bonus Without Critical Hits) сильнее шанса.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"critical_hit_chance_bonus",params:{chance_percent:50f}}]}]
public class CriticalHitChanceBonusProtocolEffect implements ProtocolEffect {

    public static final ParamSpec CHANCE_PERCENT = ParamSpec.number("chance_percent", 20.0f, 0.0f, 100.0f);
    public static final ParamSpec CRIT_DAMAGE_BONUS_PERCENT =
            ParamSpec.number("crit_damage_bonus_percent", 20.0f, 0.0f, 1000.0f);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.critical_hit_chance_bonus.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(CHANCE_PERCENT, CRIT_DAMAGE_BONUS_PERCENT);
    }

    @Override
    public CritVote criticalVote(ServerPlayer attacker, Entity target, List<ProtocolEffectEntry> entries) {
        if (!CritRules.allowedWithoutJump(attacker, target)) {
            return CritVote.NONE;
        }
        for (ProtocolEffectEntry entry : entries) {
            if (attacker.getRandom().nextFloat() * 100.0f < entry.number(CHANCE_PERCENT)) {
                return CritVote.FORCE;
            }
        }
        return CritVote.NONE;
    }

    @Override
    public float criticalMultiplier(ServerPlayer attacker, Entity target, List<ProtocolEffectEntry> entries) {
        float factor = 1.0f;
        for (ProtocolEffectEntry entry : entries) {
            factor *= 1.0f + entry.number(CRIT_DAMAGE_BONUS_PERCENT) / 100.0f;
        }
        return factor;
    }

}
