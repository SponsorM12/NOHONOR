package zver.nohonor.protocol.effect.custom;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import zver.nohonor.NOHONOR;
import zver.nohonor.attribute.ModAttributes;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Furious Attacker: +100% критического шанса. Работает через атрибут nohonor:critical_hit_chance:
//итоговое значение читает ProtocolManager.decideCritical на каждом ближнем ударе с зарядом >90%.
//Без параметров: эффект фиксированный. Параметры протокольного решения (запрет крита) применяются раньше шанса.
public class GuaranteedCriticalHitProtocolEffect implements ProtocolEffect {
    @Override
    public String descriptionKey() {
        return "protocol.nohonor.guaranteed_critical_hit.desc";
    }

    @Override
    public List<ProtocolAttributeModifier> attributeModifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of(new ProtocolAttributeModifier(
                ModAttributes.CRITICAL_HIT_CHANCE,
                Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "protocol_guaranteed_critical_hit_crit_chance"),
                1.0, AttributeModifier.Operation.ADD_VALUE));
    }

}