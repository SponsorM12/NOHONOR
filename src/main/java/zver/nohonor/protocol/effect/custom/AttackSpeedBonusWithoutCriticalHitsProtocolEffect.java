package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.CritVote;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Attack Speed Bonus Without Critical Hits: +N% к скорости атаки, но критических ударов нет совсем.
//Скорость: ATTACK_SPEED, ADD_MULTIPLIED_BASE (проценты от скорости атаки с оружием в руке: меч 1.6 -> 2.66 при +66%).
//Критов нет: протокол голосует "запретить крит" (CritVote.DENY) - сильнее любого другого протокола, который крит даёт
//(Airborne Critical Hits, Critical Hit Chance Bonus) и сильнее ванильного крита при падении.
//Запрет действует на ближние удары игрока. Критические выстрелы из лука - другая механика ванили, протокол её не трогает.
//Параметры:
//  attack_speed_bonus_percent - бонус скорости атаки, %. По умолчанию 66
//Скорости нескольких протоколов складываются (66% + 66% = +132% базы), запрет крита от двух - тот же один запрет.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"attack_speed_bonus_without_critical_hits",params:{attack_speed_bonus_percent:30f}}]}]
public class AttackSpeedBonusWithoutCriticalHitsProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec ATTACK_SPEED_BONUS_PERCENT =
            ParamSpec.number("attack_speed_bonus_percent", 66.0f, -100.0f, 1000.0f);

    private static final Slot SPEED = slot(Attributes.ATTACK_SPEED, "protocol_attack_speed_bonus_without_critical_hits",
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    private static final List<Slot> SLOTS = List.of(SPEED);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.attack_speed_bonus_without_critical_hits.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(ATTACK_SPEED_BONUS_PERCENT);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of(SPEED.with(percentSum(entries, ATTACK_SPEED_BONUS_PERCENT)));
    }

    @Override
    public CritVote criticalVote(ServerPlayer attacker, Entity target, List<ProtocolEffectEntry> entries) {
        return CritVote.DENY;
    }

}
