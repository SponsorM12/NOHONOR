package zver.nohonor.custom_mechanics.protocol;

import zver.nohonor.block.entity.ImplementedInventory;

public interface ProtocolContainerAccess extends ImplementedInventory {

    int SLOT_COUNT = 5;
    int NEUTRAL_SLOT_START = 0;
    int NEUTRAL_SLOT_COUNT = 2;
    int ELEMENTAL_SLOT_START = 2;
    int ELEMENTAL_SLOT_COUNT = 2;
    int CORE_SLOT_INDEX = 4;

    @Override
    default int getMaxStackSize() {
        return 1;
    }

}