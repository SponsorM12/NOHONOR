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

//Pickaxe Damage And Armor Penetration: удар киркой (предмет в руке при ударе - из списка weapons) бьёт сильнее
//и частично игнорирует броню цели.
//  1) +N урона ближнего удара (плоская прибавка, как у Hoe Damage Bonus: идёт до брони и чар, ПЕРЕД процентными бонусами);
//  2) игнор процента брони цели (см. ProtocolEffect.armorPenetration: часть снижения урона бронёй не действует, как у зачарования Пролом).
//Оба бонуса - только при ближнем ударе самого игрока киркой.
//Параметры:
//  weapons                   - подходящие предметы (строка: ID и #теги через запятую). По умолчанию "#minecraft:pickaxes" (все кирки)
//  damage_bonus              - прибавка к урону. По умолчанию 10
//  armor_penetration_percent - сколько процентов действия брони цели игнорируется. По умолчанию 25
//  scale_with_charge         - да (по умолчанию): прибавка к урону масштабируется зарядом атаки, как у зелья Силы; нет: всегда вся.
//                              На игнор брони заряд не влияет
//Несколько флагов: прибавки складываются, игноры брони перемножаются по остаткам (25% и 25% дают 43.75%).
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"pickaxe_damage_and_armor_penetration",params:{damage_bonus:6f}}]}]
public class PickaxeDamageAndArmorPenetrationProtocolEffect implements ProtocolEffect {

    public static final ParamSpec WEAPONS = ParamSpec.text("weapons", "#minecraft:pickaxes");
    public static final ParamSpec DAMAGE_BONUS = ParamSpec.number("damage_bonus", 10.0f, -1000.0f, 1000.0f);
    public static final ParamSpec ARMOR_PENETRATION_PERCENT = ParamSpec.number("armor_penetration_percent", 25.0f, 0.0f, 100.0f);
    public static final ParamSpec SCALE_WITH_CHARGE = ParamSpec.toggle("scale_with_charge", true);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.pickaxe_damage_and_armor_penetration.desc";
    }

    //Плоская прибавка: применяется ПЕРЕД процентными бонусами и множителями (ProtocolEffect.flatDamage)
    @Override
    public boolean flatDamage() {
        return true;
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(WEAPONS, DAMAGE_BONUS, ARMOR_PENETRATION_PERCENT, SCALE_WITH_CHARGE);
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

    @Override
    public float armorPenetration(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                  List<ProtocolEffectEntry> entries) {
        if (!CombatUtil.isMelee(attacker, source)) {
            return 0.0f;
        }
        float kept = 1.0f;
        for (ProtocolEffectEntry entry : entries) {
            if (ItemMatcher.parse(entry.text(WEAPONS)).matches(CombatUtil.weaponOf(source))) {
                kept *= 1.0f - entry.number(ARMOR_PENETRATION_PERCENT) / 100.0f;
            }
        }
        return 1.0f - kept;
    }

}
