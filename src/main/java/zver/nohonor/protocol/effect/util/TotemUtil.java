package zver.nohonor.protocol.effect.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

//Помощники для Тотемов бессмертия.
//Тотем - это ЛЮБОЙ предмет с компонентом DEATH_PROTECTION: ровно это проверяет ваниль в LivingEntity.checkTotemDeathProtection,
//так что тотемами считаются и предметы из модов, если у них есть этот компонент
public final class TotemUtil {

    //Сколько первых слотов Inventory - основной инвентарь игрока: 0-8 хотбар, 9-35 сумка (как в QuickStackHandler).
    //Дальше идут броня, вторая рука и прочая экипировка: вторую руку проверяет сама ваниль, а в броне тотем не "лежит в инвентаре"
    private static final int MAIN_INVENTORY_SLOTS = 36;

    private TotemUtil() {
    }

    public static boolean isTotem(ItemStack stack) {
        return !stack.isEmpty() && stack.get(DataComponents.DEATH_PROTECTION) != null;
    }

    //Номер первого слота основного инвентаря (хотбар, потом сумка) с тотемом, либо -1, если тотемов нет
    public static int findInventoryTotem(Player player) {
        Inventory inventory = player.getInventory();
        int slots = Math.min(MAIN_INVENTORY_SLOTS, inventory.getContainerSize());
        for (int slot = 0; slot < slots; slot++) {
            if (isTotem(inventory.getItem(slot))) {
                return slot;
            }
        }
        return -1;
    }

}
