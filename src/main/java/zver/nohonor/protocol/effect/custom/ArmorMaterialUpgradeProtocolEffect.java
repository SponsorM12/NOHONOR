package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import zver.nohonor.NOHONOR;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.ArmorTables;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

//Armor Material Upgrade: показатели брони одного материала считаются как у другого.
//По умолчанию кожаная броня даёт столько же, сколько железная.
//Как работает: за КАЖДУЮ надетую деталь материала source_material игрок получает разницу таблиц ванильных материалов
//(защита детали, прочность брони toughness, сопротивление отбрасыванию) между target_material и source_material.
//Например кожаный нагрудник (3) -> железный (6): +3 брони. Выглядит броня по-прежнему как кожаная, чары и прочность не меняются.
//Деталь, которой нет у целевого материала (черепаший шлем - единственная деталь turtle), не меняется.
//Модовая броня (nohonor:...) не поддерживается: в таблицах только ванильная.
//Параметры (оба - строки):
//  source_material - чья броня "улучшается". По умолчанию "leather"
//  target_material - чьи показатели получает. По умолчанию "iron"
//  Допустимы: leather, copper, chainmail, iron, gold, diamond, netherite, turtle
//Несколько флагов работают независимо: кожа->железо и кольчуга->алмаз дают каждый свою добавку.
//Потолок брони в ванили - 30.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"armor_material_upgrade",params:{source_material:"iron",target_material:"netherite"}}]}]
public class ArmorMaterialUpgradeProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec SOURCE_MATERIAL = ParamSpec.text("source_material", "leather");
    public static final ParamSpec TARGET_MATERIAL = ParamSpec.text("target_material", "iron");

    private static final Slot ARMOR = slot(Attributes.ARMOR, "protocol_armor_material_upgrade_armor",
            AttributeModifier.Operation.ADD_VALUE);
    private static final Slot TOUGHNESS = slot(Attributes.ARMOR_TOUGHNESS, "protocol_armor_material_upgrade_toughness",
            AttributeModifier.Operation.ADD_VALUE);
    private static final Slot KNOCKBACK = slot(Attributes.KNOCKBACK_RESISTANCE, "protocol_armor_material_upgrade_knockback",
            AttributeModifier.Operation.ADD_VALUE);
    private static final List<Slot> SLOTS = List.of(ARMOR, TOUGHNESS, KNOCKBACK);

    //Неверные пары материалов, про которые уже написали в лог (чтобы не спамить каждый тик)
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.armor_material_upgrade.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(SOURCE_MATERIAL, TARGET_MATERIAL);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        double armor = 0.0;
        double toughness = 0.0;
        double knockback = 0.0;
        for (ProtocolEffectEntry entry : entries) {
            String sourceName = entry.text(SOURCE_MATERIAL);
            String targetName = entry.text(TARGET_MATERIAL);
            ArmorTables.Material source = ArmorTables.find(sourceName);
            ArmorTables.Material target = ArmorTables.find(targetName);
            if (source == null || target == null) {
                warnOnce(sourceName, targetName);
                continue;
            }
            for (int index = 0; index < ArmorTables.SLOTS.size(); index++) {
                ItemStack worn = player.getItemBySlot(ArmorTables.SLOTS.get(index));
                if (!source.isPiece(worn, index) || target.defenseAt(index) < 0) {
                    continue;
                }
                armor += target.defenseAt(index) - source.defenseAt(index);
                toughness += target.toughness() - source.toughness();
                knockback += target.knockbackResistance() - source.knockbackResistance();
            }
        }
        return List.of(ARMOR.with(armor), TOUGHNESS.with(toughness), KNOCKBACK.with(knockback));
    }

    private static void warnOnce(String sourceName, String targetName) {
        if (WARNED.add(sourceName + "->" + targetName)) {
            NOHONOR.LOGGER.warn("Protocol 'armor_material_upgrade': unknown material in '{}' -> '{}'. Known: {}",
                    sourceName, targetName, ArmorTables.knownNames());
        }
    }

}
