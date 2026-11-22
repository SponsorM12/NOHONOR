package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Step Height Bonus: игрок поднимается на высоту до блока без прыжка. STEP_HEIGHT, ADD_VALUE.
//Ваниль: 0.6 (ступеньки и плиты). +0.4 даёт ровно 1.0 - целый блок, но заборы и стены (1.5) по-прежнему не берутся.
//Атрибут синхронизируется клиенту штатно (движение считает клиент). Это тот же приём, что у Botania (пояс Sojourner's Sash:
//прибавка к STEP_HEIGHT на сервере) - старое поле stepHeight, как в Thaumcraft, в 26.2 не нужно.
//Ровно 1.0 хватает: ванильная проверка (Entity.collide) отбрасывает ступеньки только строго выше порога (> maxUpStep).
//Параметры:
//  step_height_bonus    - на сколько поднять порог (в блоках). По умолчанию 0.4
//  works_while_sneaking - работает ли прибавка в приседе. По умолчанию true (как было). Ваниль в приседе не даёт сойти за край
//                         над обрывом глубже того же порога (Player.maybeBackOffFromEdge берёт maxUpStep, canFallAtLeast).
//                         С порогом 1.0 присевший игрок сходит вниз и с уступа высотой в блок (ваниль с порогом 0.6 его
//                         бы удержала). Botania и Thaumcraft в приседе прибавку снимают; false делает так же
//                         (шаг в приседе обычный и край держит как в ванили)
//Несколько протоколов складываются: два дают порог 1.4 (заборы 1.5 всё ещё не берутся), три - 1.8 (заборы и стены уже берутся).
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"step_height_bonus",params:{step_height_bonus:1f}}]}]
public class StepHeightBonusProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec STEP_HEIGHT_BONUS = ParamSpec.number("step_height_bonus", 0.4f, -10.0f, 10.0f);
    public static final ParamSpec WORKS_WHILE_SNEAKING = ParamSpec.toggle("works_while_sneaking", true);

    private static final Slot STEP_HEIGHT = slot(Attributes.STEP_HEIGHT, "protocol_step_height_bonus",
            AttributeModifier.Operation.ADD_VALUE);
    private static final List<Slot> SLOTS = List.of(STEP_HEIGHT);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.step_height_bonus.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(STEP_HEIGHT_BONUS, WORKS_WHILE_SNEAKING);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    //Присед сервер знает по пакетам ввода игрока (Entity.isShiftKeyDown); модификатор доходит до клиента вместе с обновлением атрибутов
    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        boolean sneaking = player.isShiftKeyDown();
        double total = 0.0;
        for (ProtocolEffectEntry entry : entries) {
            if (!sneaking || entry.toggle(WORKS_WHILE_SNEAKING)) {
                total += entry.number(STEP_HEIGHT_BONUS);
            }
        }
        return List.of(STEP_HEIGHT.with(total));
    }

}
