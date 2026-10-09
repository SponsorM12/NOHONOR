package zver.nohonor.menu.custom.protocol;

import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import zver.nohonor.custom_mechanics.protocol.ProtocolContainerAccess;
import zver.nohonor.menu.ModMenuTypes;
import zver.nohonor.tag.ModTags;

public class ProtocolMenu extends AbstractContainerMenu {

    private static final int PROTOCOL_SLOT_COUNT = ProtocolContainerAccess.SLOT_COUNT;

    private final Container protocolInventory;

    public ProtocolMenu(int containerId, Inventory playerInventory) {
        super(ModMenuTypes.PROTOCOL_MENU, containerId);

        Player player = playerInventory.player;
        this.protocolInventory = (Container) (ProtocolContainerAccess) player;

        for (int i = 0; i < ProtocolContainerAccess.NEUTRAL_SLOT_COUNT; i++) {
            int slotIndex = ProtocolContainerAccess.NEUTRAL_SLOT_START + i;
            this.addSlot(new ProtocolTagSlot(this.protocolInventory, slotIndex,
                    26 + i * 18, 20, ModTags.Items.PROTOCOLS_NEUTRAL));
        }
        for (int i = 0; i < ProtocolContainerAccess.ELEMENTAL_SLOT_COUNT; i++) {
            int slotIndex = ProtocolContainerAccess.ELEMENTAL_SLOT_START + i;
            this.addSlot(new ProtocolTagSlot(this.protocolInventory, slotIndex,
                    80 + i * 18, 20, ModTags.Items.PROTOCOLS_ELEMENTAL));
        }
        this.addSlot(new ProtocolTagSlot(this.protocolInventory, ProtocolContainerAccess.CORE_SLOT_INDEX,
                134, 20, ModTags.Items.CORE_PROTOCOLS));

        this.addStandardInventorySlots(playerInventory, 8, 51);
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

    private static class ProtocolTagSlot extends Slot {
        private final TagKey<Item> allowedTag;

        ProtocolTagSlot(Container container, int index, int x, int y, TagKey<Item> allowedTag) {
            super(container, index, x, y);
            this.allowedTag = allowedTag;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.is(this.allowedTag);
        }
    }

}