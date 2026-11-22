package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Critical Damage Bonus: критические удары бьют сильнее.
//Умножает КРИТ-множитель ванили (в ваниле крит = урон оружия x1.5, Player.attack: baseDamage *= 1.5F):
//  при +50% крит-множитель становится 1.5 * 1.5 = 2.25 (а не 2.0: бонус мультипликативный, так решил Max).
//Множится урон самого оружия (до прибавки от чар): так же, как ванильные x1.5.
//Работает для любого крита: прыжком, от Airborne Critical Hits, от Critical Hit Chance Bonus.
//Параметры:
//  bonus_percent - прибавка к крит-множителю, %. По умолчанию 50
//Несколько флагов (и другие протоколы с бонусом к криту: Axe Critical Damage Bonus, Critical Hit Chance Bonus) ПЕРЕМНОЖАЮТСЯ.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"critical_damage_bonus",params:{bonus_percent:100f}}]}]
public class CriticalDamageBonusProtocolEffect implements ProtocolEffect {

    public static final ParamSpec BONUS_PERCENT = ParamSpec.number("bonus_percent", 50.0f, 0.0f, 1000.0f);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.critical_damage_bonus.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(BONUS_PERCENT);
    }

    @Override
    public float criticalMultiplier(ServerPlayer attacker, Entity target, List<ProtocolEffectEntry> entries) {
        float factor = 1.0f;
        for (ProtocolEffectEntry entry : entries) {
            factor *= 1.0f + entry.number(BONUS_PERCENT) / 100.0f;
        }
        return factor;
    }

}
