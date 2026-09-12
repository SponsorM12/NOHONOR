package zver.nohonor.client.mixin.custom_mechanics.item_lock;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zver.nohonor.networking.packet.ToggleItemLockC2S;

//Работает в ЛЮБОМ экране контейнера (не только в InventoryScreen) - нижняя сетка
//инвентаря игрока видна в любом Screen'е, лочить можно откуда угодно
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenLockToggleMixin extends Screen {

    @Shadow protected Slot hoveredSlot;

    protected AbstractContainerScreenLockToggleMixin(Component title) {
        super(title);
    }

    //С 26.2 mouseClicked принимает MouseButtonEvent(x, y, buttonInfo) + doubleClick вместо
    //(double mouseX, double mouseY, int button) - тот же виток рефакторинга инпута, что дал
    //ContainerInput в менюшных миксинах. Кнопку теперь берём через click.button()
    //hasAltDown() тоже переехал в этом же витке - это больше не статический метод Screen,
    //а метод экземпляра Minecraft (аналогично hasControlDown()/hasShiftDown())
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void nohonor$toggleLockOnAltClick(MouseButtonEvent click, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (click.button() != 0 || !Minecraft.getInstance().hasAltDown()) return;
        if (this.hoveredSlot == null || !this.hoveredSlot.hasItem()) return;

        Player player = Minecraft.getInstance().player;
        if (player == null || this.hoveredSlot.container != player.getInventory()) return;

        ClientPlayNetworking.send(new ToggleItemLockC2S(this.hoveredSlot.getContainerSlot()));
        cir.setReturnValue(true); //гасим обычный клик - не берём и не кладём предмет
    }

}