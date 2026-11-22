package zver.nohonor.protocol.effect.custom;

import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Mace Fall Distance Bonus: смэш булавой считается так, будто игрок падал на N блоков дальше.
//Булава бьёт тем сильнее, чем с большей высоты упал игрок (ванильная формула MaceItem.getAttackDamageBonus: до 3 блоков +4 за блок,
//до 8 блоков +2 за блок, дальше +1 за блок; чары Плотность умножаются на дистанцию падения). Протокол прибавляет к дистанции
//дополнительные блоки ТОЛЬКО в этой формуле - сама работа булавы не меняется:
//  - смэш по-прежнему включается только при реальном падении больше 1.5 блоков (без падения бонуса нет);
//  - "тяжёлый" смэш (звук, удвоенное отбрасывание соседей) определяется по настоящей дистанции падения;
//  - ванильный сброс дистанции падения после удара остаётся.
//Правка урона - в MaceItemProtocolMixin (расчёт бонуса булавы), здесь только число.
//Параметры:
//  extra_fall_blocks - сколько блоков падения прибавляется. По умолчанию 8
//Несколько флагов складываются (8 + 8 = 16 блоков).
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"mace_fall_distance_bonus",params:{extra_fall_blocks:4f}}]}]
public class MaceFallDistanceBonusProtocolEffect implements ProtocolEffect {

    public static final ParamSpec EXTRA_FALL_BLOCKS = ParamSpec.number("extra_fall_blocks", 8.0f, 0.0f, 1000.0f);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.mace_fall_distance_bonus.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(EXTRA_FALL_BLOCKS);
    }

    //Для MaceItemProtocolMixin: сколько блоков падения прибавить (entries - флаги этого протокола у игрока; пусто = 0)
    public static float extraFallDistance(List<ProtocolEffectEntry> entries) {
        float total = 0.0f;
        for (ProtocolEffectEntry entry : entries) {
            total += entry.number(EXTRA_FALL_BLOCKS);
        }
        return total;
    }

}
