package zver.nohonor.protocol.effect.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;

//Показатели ванильной брони по материалам (26.2) - для протокола Armor Material Upgrade.
//Цифры те же, что в ванильных ArmorMaterial и в комментариях ModArmorMaterials: защита по деталям, прочность брони
//(toughness) и сопротивление отбрасыванию - всё НА ОДНУ деталь.
//Модовая броня (nohonor:...) сюда не входит: нужен материал - добавь строку в MATERIALS.
public final class ArmorTables {

    //Слоты игрока, в которых бывает броня, в том же порядке, что и массивы защиты ниже
    public static final List<EquipmentSlot> SLOTS =
            List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

    //Окончание id предмета для каждой детали: leather_helmet, iron_chestplate, ...
    private static final String[] SUFFIXES = {"_helmet", "_chestplate", "_leggings", "_boots"};

    //defense: шлем, нагрудник, поножи, ботинки; -1 = такой детали у материала нет
    public record Material(String prefix, int[] defense, double toughness, double knockbackResistance) {

        //Защита этого материала в слоте (индекс как в SLOTS), -1 = детали нет
        public int defenseAt(int slotIndex) {
            return this.defense[slotIndex];
        }

        //Эта деталь именно этого материала? (leather_helmet, но не iron_helmet и не чужой мод)
        public boolean isPiece(ItemStack stack, int slotIndex) {
            if (stack.isEmpty() || this.defense[slotIndex] < 0) {
                return false;
            }
            Identifier key = BuiltInRegistries.ITEM.getKey(stack.getItem());
            return key.toString().equals("minecraft:" + this.prefix + SUFFIXES[slotIndex]);
        }
    }

    private static final List<Material> MATERIALS = List.of(
            new Material("leather", new int[]{1, 3, 2, 1}, 0.0, 0.0),
            new Material("copper", new int[]{2, 4, 3, 1}, 0.0, 0.0),
            new Material("chainmail", new int[]{2, 5, 4, 1}, 0.0, 0.0),
            new Material("iron", new int[]{2, 6, 5, 2}, 0.0, 0.0),
            new Material("golden", new int[]{2, 5, 3, 1}, 0.0, 0.0),
            new Material("diamond", new int[]{3, 8, 6, 3}, 2.0, 0.0),
            new Material("netherite", new int[]{3, 8, 6, 3}, 3.0, 0.1),
            new Material("turtle", new int[]{2, -1, -1, -1}, 0.0, 0.0));

    private ArmorTables() {
    }

    //Материал по имени из параметра: "leather", "iron", "gold" (= golden), "minecraft:diamond" ... Неизвестный -> null
    public static Material find(String name) {
        String normalized = name.trim().toLowerCase(Locale.ROOT);
        if (normalized.startsWith("minecraft:")) {
            normalized = normalized.substring("minecraft:".length());
        }
        if (normalized.equals("gold")) {
            normalized = "golden";
        }
        for (Material material : MATERIALS) {
            if (material.prefix().equals(normalized)) {
                return material;
            }
        }
        return null;
    }

    //Известные имена (для сообщения об ошибке в логе)
    public static String knownNames() {
        StringBuilder names = new StringBuilder();
        for (Material material : MATERIALS) {
            if (!names.isEmpty()) {
                names.append(", ");
            }
            names.append(material.prefix());
        }
        return names.toString();
    }

}
