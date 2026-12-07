package zver.nohonor.protocol.effect.custom;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.NOHONOR;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Ogre: значения как у эффекта зелья Giant (GiantEffect): размер +25%, здоровье +10%, дальности (блоки и сущности) +12.5%.
//ADD_MULTIPLIED_BASE, как и у Giant: с зельем они складываются (оба дают +0.25 к размеру -> x1.5).
//Без параметров работает ровно как раньше. Настройки (проценты, как и в остальных протоколах):
//  scale_bonus_percent      - размер, %. По умолчанию 25
//  max_health_bonus_percent - максимальное здоровье, %. По умолчанию 10
//  reach_bonus_percent      - дальность ударов и блоков, %. По умолчанию 12.5
//Сила флага (value, по умолчанию 1.0) по-прежнему умножает ВСЕ три бонуса сразу: value 2 = вдвое больше всего.
//Пример: /give @s nohonor:protocol_calm[nohonor:protocol_data={effects:[{effect:"ogre",params:{scale_bonus_percent:50f,reach_bonus_percent:0f}}]}]
public class SizeAndReachIncreaseProtocolEffect implements ProtocolEffect {

    public static final ParamSpec SCALE_BONUS_PERCENT = ParamSpec.number("scale_bonus_percent", 25.0f, -90.0f, 1500.0f);
    public static final ParamSpec MAX_HEALTH_BONUS_PERCENT = ParamSpec.number("max_health_bonus_percent", 10.0f, -99.0f, 10000.0f);
    public static final ParamSpec REACH_BONUS_PERCENT = ParamSpec.number("reach_bonus_percent", 12.5f, -100.0f, 1000.0f);

    private static final Identifier SCALE_ID = id("protocol_ogre_scale");
    private static final Identifier HEALTH_ID = id("protocol_ogre_health");
    private static final Identifier ENTITY_RANGE_ID = id("protocol_ogre_entity_range");
    private static final Identifier BLOCK_RANGE_ID = id("protocol_ogre_block_range");

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.size_and_reach_increase.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(SCALE_BONUS_PERCENT, MAX_HEALTH_BONUS_PERCENT, REACH_BONUS_PERCENT);
    }

    //Сила одного флага: 1.0 = ровно значения выше. Флаги складываются, как у всех эффектов
    @Override
    public float defaultValue() {
        return 1.0f;
    }

    @Override
    public List<ProtocolAttributeModifier> attributeModifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        double scale = 0.0;
        double health = 0.0;
        double reach = 0.0;
        for (ProtocolEffectEntry entry : entries) {
            double power = valueOf(entry);
            scale += power * entry.number(SCALE_BONUS_PERCENT) / 100.0;
            health += power * entry.number(MAX_HEALTH_BONUS_PERCENT) / 100.0;
            reach += power * entry.number(REACH_BONUS_PERCENT) / 100.0;
        }
        return List.of(
                modifier(Attributes.SCALE, SCALE_ID, scale),
                modifier(Attributes.MAX_HEALTH, HEALTH_ID, health),
                modifier(Attributes.ENTITY_INTERACTION_RANGE, ENTITY_RANGE_ID, reach),
                modifier(Attributes.BLOCK_INTERACTION_RANGE, BLOCK_RANGE_ID, reach));
    }

    private static ProtocolAttributeModifier modifier(Holder<Attribute> attribute, Identifier id, double amount) {
        return new ProtocolAttributeModifier(attribute, id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, path);
    }

}
