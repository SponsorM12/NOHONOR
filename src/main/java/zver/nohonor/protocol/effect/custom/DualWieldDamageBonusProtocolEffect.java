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

//Dual Wield Damage Bonus: +N урона ближнего удара, если в ОБЕИХ руках предметы из списка weapon_tag.
//Как решил Max: по умолчанию только мечи (#minecraft:swords); список задаётся параметром, чтобы добавить нужное вручную.
//Параметры:
//  weapon_tag        - что считается подходящим предметом (строка: ID и #теги через запятую). По умолчанию "#minecraft:swords"
//  damage_bonus      - прибавка к урону. По умолчанию 4
//  scale_with_charge - 1 (по умолчанию): прибавка масштабируется зарядом атаки, как у зелья Силы (удар "с руки" без заряда
//                      даёт только 20% прибавки, полный заряд - всю); 0: полная прибавка при любом ударе
//Только ближний удар самого игрока (стрелы, взрывы и т.п. не считаются). Прибавка идёт до брони и чар, как остальной урон.
//Несколько флагов складываются, каждый смотрит на свой список.
//Порядок: плоская прибавка считается ПЕРЕД процентными бонусами других протоколов (Glass Cannon, First Strike и т.д.) - результат не зависит от слотов.
//Пример (мечи и топоры): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"dual_wield_damage_bonus",params:{weapon_tag:"#minecraft:swords,#minecraft:axes"}}]}]
public class DualWieldDamageBonusProtocolEffect implements ProtocolEffect {

    public static final ParamSpec WEAPON_TAG = ParamSpec.text("weapon_tag", "#minecraft:swords");
    public static final ParamSpec DAMAGE_BONUS = ParamSpec.number("damage_bonus", 4.0f, -1000.0f, 1000.0f);
    public static final ParamSpec SCALE_WITH_CHARGE = ParamSpec.toggle("scale_with_charge", true);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.dual_wield_damage_bonus.desc";
    }

    //Плоская прибавка: применяется ПЕРЕД процентными бонусами и множителями (ProtocolEffect.flatDamage)
    @Override
    public boolean flatDamage() {
        return true;
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(WEAPON_TAG, DAMAGE_BONUS, SCALE_WITH_CHARGE);
    }

    @Override
    public float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                   float damage, List<ProtocolEffectEntry> entries) {
        if (!CombatUtil.isMelee(attacker, source)) {
            return damage;
        }
        for (ProtocolEffectEntry entry : entries) {
            ItemMatcher weapons = ItemMatcher.parse(entry.text(WEAPON_TAG));
            if (weapons.matches(attacker.getMainHandItem()) && weapons.matches(attacker.getOffhandItem())) {
                float factor = entry.toggle(SCALE_WITH_CHARGE) ? AttackCharge.flatFactor(attacker) : 1.0f;
                damage += entry.number(DAMAGE_BONUS) * factor;
            }
        }
        return damage;
    }

}
