package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.JumpMath;

import java.util.List;

//Jump Height Bonus: прыжок выше на N БЛОКОВ. JUMP_STRENGTH, ADD_VALUE.
//Сила прыжка и высота связаны нелинейно, поэтому "+1 блок" переводится в добавку к силе численно (JumpMath):
//ванильный прыжок = 1.2522 блока, с параметром по умолчанию станет ровно 2.2522.
//Несколько протоколов складывают ВЫСОТУ (не силу): +1 и +1 блок = +2 блока.
//Прыжок в длину (Forward Sprint Jump Bonus) высоту не трогает - он только толкает вперёд, так что вместе они дают прыжок выше И дальше.
//Эффект Прыгучести добавляется сверху, как в ванили. Падать с такой высоты больнее - обычное правило падения.
//Параметры:
//  jump_height_bonus - на сколько блоков выше. По умолчанию 1
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"jump_height_bonus",params:{jump_height_bonus:3f}}]}]
public class JumpHeightBonusProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec JUMP_HEIGHT_BONUS = ParamSpec.number("jump_height_bonus", 1.0f, 0.0f, 100.0f);

    private static final Slot JUMP = slot(Attributes.JUMP_STRENGTH, "protocol_jump_height_bonus",
            AttributeModifier.Operation.ADD_VALUE);
    private static final List<Slot> SLOTS = List.of(JUMP);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.jump_height_bonus.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(JUMP_HEIGHT_BONUS);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of(JUMP.with(JumpMath.strengthBonus(sum(entries, JUMP_HEIGHT_BONUS))));
    }

}
