package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Bonus Max Health: +N к максимальному здоровью. MAX_HEALTH, ADD_VALUE.
//Параметры:
//  health_bonus - сколько здоровья добавить (2 = одно сердце). По умолчанию 4 (два сердца)
//Несколько протоколов складываются. Игрок, который был при полном здоровье, остаётся при полном
//(это делает ProtocolManager при смене максимума).
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"bonus_max_health",params:{health_bonus:10f}}]}]
public class BonusMaxHealthProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec HEALTH_BONUS = ParamSpec.number("health_bonus", 4.0f, -1000.0f, 1000.0f);

    private static final Slot HEALTH = slot(Attributes.MAX_HEALTH, "protocol_bonus_max_health",
            AttributeModifier.Operation.ADD_VALUE);
    private static final List<Slot> SLOTS = List.of(HEALTH);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.bonus_max_health.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(HEALTH_BONUS);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of(HEALTH.with(sum(entries, HEALTH_BONUS)));
    }

}
