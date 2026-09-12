package zver.nohonor.networking.packet;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import zver.nohonor.NOHONOR;

public record ToggleItemLockC2S(int slotIndex) implements CustomPacketPayload {

    public static final Type<ToggleItemLockC2S> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "toggle_item_lock_c2s"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleItemLockC2S> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ToggleItemLockC2S::slotIndex,
            ToggleItemLockC2S::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

}