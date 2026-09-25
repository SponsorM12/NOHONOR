package zver.nohonor.mixin.custom_mechanics.protocol;

import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import zver.nohonor.custom_mechanics.protocol.ProtocolContainerAccess;

@Mixin(Player.class)
public abstract class PlayerProtocolContainerMixin implements ProtocolContainerAccess {

    @Unique
    private final NonNullList<ItemStack> nohonor$protocolItems =
            NonNullList.withSize(ProtocolContainerAccess.SLOT_COUNT, ItemStack.EMPTY);

    @Override
    public NonNullList<ItemStack> getItems() {
        return this.nohonor$protocolItems;
    }

}