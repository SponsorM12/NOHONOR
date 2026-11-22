package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Movement Speed Bonus: +N% к скорости передвижения. MOVEMENT_SPEED, ADD_MULTIPLIED_BASE (проценты от базовой скорости,
//как у зелья Скорости; бонус спринта +30% идёт отдельно, поверх).
//Параметры:
//  speed_bonus_percent - бонус, %. По умолчанию 12.5
//Несколько протоколов складываются (12.5% + 12.5% = +25% базы).
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"movement_speed_bonus",params:{speed_bonus_percent:50f}}]}]
public class MovementSpeedBonusProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec SPEED_BONUS_PERCENT = ParamSpec.number("speed_bonus_percent", 12.5f, -100.0f, 1000.0f);

    private static final Slot SPEED = slot(Attributes.MOVEMENT_SPEED, "protocol_movement_speed_bonus",
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    private static final List<Slot> SLOTS = List.of(SPEED);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.movement_speed_bonus.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(SPEED_BONUS_PERCENT);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of(SPEED.with(percentSum(entries, SPEED_BONUS_PERCENT)));
    }

}
