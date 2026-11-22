package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import zver.nohonor.protocol.effect.CritVote;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.CritRules;

import java.util.List;

//Airborne Critical Hits: пока игрок в воздухе (не стоит на земле), все его удары - критические.
//В ванили крит требует именно ПАДАТЬ (fallDistance > 0) и не бежать (спринт); здесь хватает просто оторваться от земли:
//удар на подъёме прыжка, в прыжке со спринтом, с края блока - крит. Полный заряд атаки (>90%) нужен, как в ванили.
//Остальные ванильные запреты остаются: нет крита на лестнице и лианах, в воде, при Слепоте и верхом.
//Параметров нет. Не складывается с запретом крита (Attack Speed Bonus Without Critical Hits): запрет сильнее.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"airborne_critical_hits"}]}]
public class AirborneCriticalHitsProtocolEffect implements ProtocolEffect {

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.airborne_critical_hits.desc";
    }

    @Override
    public CritVote criticalVote(ServerPlayer attacker, Entity target, List<ProtocolEffectEntry> entries) {
        if (!attacker.onGround() && CritRules.allowedWithoutJump(attacker, target)) {
            return CritVote.FORCE;
        }
        return CritVote.NONE;
    }

}
