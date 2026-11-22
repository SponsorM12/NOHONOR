package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Mining Speed Bonus: +N% к скорости добычи блоков. BLOCK_BREAK_SPEED (по умолчанию 1.0), ADD_MULTIPLIED_BASE:
//скорость разрушения блока умножается на значение атрибута, поэтому +12.5% = x1.125.
//Атрибут синхронизируется клиенту штатно - прогноз ломания на клиенте совпадает с сервером.
//Параметры:
//  mining_speed_bonus_percent - бонус, %. По умолчанию 12.5
//Несколько протоколов складываются.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"mining_speed_bonus",params:{mining_speed_bonus_percent:100f}}]}]
public class MiningSpeedBonusProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec MINING_SPEED_BONUS_PERCENT =
            ParamSpec.number("mining_speed_bonus_percent", 12.5f, -100.0f, 1000.0f);

    private static final Slot MINING = slot(Attributes.BLOCK_BREAK_SPEED, "protocol_mining_speed_bonus",
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    private static final List<Slot> SLOTS = List.of(MINING);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.mining_speed_bonus.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(MINING_SPEED_BONUS_PERCENT);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of(MINING.with(percentSum(entries, MINING_SPEED_BONUS_PERCENT)));
    }

}
