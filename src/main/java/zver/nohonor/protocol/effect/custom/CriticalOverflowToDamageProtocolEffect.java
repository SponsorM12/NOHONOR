package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import zver.nohonor.attribute.ModAttributes;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Storm Blade: излишек критического шанса над 100% конвертируется в крит-урон: 1% излишка = 0.5% крит-урона.
//Читает ИТОГОВОЕ значение атрибута (включая предметы и другие протоколы), поэтому работает в паре с
//Furious Attacker, Serrated Blade и будущими предметами со статом "Critical Hit Chance".
//Множитель применяется только к уже решённому криту (как Critical Damage Bonus).
public class CriticalOverflowToDamageProtocolEffect implements ProtocolEffect {
    @Override
    public String descriptionKey() {
        return "protocol.nohonor.critical_overflow_to_damage.desc";
    }

    @Override
    public float criticalMultiplier(ServerPlayer attacker, Entity target, List<ProtocolEffectEntry> entries) {
        double over = attacker.getAttributeValue(ModAttributes.CRITICAL_HIT_CHANCE) - 1.0;
        return over <= 0.0 ? 1.0f : (float) (1.0 + over * 0.5);
    }

}