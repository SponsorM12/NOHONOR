package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Size And Reach Bonus: игрок крупнее, дотягивается дальше, крепче и сильнее отбрасывает.
//  height_bonus         - прибавка роста в блоках (SCALE, ADD_MULTIPLIED_BASE; от роста игрока 1.8: +1 блок = +0.556 масштаба). По умолчанию 1
//  armor_bonus_percent  - броня больше на N% (ARMOR, ADD_MULTIPLIED_TOTAL; множитель ко всей броне). По умолчанию 50
//  reach_bonus_percent  - дальность удара по сущностям и ломания/установки блоков больше на N% (ADD_MULTIPLIED_BASE).
//                         По умолчанию 25 (у Ogre: размер +25%, дальность +12.5% - здесь размер растёт сильнее, и дальность тоже)
//  knockback_bonus      - сила отбрасывания при ударе (ATTACK_KNOCKBACK, ADD_VALUE; 1 = как зачарование Отбрасывание I). По умолчанию 1
//Значения reach и knockback по умолчанию выбраны "по тенденции" (как у Ogre) - при желании меняются параметрами или прямо здесь.
//Несколько флагов: рост, дальность и отбрасывание складываются, броня перемножается.
//Потолок брони в ванили - 30.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"size_and_reach_bonus",params:{height_bonus:2f,knockback_bonus:2f}}]}]
public class SizeAndReachBonusProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec HEIGHT_BONUS = ParamSpec.number("height_bonus", 1.0f, 0.0f, 10.0f);
    public static final ParamSpec ARMOR_BONUS_PERCENT = ParamSpec.number("armor_bonus_percent", 50.0f, -100.0f, 1000.0f);
    public static final ParamSpec REACH_BONUS_PERCENT = ParamSpec.number("reach_bonus_percent", 25.0f, -100.0f, 1000.0f);
    public static final ParamSpec KNOCKBACK_BONUS = ParamSpec.number("knockback_bonus", 1.0f, 0.0f, 5.0f);

    //Рост игрока в блоках: от него считается масштаб
    private static final double PLAYER_HEIGHT = 1.8;

    private static final Slot SCALE = slot(Attributes.SCALE, "protocol_size_and_reach_bonus_scale",
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    private static final Slot ARMOR = slot(Attributes.ARMOR, "protocol_size_and_reach_bonus_armor",
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    private static final Slot ENTITY_RANGE = slot(Attributes.ENTITY_INTERACTION_RANGE, "protocol_size_and_reach_bonus_entity_range",
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    private static final Slot BLOCK_RANGE = slot(Attributes.BLOCK_INTERACTION_RANGE, "protocol_size_and_reach_bonus_block_range",
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    private static final Slot KNOCKBACK = slot(Attributes.ATTACK_KNOCKBACK, "protocol_size_and_reach_bonus_knockback",
            AttributeModifier.Operation.ADD_VALUE);
    private static final List<Slot> SLOTS = List.of(SCALE, ARMOR, ENTITY_RANGE, BLOCK_RANGE, KNOCKBACK);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.size_and_reach_bonus.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(HEIGHT_BONUS, ARMOR_BONUS_PERCENT, REACH_BONUS_PERCENT, KNOCKBACK_BONUS);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        double armorMultiplier = 1.0;
        for (ProtocolEffectEntry entry : entries) {
            armorMultiplier *= 1.0 + entry.number(ARMOR_BONUS_PERCENT) / 100.0;
        }
        double reach = percentSum(entries, REACH_BONUS_PERCENT);
        return List.of(
                SCALE.with(sum(entries, HEIGHT_BONUS) / PLAYER_HEIGHT),
                ARMOR.with(armorMultiplier - 1.0),
                ENTITY_RANGE.with(reach),
                BLOCK_RANGE.with(reach),
                KNOCKBACK.with(sum(entries, KNOCKBACK_BONUS)));
    }

}
