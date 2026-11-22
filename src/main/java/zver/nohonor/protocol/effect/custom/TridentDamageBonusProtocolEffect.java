package zver.nohonor.protocol.effect.custom;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.AttackCharge;
import zver.nohonor.protocol.effect.util.CombatUtil;
import zver.nohonor.protocol.effect.util.ItemMatcher;

import java.util.List;

//Trident Damage Bonus: +N урона трезубцем - и в ближнем бою, и при попадании брошенным трезубцем.
//Что считается трезубцем: предмет, которым нанесён удар (в руке при ударе / из которого брошен снаряд), из списка weapons.
//Брошенный трезубец без записи об оружии всё равно считается трезубцем (определяется по типу сущности minecraft:trident).
//Параметры:
//  weapons           - подходящие предметы (строка: ID и #теги через запятую). По умолчанию "minecraft:trident"
//  damage_bonus      - прибавка к урону. По умолчанию 4
//  scale_with_charge - 1 (по умолчанию): в БЛИЖНЕМ бою прибавка масштабируется зарядом атаки, как у зелья Силы
//                      (без заряда - 20% прибавки, полный заряд - вся); 0: всегда вся. Бросок не масштабируется (заряда у него нет)
//Только атаки игрока (ближний удар или снаряд): шипы, взрывы и прочий урон от игрока не считаются.
//Прибавка идёт до брони и чар, как остальной урон. Несколько флагов складываются.
//Порядок: плоская прибавка считается ПЕРЕД процентными бонусами других протоколов (Glass Cannon, First Strike и т.д.) - результат не зависит от слотов.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"trident_damage_bonus",params:{damage_bonus:6f}}]}]
public class TridentDamageBonusProtocolEffect implements ProtocolEffect {

    //Тип сущности "брошенный трезубец" (minecraft:trident). Сравниваем по id из реестра, а не по константе EntityType.TRIDENT
    private static final Identifier THROWN_TRIDENT = Identifier.withDefaultNamespace("trident");

    public static final ParamSpec WEAPONS = ParamSpec.text("weapons", "minecraft:trident");
    public static final ParamSpec DAMAGE_BONUS = ParamSpec.number("damage_bonus", 4.0f, -1000.0f, 1000.0f);
    public static final ParamSpec SCALE_WITH_CHARGE = ParamSpec.toggle("scale_with_charge", true);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.trident_damage_bonus.desc";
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
        if (!CombatUtil.isAttack(attacker, source)) {
            return damage;
        }
        ItemStack weapon = CombatUtil.weaponOf(source);
        Entity direct = source.getDirectEntity();
        if (weapon.isEmpty() && direct != null && isThrownTrident(direct)) {
            weapon = new ItemStack(Items.TRIDENT);
        }
        if (weapon.isEmpty()) {
            return damage;
        }
        boolean melee = CombatUtil.isMelee(attacker, source);
        for (ProtocolEffectEntry entry : entries) {
            if (ItemMatcher.parse(entry.text(WEAPONS)).matches(weapon)) {
                float factor = melee && entry.toggle(SCALE_WITH_CHARGE) ? AttackCharge.flatFactor(attacker) : 1.0f;
                damage += entry.number(DAMAGE_BONUS) * factor;
            }
        }
        return damage;
    }

    //Брошенный трезубец: id типа сущности из реестра
    private static boolean isThrownTrident(Entity entity) {
        return THROWN_TRIDENT.equals(BuiltInRegistries.ENTITY_TYPE.getKey(entity.typeHolder().value()));
    }

}
