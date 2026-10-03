package zver.nohonor.mixin.custom_mechanics.protocol;

import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zver.nohonor.custom_mechanics.protocol.ProtocolContainerAccess;
import zver.nohonor.tag.ModTags;

@Mixin(InventoryMenu.class)
public abstract class InventoryMenuProtocolSlotsMixin {

    private static final int PANEL_X = 184;
    private static final int BOTTOM_SLOT_Y = 116;
    private static final int SLOT_STEP = 18;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void nohonor$addProtocolSlots(Inventory inventory, boolean active, Player owner, CallbackInfo ci) {
        AbstractContainerMenuAccessor accessor = (AbstractContainerMenuAccessor) this;
        Container protocolContainer = (Container) (ProtocolContainerAccess) owner;

        for (int i = 0; i < ProtocolContainerAccess.NEUTRAL_SLOT_COUNT; i++) {
            int slotIndex = ProtocolContainerAccess.NEUTRAL_SLOT_START + i;
            accessor.nohonor$addSlot(nohonor$slot(protocolContainer, slotIndex, ModTags.Items.PROTOCOLS_NEUTRAL));
        }
        for (int i = 0; i < ProtocolContainerAccess.ELEMENTAL_SLOT_COUNT; i++) {
            int slotIndex = ProtocolContainerAccess.ELEMENTAL_SLOT_START + i;
            accessor.nohonor$addSlot(nohonor$slot(protocolContainer, slotIndex, ModTags.Items.PROTOCOLS_ELEMENTAL));
        }
        accessor.nohonor$addSlot(nohonor$slot(protocolContainer, ProtocolContainerAccess.CORE_SLOT_INDEX, ModTags.Items.CORE_PROTOCOLS));
    }

    private static Slot nohonor$slot(Container container, int slotIndex, TagKey<Item> allowedTag) {
        int y = BOTTOM_SLOT_Y - slotIndex * SLOT_STEP;
        return new ProtocolTagSlot(container, slotIndex, PANEL_X, y, allowedTag);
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