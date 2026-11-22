package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import zver.nohonor.damage_type.ModDamageTypes;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Pure Damage Bonus: Чистый урон (nohonor:pure), который наносит владелец, растёт x2.
//Решение Max: считается именно НАНОСИМЫЙ владельцем чистый урон, и именно удар с типом урона pure: если часть урона
//превращается в чистый (протокол №89 и т.п.), удваивается только эта чистая часть, а не весь урон. Чужой чистый урон
//по владельцу не меняется.
//Параметры:
//  pure_damage_multiplier - во сколько раз больше чистый урон. По умолчанию 2
//Несколько флагов ПЕРЕМНОЖАЮТСЯ (x2 и x2 = x4).
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"pure_damage_bonus",params:{pure_damage_multiplier:3f}}]}]
public class PureDamageBonusProtocolEffect implements ProtocolEffect {

    public static final ParamSpec PURE_DAMAGE_MULTIPLIER = ParamSpec.number("pure_damage_multiplier", 2.0f, 0.0f, 1000.0f);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.pure_damage_bonus.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(PURE_DAMAGE_MULTIPLIER);
    }

    @Override
    public float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                   float damage, List<ProtocolEffectEntry> entries) {
        if (!source.is(ModDamageTypes.PURE)) {
            return damage;
        }
        for (ProtocolEffectEntry entry : entries) {
            damage *= entry.number(PURE_DAMAGE_MULTIPLIER);
        }
        return damage;
    }

}
