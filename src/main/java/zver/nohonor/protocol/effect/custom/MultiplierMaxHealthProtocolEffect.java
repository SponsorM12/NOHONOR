package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Multiplier Max Health: максимальное здоровье умножается. MAX_HEALTH, ADD_MULTIPLIED_TOTAL (множитель k даёт amount = k - 1).
//Параметры:
//  health_multiplier - во сколько раз больше здоровья. По умолчанию 2.5 (20 -> 50, то есть 25 сердец)
//Несколько протоколов ПЕРЕМНОЖАЮТСЯ (x2.5 и x2 = x5). Множитель действует на весь итог, в том числе на +здоровье от других протоколов.
//Игрок, который был при полном здоровье, остаётся при полном (это делает ProtocolManager при смене максимума).
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"multiplier_max_health",params:{health_multiplier:1.5f}}]}]
public class MultiplierMaxHealthProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec HEALTH_MULTIPLIER = ParamSpec.number("health_multiplier", 2.5f, 0.01f, 100.0f);

    private static final Slot HEALTH = slot(Attributes.MAX_HEALTH, "protocol_multiplier_max_health",
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    private static final List<Slot> SLOTS = List.of(HEALTH);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.multiplier_max_health.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(HEALTH_MULTIPLIER);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of(HEALTH.with(product(entries, HEALTH_MULTIPLIER) - 1.0));
    }

}
