package zver.nohonor.protocol.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

//Один "флаг" протокола внутри стака. effectId - строковый ключ в ModProtocols
//(намеренно String, а не Identifier - в этой версии есть риск с Codec/StreamCodec
//у Identifier, который мы нигде в проекте ещё не проверяли; ModProtocols - наш
//собственный реестр, не datapack-расширяемый регистр, так что namespace тут не
//несёт пользы, только лишний риск)
public record ProtocolEffectEntry(String effectId, float value) {

    public static final Codec<ProtocolEffectEntry> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.fieldOf("effect").forGetter(ProtocolEffectEntry::effectId),
                    Codec.FLOAT.optionalFieldOf("value", 0.0f).forGetter(ProtocolEffectEntry::value)
            ).apply(instance, ProtocolEffectEntry::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ProtocolEffectEntry> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ProtocolEffectEntry::effectId,
            ByteBufCodecs.FLOAT, ProtocolEffectEntry::value,
            ProtocolEffectEntry::new);

}