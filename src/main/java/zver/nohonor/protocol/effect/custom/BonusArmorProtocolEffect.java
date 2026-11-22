package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Bonus Armor: +N к броне. ARMOR, ADD_VALUE.
//Параметры:
//  armor_bonus - сколько брони добавить (один "значок" брони = 1). По умолчанию 2
//Несколько протоколов складываются. Потолок брони в ванили - 30 (атрибут ARMOR), выше не поднимется.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"bonus_armor",params:{armor_bonus:5f}}]}]
public class BonusArmorProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec ARMOR_BONUS = ParamSpec.number("armor_bonus", 2.0f, -1000.0f, 1000.0f);

    private static final Slot ARMOR = slot(Attributes.ARMOR, "protocol_bonus_armor",
            AttributeModifier.Operation.ADD_VALUE);
    private static final List<Slot> SLOTS = List.of(ARMOR);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.bonus_armor.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(ARMOR_BONUS);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of(ARMOR.with(sum(entries, ARMOR_BONUS)));
    }

}
