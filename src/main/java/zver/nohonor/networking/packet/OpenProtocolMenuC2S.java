package zver.nohonor.networking.packet;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import zver.nohonor.NOHONOR;

public record OpenProtocolMenuC2S() implements CustomPacketPayload {

    public static final OpenProtocolMenuC2S INSTANCE = new OpenProtocolMenuC2S();

    public static final Type<OpenProtocolMenuC2S> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "open_protocol_menu_c2s"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenProtocolMenuC2S> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

}