package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.AttackCharge;
import zver.nohonor.protocol.effect.util.CombatUtil;
import zver.nohonor.protocol.effect.util.ItemMatcher;

import java.util.List;

//Hoe Damage Bonus: +N урона ближнего удара мотыгой (предмет в руке при ударе - из списка weapons).
//Параметры:
//  weapons           - подходящие предметы (строка: ID и #теги через запятую). По умолчанию "#minecraft:hoes" (все мотыги)
//  damage_bonus      - прибавка к урону. По умолчанию 7
//  scale_with_charge - 1 (по умолчанию): прибавка масштабируется зарядом атаки, как у зелья Силы (без заряда - 20% прибавки,
//                      полный заряд - вся); 0: всегда вся
//Только ближний удар самого игрока. Прибавка идёт до брони и чар, как остальной урон. Несколько флагов складываются.
//Порядок: плоская прибавка считается ПЕРЕД процентными бонусами других протоколов (Glass Cannon, First Strike и т.д.) - результат не зависит от слотов.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"hoe_damage_bonus",params:{damage_bonus:3f}}]}]
public class HoeDamageBonusProtocolEffect implements ProtocolEffect {

    public static final ParamSpec WEAPONS = ParamSpec.text("weapons", "#minecraft:hoes");
    public static final ParamSpec DAMAGE_BONUS = ParamSpec.number("damage_bonus", 7.0f, -1000.0f, 1000.0f);
    public static final ParamSpec SCALE_WITH_CHARGE = ParamSpec.toggle("scale_with_charge", true);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.hoe_damage_bonus.desc";
    }

    //Плоская прибавка: применяется ПЕРЕД процентными бонусами и множителями (ProtocolEffect.flatDamage)
    @Override
    public boolean flatDamage() {
        return true;
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(WEAPONS, DAMAGE_BONUS, SCALE_WITH_CHARGE);
    }

    @Override
    public float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                   float damage, List<ProtocolEffectEntry> entries) {
        if (!CombatUtil.isMelee(attacker, source)) {
            return damage;
        }
        for (ProtocolEffectEntry entry : entries) {
            if (ItemMatcher.parse(entry.text(WEAPONS)).matches(CombatUtil.weaponOf(source))) {
                float factor = entry.toggle(SCALE_WITH_CHARGE) ? AttackCharge.flatFactor(attacker) : 1.0f;
                damage += entry.number(DAMAGE_BONUS) * factor;
            }
        }
        return damage;
    }

}
