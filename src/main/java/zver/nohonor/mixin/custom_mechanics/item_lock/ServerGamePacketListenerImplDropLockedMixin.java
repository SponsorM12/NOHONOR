package zver.nohonor.mixin.custom_mechanics.item_lock;

import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zver.nohonor.item.ModDataComponents;

//ЛОК ПРЕДМЕТОВ - выброс по Q/Ctrl+Q ВНЕ открытого контейнера (просто гуляя по миру).
//Перехватываем ДО player.drop(...) - на этом этапе предмет ещё полностью на месте
//в инвентаре, отмена здесь ничего не теряет и не удаляет (см. разбор на прошлом шаге)
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplDropLockedMixin {

    @Shadow public ServerPlayer player;

    @Inject(method = "handlePlayerAction", at = @At("HEAD"), cancellable = true)
    private void nohonor$blockDropLockedViaKey(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
        ServerboundPlayerActionPacket.Action action = packet.getAction();
        if (action != ServerboundPlayerActionPacket.Action.DROP_ITEM
                && action != ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS) {
            return;
        }

        ItemStack selected = this.player.getMainHandItem();
        if (!selected.isEmpty() && selected.has(ModDataComponents.LOCKED)) {
            ci.cancel();
        }
    }
}