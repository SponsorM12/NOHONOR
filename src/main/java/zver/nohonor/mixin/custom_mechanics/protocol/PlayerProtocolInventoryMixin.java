package zver.nohonor.mixin.custom_mechanics.protocol;

import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zver.nohonor.custom_mechanics.protocol.ProtocolContainerAccess;

import java.util.List;

//Поле НЕ final и без инициализатора при объявлении - намеренно, ленивая
//инициализация вместо надежды на угаданный порядок конструктора Player
//(InventoryMenu создаётся прямо внутри него - см. разбор падения "Invalid player data")
@Mixin(Player.class)
public abstract class PlayerProtocolInventoryMixin implements ProtocolContainerAccess {

    @Unique
    private NonNullList<ItemStack> nohonor$protocolItems;

    @Override
    public NonNullList<ItemStack> getItems() {
        if (this.nohonor$protocolItems == null) {
            this.nohonor$protocolItems = NonNullList.withSize(ProtocolContainerAccess.SLOT_COUNT, ItemStack.EMPTY);
        }
        return this.nohonor$protocolItems;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void nohonor$saveProtocolItems(ValueOutput output, CallbackInfo ci) {
        output.store("nohonor:protocol_items", ItemStack.OPTIONAL_CODEC.listOf(), List.copyOf(this.getItems()));
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void nohonor$loadProtocolItems(ValueInput input, CallbackInfo ci) {
        List<ItemStack> loaded = input.read("nohonor:protocol_items", ItemStack.OPTIONAL_CODEC.listOf()).orElse(List.of());
        NonNullList<ItemStack> items = this.getItems();
        for (int i = 0; i < items.size(); i++) {
            items.set(i, i < loaded.size() ? loaded.get(i) : ItemStack.EMPTY);
        }
    }

}