package zver.nohonor.protocol.effect.custom;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import zver.nohonor.NOHONOR;
import zver.nohonor.attribute.ModAttributes;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Serrated Blade: все бонусы критического шанса удвоены, но крит-урон -25%.
//Удвоение реализовано "зеркальным" модификатором: amount равен текущему значению атрибута без нашего
//собственного модификатора (все вклады в этот атрибут - ADD_VALUE, поэтому вычитание точно).
//id фиксирован, amount зависит от состояния игрока - разрешено контрактом attributeModifiers.
//crit damage: х0.75, перемножается с остальными крит-множителями (как у любого крит-бонуса).
public class DoubledCritChanceReducedCritDamageProtocolEffect implements ProtocolEffect {
    public static final Identifier CRIT_CHANCE_ID = Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "protocol_doubled_crit_chance_reduced_crit_damage_crit_chance");

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.doubled_crit_chance_reduced_crit_damage.desc";
    }

    @Override
    public List<ProtocolAttributeModifier> attributeModifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        AttributeInstance instance = player.getAttribute(ModAttributes.CRITICAL_HIT_CHANCE);
        if (instance == null) {
            return List.of();
        }
        AttributeModifier self = instance.getModifier(CRIT_CHANCE_ID);
        double others = instance.getValue() - (self != null ? self.amount() : 0.0);
        return List.of(new ProtocolAttributeModifier(
                ModAttributes.CRITICAL_HIT_CHANCE, CRIT_CHANCE_ID, others, AttributeModifier.Operation.ADD_VALUE));
    }

    @Override
    public float criticalMultiplier(ServerPlayer attacker, Entity target, List<ProtocolEffectEntry> entries) {
        return 0.75f;
    }

}
