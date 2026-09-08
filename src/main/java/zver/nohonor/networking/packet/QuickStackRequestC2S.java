package zver.nohonor.networking.packet;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import zver.nohonor.NOHONOR;

//Клиент просто просит сервер выполнить Quick Stack - без полей.
//Сервер сам считает инвентарь игрока и ближайшие контейнеры,
//клиенту в этом вопросе не доверяем вообще
public record QuickStackRequestC2S() implements CustomPacketPayload {

    public static final QuickStackRequestC2S INSTANCE = new QuickStackRequestC2S();

    public static final Type<QuickStackRequestC2S> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "quick_stack_request_c2s"));

    public static final StreamCodec<RegistryFriendlyByteBuf, QuickStackRequestC2S> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

}