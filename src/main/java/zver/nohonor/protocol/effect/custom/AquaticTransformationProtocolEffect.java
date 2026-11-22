package zver.nohonor.protocol.effect.custom;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;
import java.util.Set;

//Aquatic Transformation: игрок - обитатель водоёмов. Три независимые части:
//  1) водное существо: игра считает игрока "водным" (тег #minecraft:aquatic) - на него действуют data-driven проверки типа,
//     в первую очередь чары: Пронзатель (Impaling) бьёт его усиленно, как рыбу;
//  2) скорость плавания: атрибут WATER_MOVEMENT_EFFICIENCY (тот же, что у Подводной ходьбы), ADD_VALUE.
//     Диапазон атрибута 0..1: 1.0 = как Подводная ходьба III (максимум). НА ЗЕМЛЕ работает полностью, а на плаву (ноги
//     не касаются дна) ваниль делит значение пополам - то есть 1.0 даёт на плаву эффект уровня 0.5;
//  3) дыхание под водой: воздух не убывает (так же, как у Undead - не эффектом зелья, значка нет).
//"Манёвренность" из каталога отменена (решение Max). Числовые значения Max не задавал: по умолчанию бонус плавания 1.0 - моё предположение.
//Параметры:
//  enable_aquatic_classification - считать игрока водным существом (по умолчанию да)
//  swim_speed_bonus              - прибавка к скорости плавания, 0..1 (по умолчанию 1.0; флаги складываются)
//  underwater_breathing          - дыхание под водой (по умолчанию да)
//Несколько флагов: бонус плавания складывается, остальные части включены, если включены хотя бы у одного.
//Пример (только плавание, без дыхания): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"aquatic_transformation",params:{underwater_breathing:false,enable_aquatic_classification:false}}]}]
public class AquaticTransformationProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec AQUATIC_CLASSIFICATION = ParamSpec.toggle("enable_aquatic_classification", true);
    public static final ParamSpec SWIM_SPEED_BONUS = ParamSpec.number("swim_speed_bonus", 1.0f, 0.0f, 1.0f);
    public static final ParamSpec UNDERWATER_BREATHING = ParamSpec.toggle("underwater_breathing", true);

    private static final Slot SWIM = slot(Attributes.WATER_MOVEMENT_EFFICIENCY, "protocol_aquatic_transformation_swim",
            AttributeModifier.Operation.ADD_VALUE);
    private static final List<Slot> SLOTS = List.of(SWIM);

    //#minecraft:aquatic - на него смотрит #sensitive_to_impaling
    private static final TagKey<EntityType<?>> AQUATIC =
            TagKey.create(Registries.ENTITY_TYPE, Identifier.withDefaultNamespace("aquatic"));

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.aquatic_transformation.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(AQUATIC_CLASSIFICATION, SWIM_SPEED_BONUS, UNDERWATER_BREATHING);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of(SWIM.with(sum(entries, SWIM_SPEED_BONUS)));
    }

    @Override
    public Set<TagKey<EntityType<?>>> treatedAsTags(List<ProtocolEffectEntry> entries) {
        return ProtocolEffectEntry.anyToggle(entries, AQUATIC_CLASSIFICATION) ? Set.of(AQUATIC) : Set.of();
    }

    @Override
    public void onTick(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        //Дыхание: воздух не убывает (как у Undead)
        if (ProtocolEffectEntry.anyToggle(entries, UNDERWATER_BREATHING)) {
            int maxAir = player.getMaxAirSupply();
            if (player.getAirSupply() < maxAir) {
                player.setAirSupply(maxAir);
            }
        }
    }

}
