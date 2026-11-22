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

//Glass Cannon: весь исходящий урон x2, но максимальное здоровье вдвое меньше.
//  1. Урон игрока x damage_multiplier. "Весь урон" - ЛЮБОЙ урон, который игрок наносит другим (ближний, стрелы, трезубец,
//     TNT, зелья...), если игра знает, что виновник - он (у TNT от редстоуна виновника нет). Урон самому себе не удваивается;
//  2. Максимальное здоровье -health_penalty_percent% (MAX_HEALTH, ADD_MULTIPLIED_TOTAL): 20 -> 10. Множитель действует на весь итог,
//     в том числе на +здоровье от других протоколов. Игрок при полном здоровье остаётся при полном (это делает ProtocolManager).
//Параметры:
//  damage_multiplier       - во сколько раз больше урон. По умолчанию 2
//  health_penalty_percent  - на сколько процентов меньше максимум здоровья. По умолчанию 50 (максимум 99)
//Несколько флагов ПЕРЕМНОЖАЮТСЯ: урон x2 и x2 = x4, здоровье x0.5 и x0.5 = x0.25.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"glass_cannon",params:{damage_multiplier:3f,health_penalty_percent:30f}}]}]
public class GlassCannonProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec DAMAGE_MULTIPLIER = ParamSpec.number("damage_multiplier", 2.0f, 0.0f, 1000.0f);
    public static final ParamSpec HEALTH_PENALTY_PERCENT = ParamSpec.number("health_penalty_percent", 50.0f, 0.0f, 99.0f);

    private static final Slot HEALTH = slot(Attributes.MAX_HEALTH, "protocol_glass_cannon",
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    private static final List<Slot> SLOTS = List.of(HEALTH);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.glass_cannon.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(DAMAGE_MULTIPLIER, HEALTH_PENALTY_PERCENT);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        double multiplier = 1.0;
        for (ProtocolEffectEntry entry : entries) {
            multiplier *= 1.0 - entry.number(HEALTH_PENALTY_PERCENT) / 100.0;
        }
        return List.of(HEALTH.with(multiplier - 1.0));
    }

    @Override
    public float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                   float damage, List<ProtocolEffectEntry> entries) {
        for (ProtocolEffectEntry entry : entries) {
            damage *= entry.number(DAMAGE_MULTIPLIER);
        }
        return damage;
    }

}
