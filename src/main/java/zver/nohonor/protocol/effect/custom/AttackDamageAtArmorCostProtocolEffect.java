package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Attack Damage At Armor Cost: исходящий урон больше, но броня меньше.
//  1. Урон игрока x(1 + damage_bonus_percent / 100) - любой урон, который он наносит (ближний, стрелы и т.д.), кроме урона самому себе;
//  2. Броня -armor_penalty (ARMOR, ADD_VALUE). Атрибут брони не бывает меньше 0: лишний штраф просто пропадает.
//Параметры:
//  damage_bonus_percent - прибавка к урону, %. По умолчанию 20
//  armor_penalty        - сколько брони отнять. По умолчанию 8
//Несколько флагов: прибавки урона ПЕРЕМНОЖАЮТСЯ (x1.2 и x1.2 = x1.44), штрафы брони складываются.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"attack_damage_at_armor_cost",params:{damage_bonus_percent:50f,armor_penalty:4f}}]}]
public class AttackDamageAtArmorCostProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec DAMAGE_BONUS_PERCENT =
            ParamSpec.number("damage_bonus_percent", 20.0f, -100.0f, 10000.0f);
    public static final ParamSpec ARMOR_PENALTY = ParamSpec.number("armor_penalty", 8.0f, -1000.0f, 1000.0f);

    private static final Slot ARMOR = slot(Attributes.ARMOR, "protocol_attack_damage_at_armor_cost",
            AttributeModifier.Operation.ADD_VALUE);
    private static final List<Slot> SLOTS = List.of(ARMOR);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.attack_damage_at_armor_cost.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(DAMAGE_BONUS_PERCENT, ARMOR_PENALTY);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of(ARMOR.with(-sum(entries, ARMOR_PENALTY)));
    }

    @Override
    public float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                   float damage, List<ProtocolEffectEntry> entries) {
        for (ProtocolEffectEntry entry : entries) {
            damage *= 1.0f + entry.number(DAMAGE_BONUS_PERCENT) / 100.0f;
        }
        return damage;
    }

}
