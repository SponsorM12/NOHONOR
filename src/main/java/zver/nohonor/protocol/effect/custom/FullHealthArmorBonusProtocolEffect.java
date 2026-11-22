package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Full Health Armor Bonus: пока здоровье полное, броня +N. ARMOR, ADD_VALUE; стоит на 1 HP меньше максимума - бонус пропадает.
//Параметры:
//  armor_bonus - сколько брони добавить при полном здоровье. По умолчанию 10
//Несколько протоколов складываются. Потолок брони в ванили - 30 (атрибут ARMOR).
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"full_health_armor_bonus",params:{armor_bonus:20f}}]}]
public class FullHealthArmorBonusProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec ARMOR_BONUS = ParamSpec.number("armor_bonus", 10.0f, -1000.0f, 1000.0f);

    private static final Slot ARMOR = slot(Attributes.ARMOR, "protocol_full_health_armor_bonus",
            AttributeModifier.Operation.ADD_VALUE);
    private static final List<Slot> SLOTS = List.of(ARMOR);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.full_health_armor_bonus.desc";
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
        boolean fullHealth = player.getHealth() >= player.getMaxHealth();
        return List.of(ARMOR.with(fullHealth ? sum(entries, ARMOR_BONUS) : 0.0));
    }

}
