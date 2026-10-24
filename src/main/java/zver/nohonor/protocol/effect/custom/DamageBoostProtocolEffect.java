package zver.nohonor.protocol.effect.custom;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.NOHONOR;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

public class DamageBoostProtocolEffect implements ProtocolEffect {

    //Тот же id, что был у syncAttackDamage
    private static final Identifier ATTACK_DAMAGE_ID =
            Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "protocol_attack_damage");

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.damage_boost.desc";
    }

    //+1 к урону за один флаг, если в /give не указано value
    @Override
    public float defaultValue() {
        return 1.0f;
    }

    //Как зелье Силы: +value к атрибуту ATTACK_DAMAGE.
    //Все флаги складываются: два протокола +3 и +2 дают +5
    @Override
    public List<ProtocolAttributeModifier> attributeModifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        double bonus = 0.0;
        for (ProtocolEffectEntry entry : entries) {
            bonus += valueOf(entry);
        }
        return List.of(new ProtocolAttributeModifier(
                Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE_ID, bonus, AttributeModifier.Operation.ADD_VALUE));
    }

}