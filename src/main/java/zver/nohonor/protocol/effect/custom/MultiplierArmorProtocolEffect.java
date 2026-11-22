package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Multiplier Armor: броня умножается. ARMOR, ADD_MULTIPLIED_TOTAL.
//По каталогу итоговый множитель = k x 4, при k = 2 это x8.
//Параметры:
//  armor_multiplier - k. По умолчанию 2 (итог x8). Константа 4 зашита в коде (ARMOR_FACTOR)
//Множитель действует на всю броню игрока, включая бонусы от других протоколов.
//Несколько протоколов ПЕРЕМНОЖАЮТСЯ (x8 и x8 = x64), но выше потолка брони 30 всё равно не поднимется -
//на хорошей броне эффект почти не виден (это решено: потолок остаётся ванильным).
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"multiplier_armor",params:{armor_multiplier:1f}}]}]
public class MultiplierArmorProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec ARMOR_MULTIPLIER = ParamSpec.number("armor_multiplier", 2.0f, 0.0f, 100.0f);

    //Постоянная часть множителя: итог = armor_multiplier x ARMOR_FACTOR
    private static final double ARMOR_FACTOR = 4.0;

    private static final Slot ARMOR = slot(Attributes.ARMOR, "protocol_multiplier_armor",
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    private static final List<Slot> SLOTS = List.of(ARMOR);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.multiplier_armor.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(ARMOR_MULTIPLIER);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        double total = 1.0;
        for (ProtocolEffectEntry entry : entries) {
            total *= entry.number(ARMOR_MULTIPLIER) * ARMOR_FACTOR;
        }
        return List.of(ARMOR.with(total - 1.0));
    }

}
