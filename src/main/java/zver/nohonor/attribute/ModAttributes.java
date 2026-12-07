package zver.nohonor.attribute;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import zver.nohonor.NOHONOR;

//Критический шанс: вероятность крита у ближнего удара с полным зарядом, если ваниль крит не дала.
//Значение - доля: 1.0 = 100%. Максимум 10.0 (1000%): излишек над 100% конвертируется Storm Blade в крит-урон.
//Источники: протоколы (attributeModifiers), предметы (data-компонент minecraft:attribute_modifiers).
//Решение "крит ли" читает его ProtocolManager.decideCritical; синхронизация на клиент - setSyncable.
public final class ModAttributes {

    public static final Holder<Attribute> CRITICAL_HIT_CHANCE = Registry.registerForHolder(
            BuiltInRegistries.ATTRIBUTE,
            Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "critical_hit_chance"),
            new RangedAttribute("attribute.nohonor.critical_hit_chance", 0.0, 0.0, 10.0)
                    .setSyncable(true));

    public static void initialize() {
        NOHONOR.LOGGER.info("Registering Attributes for " + NOHONOR.MOD_ID);
    }
}