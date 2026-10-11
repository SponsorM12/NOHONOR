package zver.nohonor.menu.custom.protocol;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zver.nohonor.custom_mechanics.protocol.ProtocolContainerAccess;
import zver.nohonor.item.ModItems;
import zver.nohonor.menu.ModMenuTypes;
import zver.nohonor.tag.ModTags;

import java.util.function.Predicate;

public class ProtocolMenu extends AbstractContainerMenu {

    private static final int PROTOCOL_SLOT_COUNT = ProtocolContainerAccess.SLOT_COUNT;

    //Нижняя пара - нейтральные (индексы 0, 1), верхняя пара - стихийные (индексы 2, 3),
    private static final int[] PAIR_X = {13, 38};
    private static final int NEUTRAL_Y = 62;
    private static final int ELEMENTAL_Y = 8;
    //Центральный большой слот
    private static final int CORE_X = 26;   //рамка 20x20 начинается в x=24, предмет 16x16 по центру: +2
    private static final int CORE_Y = 35;   //рамка начинается в y=33
    //Инвентарь игрока
    private static final int INVENTORY_X = 8;
    private static final int INVENTORY_Y = 84;

    private final Container protocolInventory;

    public ProtocolMenu(int containerId, Inventory playerInventory) {
        super(ModMenuTypes.PROTOCOL_MENU, containerId);

        Player player = playerInventory.player;
        this.protocolInventory = (Container) (ProtocolContainerAccess) player;

        for (int i = 0; i < ProtocolContainerAccess.NEUTRAL_SLOT_COUNT; i++) {
            this.addSlot(new ProtocolSlot(this.protocolInventory, ProtocolContainerAccess.NEUTRAL_SLOT_START + i,
                    PAIR_X[i], NEUTRAL_Y, ProtocolMenu::isNeutralProtocol));
        }
        for (int i = 0; i < ProtocolContainerAccess.ELEMENTAL_SLOT_COUNT; i++) {
            this.addSlot(new ProtocolSlot(this.protocolInventory, ProtocolContainerAccess.ELEMENTAL_SLOT_START + i,
                    PAIR_X[i], ELEMENTAL_Y, ProtocolMenu::isElementalProtocol));
        }
        this.addSlot(new ProtocolSlot(this.protocolInventory, ProtocolContainerAccess.CORE_SLOT_INDEX,
                CORE_X, CORE_Y, ProtocolMenu::isCoreProtocol));

        this.addStandardInventorySlots(playerInventory, INVENTORY_X, INVENTORY_Y);
    }

    //Core-протоколы несут ОБЕ метки (свою стихию + core_protocols), поэтому в обычные слоты
    //их нужно исключать явно, иначе они встают на места обычных
    private static boolean isNeutralProtocol(ItemStack stack) {
        return stack.is(ModTags.Items.PROTOCOLS_NEUTRAL) && !stack.is(ModTags.Items.CORE_PROTOCOLS);
    }

    private static boolean isElementalProtocol(ItemStack stack) {
        return stack.is(ModTags.Items.PROTOCOLS_ELEMENTAL) && !stack.is(ModTags.Items.CORE_PROTOCOLS);
    }

    //"Форма для core-протокола" лежит в теге core_protocols, но это заготовка, а не протокол
    private static boolean isCoreProtocol(ItemStack stack) {
        return stack.is(ModTags.Items.CORE_PROTOCOLS) && !stack.is(ModItems.CORE_PROTOCOL_FORM);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = this.slots.get(index);
        if (sourceSlot == null || !sourceSlot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        if (index < PROTOCOL_SLOT_COUNT) {
            if (!this.moveItemStackTo(sourceStack, PROTOCOL_SLOT_COUNT, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!this.moveItemStackTo(sourceStack, 0, PROTOCOL_SLOT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (sourceStack.isEmpty()) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        sourceSlot.onTake(player, sourceStack);
        return copyOfSourceStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.protocolInventory.stillValid(player);
    }

    private static class ProtocolSlot extends Slot {
        private final Predicate<ItemStack> filter;

        ProtocolSlot(Container container, int index, int x, int y, Predicate<ItemStack> filter) {
            super(container, index, x, y);
            this.filter = filter;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return this.filter.test(stack);
        }
    }

}