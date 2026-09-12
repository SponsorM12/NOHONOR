package zver.nohonor.networking;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import zver.nohonor.custom_mechanics.item_lock.ItemLockHandler;
import zver.nohonor.custom_mechanics.quick_stack.QuickStackHandler;
import zver.nohonor.networking.packet.ModPayloadC2S;
import zver.nohonor.networking.packet.QuickStackRequestC2S;
import zver.nohonor.networking.packet.ToggleItemLockC2S;

public class ServerboundPackets {

    public static void handlePayload(ModPayloadC2S payload, ServerPlayNetworking.Context context) {
        //EntityTypes.COW.spawn(context.player().level(), context.player().getOnPos(), EntitySpawnReason.TRIGGERED);

    }

    public static void handleQuickStack(QuickStackRequestC2S payload, ServerPlayNetworking.Context context) {
        QuickStackHandler.perform(context.player());
    }

    public static void handleToggleItemLock(ToggleItemLockC2S payload, ServerPlayNetworking.Context context) {
        ItemLockHandler.toggle(context.player(), payload.slotIndex());
    }

}
