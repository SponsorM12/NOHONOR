package zver.nohonor.protocol.effect.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import zver.nohonor.NOHONOR;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

//Список предметов и тегов предметов из строкового параметра эффекта.
//Формат: через запятую; тег начинается с решётки; без пространства имён = minecraft.
//  "#minecraft:swords,#minecraft:axes"          - любой меч или топор
//  "minecraft:mace,#nohonor:abbot"              - булава и всё из тега nohonor:abbot
//Один и тот же текст разбирается один раз (кэш), неверные куски пропускаются с предупреждением в лог
public final class ItemMatcher {

    private static final Map<String, ItemMatcher> CACHE = new ConcurrentHashMap<>();

    private final List<TagKey<Item>> tags;
    private final Set<Identifier> items;

    private ItemMatcher(List<TagKey<Item>> tags, Set<Identifier> items) {
        this.tags = tags;
        this.items = items;
    }

    public static ItemMatcher parse(String list) {
        return CACHE.computeIfAbsent(list, ItemMatcher::build);
    }

    private static ItemMatcher build(String list) {
        List<TagKey<Item>> tags = new ArrayList<>();
        Set<Identifier> items = new HashSet<>();
        for (String raw : list.split(",")) {
            String part = raw.trim();
            if (part.isEmpty()) {
                continue;
            }
            boolean isTag = part.startsWith("#");
            Identifier id = ProtocolIds.parse(isTag ? part.substring(1) : part);
            if (id == null) {
                NOHONOR.LOGGER.warn("Protocol param: '{}' in item list \"{}\" is not a valid id - skipped", part, list);
                continue;
            }
            if (isTag) {
                tags.add(TagKey.create(Registries.ITEM, id));
            } else {
                items.add(id);
            }
        }
        return new ItemMatcher(List.copyOf(tags), Set.copyOf(items));
    }

    public boolean matches(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        for (TagKey<Item> tag : this.tags) {
            if (stack.is(tag)) {
                return true;
            }
        }
        return !this.items.isEmpty() && this.items.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    //Есть ли подходящий предмет ГДЕ УГОДНО у игрока: все слоты инвентаря, обе руки и броня.
    //(броня и вторая рука по факту лежат в том же инвентаре; слоты экипировки проверяются отдельно ещё раз - на случай,
    //если в этой версии они в getContainerSize не входят. Предмет на курсоре в открытом меню не считается)
    public boolean anyIn(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (matches(inventory.getItem(slot))) {
                return true;
            }
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (matches(player.getItemBySlot(slot))) {
                return true;
            }
        }
        return false;
    }

}
