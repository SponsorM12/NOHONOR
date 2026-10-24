package zver.nohonor.protocol.effect.custom;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.NOHONOR;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

public class OgreProtocolEffect implements ProtocolEffect {

    //Значения как у эффекта зелья Giant (GiantEffect):
    //размер +25%, здоровье +10%, дальности (блоки и сущности) +12.5%.
    //ADD_MULTIPLIED_BASE, как и у Giant: с зельем они складываются (оба дают +0.25 к размеру -> x1.5)
    private static final double SCALE_BONUS = 0.25;
    private static final double HEALTH_BONUS = 0.10;
    private static final double REACH_BONUS = 0.125;

    private static final Identifier SCALE_ID = id("protocol_ogre_scale");
    private static final Identifier HEALTH_ID = id("protocol_ogre_health");
    private static final Identifier ENTITY_RANGE_ID = id("protocol_ogre_entity_range");
    private static final Identifier BLOCK_RANGE_ID = id("protocol_ogre_block_range");

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.ogre.desc";
    }

    //Сила одного флага: 1.0 = ровно значения выше. Флаги складываются, как у всех эффектов
    @Override
    public float defaultValue() {
        return 1.0f;
    }

    @Override
    public List<ProtocolAttributeModifier> attributeModifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        double power = 0.0;
        for (ProtocolEffectEntry entry : entries) {
            power += valueOf(entry);
        }
        return List.of(
                modifier(Attributes.SCALE, SCALE_ID, SCALE_BONUS * power),
                modifier(Attributes.MAX_HEALTH, HEALTH_ID, HEALTH_BONUS * power),
                modifier(Attributes.ENTITY_INTERACTION_RANGE, ENTITY_RANGE_ID, REACH_BONUS * power),
                modifier(Attributes.BLOCK_INTERACTION_RANGE, BLOCK_RANGE_ID, REACH_BONUS * power));
    }

    private static ProtocolAttributeModifier modifier(Holder<Attribute> attribute, Identifier id, double amount) {
        return new ProtocolAttributeModifier(attribute, id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, path);
    }

}