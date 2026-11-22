package zver.nohonor.protocol.effect.custom;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import zver.nohonor.custom_mechanics.protocol.ProtocolManager;
import zver.nohonor.protocol.ModProtocols;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.AttackCharge;
import zver.nohonor.protocol.effect.util.CombatUtil;

import java.util.List;

//Universal Smite: чар "Небесная кара" (Smite) бьёт по ВСЕМ целям, а не только по нежити.
//Ваниль даёт Каре бонус только по существам из тега #minecraft:sensitive_to_smite (нежить). Этот протокол добавляет такой же бонус
//по остальным: damage_per_level x уровень Кары на оружии. По нежити (и по игроку с протоколом Undead - его игра тоже считает нежитью)
//ничего не добавляется: там Кару уже посчитала сама ваниль, дважды она не считается.
//Параметры:
//  damage_per_level  - бонус за уровень Кары. По умолчанию 2.5 (значение ванильной Кары)
//  scale_with_charge - 1 (по умолчанию): в БЛИЖНЕМ бою бонус умножается на заряд атаки, как у ванильных чар (удар "с руки" без заряда -
//                      без бонуса, полный заряд - весь); 0: всегда весь бонус
//Оружие - то, которым нанесён удар (в руке при ударе / из которого выпущен снаряд). Только атаки игрока (ближний удар или снаряд):
//шипы, взрывы и прочий урон от игрока не считаются. Бонус идёт до брони, как остальной урон.
//Несколько флагов складываются.
//Порядок: плоская прибавка считается ПЕРЕД процентными бонусами других протоколов (Glass Cannon, First Strike и т.д.) - результат не зависит от слотов.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"universal_smite",params:{damage_per_level:4f}}]}]
public class UniversalSmiteProtocolEffect implements ProtocolEffect {

    public static final ParamSpec DAMAGE_PER_LEVEL = ParamSpec.number("damage_per_level", 2.5f, 0.0f, 1000.0f);
    public static final ParamSpec SCALE_WITH_CHARGE = ParamSpec.toggle("scale_with_charge", true);

    //Тег ваниль-нежити для Кары. Собираем по id, а не берём константу EntityTypeTags: так не зависим от её названия в этой версии
    private static final TagKey<EntityType<?>> SENSITIVE_TO_SMITE =
            TagKey.create(Registries.ENTITY_TYPE, Identifier.withDefaultNamespace("sensitive_to_smite"));

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.universal_smite.desc";
    }

    //Плоская прибавка: применяется ПЕРЕД процентными бонусами и множителями (ProtocolEffect.flatDamage)
    @Override
    public boolean flatDamage() {
        return true;
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(DAMAGE_PER_LEVEL, SCALE_WITH_CHARGE);
    }

    //Уже ли ваниль считает эту цель нежитью для Кары
    private static boolean alreadySmitten(LivingEntity victim) {
        if (victim.typeHolder().is(SENSITIVE_TO_SMITE)) {
            return true;
        }
        //Игрок с протоколом Undead или Undead Lich Transformation: Кару на нём считает EntityTypePredicateMixin (см. treatedAsTags)
        if (victim instanceof ServerPlayer player) {
            return ProtocolManager.isTreatedAsTag(player, EntityTypeTags.UNDEAD);
        }
        return false;
    }

    private static int smiteLevel(ServerPlayer attacker, ItemStack weapon) {
        Holder<Enchantment> smite = attacker.level().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SMITE);
        return EnchantmentHelper.getItemEnchantmentLevel(smite, weapon);
    }

    @Override
    public float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                   float damage, List<ProtocolEffectEntry> entries) {
        if (!CombatUtil.isAttack(attacker, source)) {
            return damage;
        }
        ItemStack weapon = CombatUtil.weaponOf(source);
        if (weapon.isEmpty() || alreadySmitten(victim)) {
            return damage;
        }
        int level = smiteLevel(attacker, weapon);
        if (level <= 0) {
            return damage;
        }
        boolean melee = CombatUtil.isMelee(attacker, source);
        for (ProtocolEffectEntry entry : entries) {
            float charge = melee && entry.toggle(SCALE_WITH_CHARGE) ? AttackCharge.of(attacker) : 1.0f;
            damage += entry.number(DAMAGE_PER_LEVEL) * level * charge;
        }
        return damage;
    }

}
