package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Knockback Resistance Bonus: сопротивление отбрасыванию. KNOCKBACK_RESISTANCE, ADD_VALUE.
//0.1 - столько же, сколько даёт одна деталь незеритовой брони. 1.0 = полный иммунитет к отбрасыванию (выше атрибут не растёт).
//Параметры:
//  knockback_resistance_bonus - сколько добавить (0..1). По умолчанию 0.1
//Несколько протоколов складываются.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"knockback_resistance_bonus",params:{knockback_resistance_bonus:1f}}]}]
public class KnockbackResistanceBonusProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec KNOCKBACK_RESISTANCE_BONUS =
            ParamSpec.number("knockback_resistance_bonus", 1.0f, -3.0f, 3.0f);

    private static final Slot RESISTANCE = slot(Attributes.KNOCKBACK_RESISTANCE, "protocol_knockback_resistance_bonus",
            AttributeModifier.Operation.ADD_VALUE);
    private static final List<Slot> SLOTS = List.of(RESISTANCE);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.knockback_resistance_bonus.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(KNOCKBACK_RESISTANCE_BONUS);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of(RESISTANCE.with(sum(entries, KNOCKBACK_RESISTANCE_BONUS)));
    }

}
