package zver.nohonor.protocol;

import zver.nohonor.NOHONOR;
import zver.nohonor.item.ModItems;
import zver.nohonor.protocol.effect.custom.*;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ModProtocols {

    private static final Map<String, ProtocolRegistration> REGISTRY = new LinkedHashMap<>();

//===========================================НЕЙТРАЛЬНЫЙ=============================================
    public static final ProtocolRegistration ARMOR_MATERIAL_UPGRADE = register(new ProtocolRegistration(
            "armor_material_upgrade", 1, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.armor_material_upgrade.name", ArmorMaterialUpgradeProtocolEffect::new
    ));

    public static final ProtocolRegistration HOE_DAMAGE_BONUS = register(new ProtocolRegistration(
            "hoe_damage_bonus", 1, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.hoe_damage_bonus.name", HoeDamageBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration MINING_SPEED_BONUS = register(new ProtocolRegistration(
            "mining_speed_bonus", 1, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.mining_speed_bonus.name", MiningSpeedBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration PERMANENT_REGENERATION = register(new ProtocolRegistration(
            "permanent_regeneration", 1, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.permanent_regeneration.name", PermanentRegenerationProtocolEffect::new
    ));

    public static final ProtocolRegistration ATTACK_SPEED_BONUS_WITHOUT_CRITICAL_HITS = register(new ProtocolRegistration(
            "attack_speed_bonus_without_critical_hits", 2, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.attack_speed_bonus_without_critical_hits.name", AttackSpeedBonusWithoutCriticalHitsProtocolEffect::new
    ));

    public static final ProtocolRegistration SINGLE_HIT_DAMAGE_CAP = register(new ProtocolRegistration(
            "single_hit_damage_cap", 2, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.single_hit_damage_cap.name", SingleHitDamageCapProtocolEffect::new
    ));

//==============================================НЕИСТОВСТВО=====================================================
    public static final ProtocolRegistration AIRBORNE_TARGET_DAMAGE_BONUS = register(new ProtocolRegistration(
            "airborne_target_damage_bonus", 1, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.airborne_target_damage_bonus.name", AirborneTargetDamageBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration CRITICAL_DAMAGE_BONUS = register(new ProtocolRegistration(
            "critical_damage_bonus", 1, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.critical_damage_bonus.name", CriticalDamageBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration CRITICAL_HIT_CHANCE_BONUS = register(new ProtocolRegistration(
            "critical_hit_chance_bonus", 1, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.critical_hit_chance_bonus.name", CriticalHitChanceBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration DAMAGE_BOOST = register(new ProtocolRegistration(
            "damage_boost", 1, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.damage_boost.name", DamageBoostProtocolEffect::new
    ));

    public static final ProtocolRegistration DAMAGE_PER_TARGET_DEBUFF = register(new ProtocolRegistration(
            "damage_per_target_debuff", 1, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.damage_per_target_debuff.name", DamagePerTargetDebuffProtocolEffect::new
    ));

    public static final ProtocolRegistration DUAL_WIELD_DAMAGE_BONUS = register(new ProtocolRegistration(
            "dual_wield_damage_bonus", 1, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.dual_wield_damage_bonus.name", DualWieldDamageBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration FIRST_STRIKE_DAMAGE_BONUS = register(new ProtocolRegistration(
            "first_strike_damage_bonus", 1, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.first_strike_damage_bonus.name", FirstStrikeDamageBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration FRAGILITY_ON_CRITICAL_HIT = register(new ProtocolRegistration(
            "fragility_on_critical_hit", 1, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.fragility_on_critical_hit.name", FragilityOnCriticalHitProtocolEffect::new
    ));

    public static final ProtocolRegistration SIZR_AND_REACH_INCREASE = register(new ProtocolRegistration(
            "size_and_reach_increase", 1, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.size_and_reach_increase.name", SizeAndReachIncreaseProtocolEffect::new
    ));

    public static final ProtocolRegistration PERMANENT_STRENGTH = register(new ProtocolRegistration(
            "permanent_strength", 1, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.permanent_strength.name", PermanentStrengthProtocolEffect::new
    ));

    public static final ProtocolRegistration SCORCH_IMMUNITY = register(new ProtocolRegistration(
            "scorch_immunity", 1, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.scorch_immunity.name", ScorchImmunityProtocolEffect::new
    ));

    public static final ProtocolRegistration ATTACK_DAMAGE_AT_ARMOR_COST = register(new ProtocolRegistration(
            "attack_damage_at_armor_cost", 2, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.attack_damage_at_armor_cost.name", AttackDamageAtArmorCostProtocolEffect::new
    ));

    public static final ProtocolRegistration AXE_CRITICAL_DAMAGE_BONUS = register(new ProtocolRegistration(
            "axe_critical_damage_bonus", 2, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.axe_critical_damage_bonus.name", AxeCriticalDamageBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration DEATH_EXPLOSION = register(new ProtocolRegistration(
            "death_explosion", 2, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.death_explosion.name", DeathExplosionProtocolEffect::new
    ));

    public static final ProtocolRegistration MACE_FALL_DISTANCE_BONUS = register(new ProtocolRegistration(
            "mace_fall_distance_bonus", 2, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.mace_fall_distance_bonus.name", MaceFallDistanceBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration PICKAXE_DAMAGE_AND_ARMOR_PENETRATION = register(new ProtocolRegistration(
            "pickaxe_damage_and_armor_penetration", 2, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.pickaxe_damage_and_armor_penetration.name", PickaxeDamageAndArmorPenetrationProtocolEffect::new
    ));

    public static final ProtocolRegistration SHATTER_ON_HEAVY_HIT = register(new ProtocolRegistration(
            "shatter_on_heavy_hit", 2, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.shatter_on_heavy_hit.name", ShatterOnHeavyHitProtocolEffect::new
    ));

    public static final ProtocolRegistration GLASS_CANNON = register(new ProtocolRegistration(
            "glass_cannon", 3, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.glass_cannon.name", GlassCannonProtocolEffect::new
    ));

//============================================СПОКОЙСТВИЕ===================================================
    public static final ProtocolRegistration AQUATIC_TRANSFORMATION = register(new ProtocolRegistration(
            "aquatic_transformation", 1, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.aquatic_transformation.name", AquaticTransformationProtocolEffect::new
    ));

    public static final ProtocolRegistration BONUS_ARMOR = register(new ProtocolRegistration(
            "bonus_armor", 1, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.bonus_armor.name", BonusArmorProtocolEffect::new
    ));

    public static final ProtocolRegistration BONUS_MAX_HEALTH = register(new ProtocolRegistration(
            "bonus_max_health", 1, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.bonus_max_health.name", BonusMaxHealthProtocolEffect::new
    ));

    public static final ProtocolRegistration BULLETPROOF = register(new ProtocolRegistration(
            "bulletproof", 1, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.bulletproof.name", BulletproofProtocolEffect::new
    ));

    public static final ProtocolRegistration FULL_HEALTH_ARMOR_BONUS = register(new ProtocolRegistration(
            "full_health_armor_bonus", 1, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.full_health_armor_bonus.name", FullHealthArmorBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration INVENTORY_PRESERVATION = register(new ProtocolRegistration(
            "inventory_preservation", 1, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.inventory_preservation.name", InventoryPreservationProtocolEffect::new
    ));

    public static final ProtocolRegistration KNOCKBACK_RESISTANCE_BONUS = register(new ProtocolRegistration(
            "knockback_resistance_bonus", 1, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.knockback_resistance_bonus.name", KnockbackResistanceBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration POISON_IMMUNITY = register(new ProtocolRegistration(
            "poison_immunity", 1, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.poison_immunity.name", PoisonImmunityProtocolEffect::new
    ));

    public static final ProtocolRegistration SHATTER_IMMUNITY = register(new ProtocolRegistration(
            "shatter_immunity", 1, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.shatter_immunity.name", ShatterImmunityProtocolEffect::new
    ));

    public static final ProtocolRegistration STATIONARY_HEALING = register(new ProtocolRegistration(
            "stationary_healing", 1, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.stationary_healing.name", StationaryHealingProtocolEffect::new
    ));

    public static final ProtocolRegistration THORNS_DAMAGE_IMMUNITY = register(new ProtocolRegistration(
            "thorns_damage_immunity", 1, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.thorns_damage_immunity.name", ThornsDamageImmunityProtocolEffect::new
    ));

    public static final ProtocolRegistration TRIDENT_DAMAGE_BONUS = register(new ProtocolRegistration(
            "trident_damage_bonus", 1, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.trident_damage_bonus.name", TridentDamageBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration ARMOR_FROM_ABSORPTION = register(new ProtocolRegistration(
            "armor_from_absorption", 2, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.armor_from_absorption.name", ArmorFromAbsorptionProtocolEffect::new
    ));

    public static final ProtocolRegistration ATTACK_DAMAGE_FROM_MISSING_HEALTH = register(new ProtocolRegistration(
            "attack_damage_from_missing_health", 2, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.attack_damage_from_missing_health.name", AttackDamageFromMissingHealthProtocolEffect::new
    ));

    public static final ProtocolRegistration CRITICAL_HIT_DAMAGE_RESPONSE = register(new ProtocolRegistration(
            "critical_hit_damage_response", 2, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.critical_hit_damage_response.name", CriticalHitDamageResponseProtocolEffect::new
    ));

    public static final ProtocolRegistration FULL_HEALTH_DAMAGE_REDUCTION = register(new ProtocolRegistration(
            "full_health_damage_reduction", 2, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.full_health_damage_reduction.name", FullHealthDamageReductionProtocolEffect::new
    ));

    public static final ProtocolRegistration LOW_HEALTH_ABSORPTION_SHIELD = register(new ProtocolRegistration(
            "low_health_absorption_shield", 2, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.low_health_absorption_shield.name", LowHealthAbsorptionShieldProtocolEffect::new
    ));

    public static final ProtocolRegistration MULTIPLIER_ARMOR = register(new ProtocolRegistration(
            "multiplier_armor", 2, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.multiplier_armor.name", MultiplierArmorProtocolEffect::new
    ));

    public static final ProtocolRegistration SHATTER_AND_POWDER_SNOW_FREEZE_IMMUNITY = register(new ProtocolRegistration(
            "shatter_and_powder_snow_freeze_immunity", 2, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.shatter_and_powder_snow_freeze_immunity.name", ShatterAndPowderSnowFreezeImmunityProtocolEffect::new
    ));

    public static final ProtocolRegistration SIZE_AND_REACH_BONUS = register(new ProtocolRegistration(
            "size_and_reach_bonus", 2, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.size_and_reach_bonus.name", SizeAndReachBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration HEALING_EFFECTIVENESS_BONUS = register(new ProtocolRegistration(
            "healing_effectiveness_bonus", 3, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.healing_effectiveness_bonus.name", HealingEffectivenessBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration MULTIPLIER_MAX_HEALTH = register(new ProtocolRegistration(
            "multiplier_max_health", 3, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.multiplier_max_health.name", MultiplierMaxHealthProtocolEffect::new
    ));

//=============================================СВОБОДА===============================================
    //СОБОДУ ПОПУГАЯМ
    public static final ProtocolRegistration BONUS_ORBITAL_CAMERA_RADIUS = register(new ProtocolRegistration(
            "bonus_orbital_camera_radius", 1, () -> ModItems.PROTOCOL_FREEDOM,
            "protocol.nohonor.bonus_orbital_camera_radius.name", BonusOrbitalCameraRadiusProtocolEffect::new
    ));

    public static final ProtocolRegistration COCKROACH = register(new ProtocolRegistration(
            "cockroach", 1, () -> ModItems.PROTOCOL_FREEDOM,
            "protocol.nohonor.cockroach.name", CockroachProtocolEffect::new
    ));

    public static final ProtocolRegistration FORWARD_SPRINT_JUMP_BONUS = register(new ProtocolRegistration(
            "forward_sprint_jump_bonus", 1, () -> ModItems.PROTOCOL_FREEDOM,
            "protocol.nohonor.forward_sprint_jump_bonus.name", ForwardSprintJumpBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration JUMP_HEIGHT_BONUS = register(new ProtocolRegistration(
            "jump_height_bonus", 1, () -> ModItems.PROTOCOL_FREEDOM,
            "protocol.nohonor.jump_height_bonus.name", JumpHeightBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration MOVEMENT_SPEED_BONUS = register(new ProtocolRegistration(
            "movement_speed_bonus", 1, () -> ModItems.PROTOCOL_FREEDOM,
            "protocol.nohonor.movement_speed_bonus.name", MovementSpeedBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration PERMANENT_SPEED = register(new ProtocolRegistration(
            "permanent_speed", 1, () -> ModItems.PROTOCOL_FREEDOM,
            "protocol.nohonor.permanent_speed.name", PermanentSpeedProtocolEffect::new
    ));

    public static final ProtocolRegistration SLOWNESS_IMMUNITY = register(new ProtocolRegistration(
            "slowness_immunity", 1, () -> ModItems.PROTOCOL_FREEDOM,
            "protocol.nohonor.slowness_immunity.name", SlownessImmunityProtocolEffect::new
    ));

    public static final ProtocolRegistration STEP_HEIGHT_BONUS = register(new ProtocolRegistration(
            "step_height_bonus", 1, () -> ModItems.PROTOCOL_FREEDOM,
            "protocol.nohonor.step_height_bonus.name", StepHeightBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration AMBIDEXTROUS = register(new ProtocolRegistration(
            "ambidextrous", 2, () -> ModItems.PROTOCOL_FREEDOM,
            "protocol.nohonor.ambidextrous.name", AmbidextrousProtocolEffect::new
    ));

    public static final ProtocolRegistration BOW_DAMAGE_FROM_DISTANCE = register(new ProtocolRegistration(
            "bow_damage_from_distance", 2, () -> ModItems.PROTOCOL_FREEDOM,
            "protocol.nohonor.bow_damage_from_distance.name", BowDamageFromDistanceProtocolEffect::new
    ));

    public static final ProtocolRegistration MACE_WIND_BURST = register(new ProtocolRegistration(
            "mace_wind_burst", 2, () -> ModItems.PROTOCOL_FREEDOM,
            "protocol.nohonor.mace_wind_burst.name", MaceWindBurstProtocolEffect::new
    ));

    public static final ProtocolRegistration SMALL_BODY_BONUS = register(new ProtocolRegistration(
            "small_body_bonus", 2, () -> ModItems.PROTOCOL_FREEDOM,
            "protocol.nohonor.small_body_bonus.name", SmallBodyBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration CRITICAL_OVERFLOW_TO_DAMAGE = register(new ProtocolRegistration(
            "critical_overflow_to_damage", 2, () -> ModItems.PROTOCOL_FREEDOM,
            "protocol.nohonor.critical_overflow_to_damage.name", CriticalOverflowToDamageProtocolEffect::new
    ));

    public static final ProtocolRegistration AIRBORNE_CRITICAL_HITS = register(new ProtocolRegistration(
            "airborne_critical_hits", 3, () -> ModItems.PROTOCOL_FREEDOM,
            "protocol.nohonor.airborne_critical_hits.name", AirborneCriticalHitsProtocolEffect::new
    ));

    public static final ProtocolRegistration GUARANTEED_CRITICAL_HIT = register(new ProtocolRegistration(
            "guaranteed_critical_hit", 3, () -> ModItems.PROTOCOL_FREEDOM,
            "protocol.nohonor.guaranteed_critical_hit.name", GuaranteedCriticalHitProtocolEffect::new
    ));

    public static final ProtocolRegistration DOUBLED_CRIT_CHANCE_REDUCED_CRIT_DAMAGE = register(new ProtocolRegistration(
            "doubled_crit_chance_reduced_crit_damage", 3, () -> ModItems.PROTOCOL_FREEDOM,
            "protocol.nohonor.doubled_crit_chance_reduced_crit_damage.name", DoubledCritChanceReducedCritDamageProtocolEffect::new
    ));

//==============================================ГОЛОС===================================================
    public static final ProtocolRegistration INVOKER = register(new ProtocolRegistration(
            "invoker", 1, () -> ModItems.PROTOCOL_VOICE,
            "protocol.nohonor.invoker.name", InvokerProtocolEffect::new
    ));

    public static final ProtocolRegistration TOTEM_EFFECT_AMPLIFICATION = register(new ProtocolRegistration(
            "totem_effect_amplification", 1, () -> ModItems.PROTOCOL_VOICE,
            "protocol.nohonor.totem_effect_amplification.name", TotemEffectAmplificationProtocolEffect::new
    ));

    public static final ProtocolRegistration AUTO_TOTEM_EQUIP = register(new ProtocolRegistration(
            "auto_totem_equip", 2, () -> ModItems.PROTOCOL_VOICE,
            "protocol.nohonor.auto_totem_equip.name", AutoTotemEquipProtocolEffect::new
    ));

    public static final ProtocolRegistration HEALING_FROM_HARMFUL_EFFECTS = register(new ProtocolRegistration(
            "healing_from_harmful_effects", 2, () -> ModItems.PROTOCOL_VOICE,
            "protocol.nohonor.healing_from_harmful_effects.name", HealingFromHarmfulEffectsProtocolEffect::new
    ));

    public static final ProtocolRegistration SHATTER_AURA = register(new ProtocolRegistration(
            "shatter_aura", 2, () -> ModItems.PROTOCOL_VOICE,
            "protocol.nohonor.shatter_aura.name", ShatterAuraProtocolEffect::new
    ));

    public static final ProtocolRegistration UNIVERSAL_SMITE = register(new ProtocolRegistration(
            "universal_smite", 2, () -> ModItems.PROTOCOL_VOICE,
            "protocol.nohonor.universal_smite.name", UniversalSmiteProtocolEffect::new
    ));

    public static final ProtocolRegistration HARMFUL_EFFECT_IMMUNITY = register(new ProtocolRegistration(
            "harmful_effect_immunity", 3, () -> ModItems.PROTOCOL_VOICE,
            "protocol.nohonor.harmful_effect_immunity.name", HarmfulEffectImmunityProtocolEffect::new
    ));

    public static final ProtocolRegistration INVENTORY_TOTEM_ACTIVATION = register(new ProtocolRegistration(
            "inventory_totem_activation", 3, () -> ModItems.PROTOCOL_VOICE,
            "protocol.nohonor.inventory_totem_activation.name", InventoryTotemActivationProtocolEffect::new
    ));

    public static final ProtocolRegistration RESURRECTION_BLOCK_IMMUNITY = register(new ProtocolRegistration(
            "resurrection_block_immunity", 3, () -> ModItems.PROTOCOL_VOICE,
            "protocol.nohonor.resurrection_block_immunity.name", ResurrectionBlockImmunityProtocolEffect::new
    ));

//============================================ТИШИНА=============================================
    public static final ProtocolRegistration ARMOR_PENETRATION = register(new ProtocolRegistration(
            "armor_penetration", 1, () -> ModItems.PROTOCOL_SILENCE,
            "protocol.nohonor.armor_penetration.name", ArmorPenetrationProtocolEffect::new
    ));

    public static final ProtocolRegistration UNDEAD = register(new ProtocolRegistration(
            "undead", 1, () -> ModItems.PROTOCOL_SILENCE,
            "protocol.nohonor.undead.name", UndeadProtocolEffect::new
    ));

    public static final ProtocolRegistration VOID_CURSE = register(new ProtocolRegistration(
            "void_curse", 1, () -> ModItems.PROTOCOL_SILENCE,
            "protocol.nohonor.void_curse.name", VoidCurseProtocolEffect::new
    ));

    public static final ProtocolRegistration CURSE_IMMUNITY = register(new ProtocolRegistration(
            "curse_immunity", 2, () -> ModItems.PROTOCOL_SILENCE,
            "protocol.nohonor.curse_immunity.name", CurseImmunityProtocolEffect::new
    ));

    public static final ProtocolRegistration UNDEAD_LICH_TRANSFORMATION = register(new ProtocolRegistration(
            "undead_lich_transformation", 2, () -> ModItems.PROTOCOL_SILENCE,
            "protocol.nohonor.undead_lich_transformation.name", UndeadLichTransformationProtocolEffect::new
    ));

    public static final ProtocolRegistration INVISIBILITY_FIRST_STRIKE_BONUS = register(new ProtocolRegistration(
            "invisibility_first_strike_bonus", 3, () -> ModItems.PROTOCOL_SILENCE,
            "protocol.nohonor.invisibility_first_strike_bonus.name", InvisibilityFirstStrikeBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration NEARBY_TOTEM_THEFT = register(new ProtocolRegistration(
            "nearby_totem_theft", 3, () -> ModItems.PROTOCOL_SILENCE,
            "protocol.nohonor.nearby_totem_theft.name", NearbyTotemTheftProtocolEffect::new
    ));

    public static final ProtocolRegistration PERMANENT_HANAHAKI = register(new ProtocolRegistration(
            "permanent_hanahaki", 3, () -> ModItems.PROTOCOL_SILENCE,
            "protocol.nohonor.permanent_hanahaki.name", PermanentHanahakiProtocolEffect::new
    ));

    public static final ProtocolRegistration PURE_DAMAGE_BONUS = register(new ProtocolRegistration(
            "pure_damage_bonus", 3, () -> ModItems.PROTOCOL_SILENCE,
            "protocol.nohonor.pure_damage_bonus.name", PureDamageBonusProtocolEffect::new
    ));

    public static final ProtocolRegistration RESURRECTION_BLOCK_AURA = register(new ProtocolRegistration(
            "resurrection_block_aura", 3, () -> ModItems.PROTOCOL_SILENCE,
            "protocol.nohonor.resurrection_block_aura.name", ResurrectionBlockAuraProtocolEffect::new
    ));

    public static final ProtocolRegistration RESURRECTION_BLOCK_ON_KILL = register(new ProtocolRegistration(
            "resurrection_block_on_kill", 3, () -> ModItems.PROTOCOL_SILENCE,
            "protocol.nohonor.resurrection_block_on_kill.name", ResurrectionBlockOnKillProtocolEffect::new
    ));

    public static final ProtocolRegistration TRUE_IMMORTALITY = register(new ProtocolRegistration(
            "true_immortality", 3, () -> ModItems.PROTOCOL_SILENCE,
            "protocol.nohonor.true_immortality.name", TrueImmortalityProtocolEffect::new
    ));


    public static final ProtocolRegistration PERMANENT_NIGHT_VISION = register(new ProtocolRegistration(
            "permanent_night_vision", 1, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.permanent_night_vision.name", PermanentNightVisionProtocolEffect::new
    ));

    public static final ProtocolRegistration BLINDNESS_AND_DARKNESS_IMMUNITY = register(new ProtocolRegistration(
            "blindness_and_darkness_immunity", 1, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.blindness_and_darkness_immunity.name", BlindnessAndDarknessImmunityProtocolEffect::new
    ));

    public static final ProtocolRegistration OBLIVION_IMMUNITY = register(new ProtocolRegistration(
            "oblivion_immunity", 1, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.oblivion_immunity.name", OblivionImmunityProtocolEffect::new
    ));

    public static final ProtocolRegistration PERMANENT_RESISTANCE = register(new ProtocolRegistration(
            "permanent_resistance", 1, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.permanent_resistance.name", PermanentResistanceProtocolEffect::new
    ));

    public static final ProtocolRegistration TENACITY_REGENERATION = register(new ProtocolRegistration(
            "tenacity_regeneration", 1, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.tenacity_regeneration.name", TenacityRegenerationProtocolEffect::new
    ));


    public static final ProtocolRegistration OBLIVION_DURATION_EXTEND_ON_HIT = register(new ProtocolRegistration(
            "oblivion_duration_extend_on_hit", 1, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.oblivion_duration_extend_on_hit.name", OblivionDurationExtendOnHitProtocolEffect::new
    ));

    public static final ProtocolRegistration POISON_DURATION_EXTEND_ON_HIT = register(new ProtocolRegistration(
            "poison_duration_extend_on_hit", 1, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.poison_duration_extend_on_hit.name", PoisonDurationExtendOnHitProtocolEffect::new
    ));

    public static final ProtocolRegistration CURSE_DURATION_EXTEND_ON_HIT = register(new ProtocolRegistration(
            "curse_duration_extend_on_hit", 1, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.curse_duration_extend_on_hit.name", CurseDurationExtendOnHitProtocolEffect::new
    ));

    public static final ProtocolRegistration SHATTER_DURATION_EXTEND_ON_HIT = register(new ProtocolRegistration(
            "shatter_duration_extend_on_hit", 1, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.shatter_duration_extend_on_hit.name", ShatterDurationExtendOnHitProtocolEffect::new
    ));

    public static final ProtocolRegistration ICHOR_DURATION_EXTEND_ON_HIT = register(new ProtocolRegistration(
            "ichor_duration_extend_on_hit", 1, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.ichor_duration_extend_on_hit.name", IchorDurationExtendOnHitProtocolEffect::new
    ));

    public static final ProtocolRegistration WEAKNESS_DURATION_EXTEND_ON_HIT = register(new ProtocolRegistration(
            "weakness_duration_extend_on_hit", 1, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.weakness_duration_extend_on_hit.name", WeaknessDurationExtendOnHitProtocolEffect::new
    ));

    public static final ProtocolRegistration WITHER_DURATION_EXTEND_ON_HIT = register(new ProtocolRegistration(
            "wither_duration_extend_on_hit", 1, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.wither_duration_extend_on_hit.name", WitherDurationExtendOnHitProtocolEffect::new
    ));


    private static ProtocolRegistration register(ProtocolRegistration registration) {
        if (REGISTRY.putIfAbsent(registration.id(), registration) != null) {
            throw new IllegalStateException("Duplicate protocol id: " + registration.id());
        }
        return registration;
    }

    public static ProtocolRegistration get(String id) {
        return REGISTRY.get(id);
    }

    public static Collection<ProtocolRegistration> all() {
        return Collections.unmodifiableCollection(REGISTRY.values());
    }

    public static void initialize() {
        NOHONOR.LOGGER.info("Registering Protocols for " + NOHONOR.MOD_ID);
    }

}