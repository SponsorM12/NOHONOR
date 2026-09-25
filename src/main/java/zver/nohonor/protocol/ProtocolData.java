package zver.nohonor.protocol;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Полное содержимое одного стака Протокола. Категория (нейтральный/стихийный) тут
//НЕ хранится - она определяется тем, НА КАКОМ ИЗ 6 ПРЕДМЕТОВ лежит компонент
//(тег на самом Item), а не содержимым списка - рассинхрон между "что в списке"
//и "какая категория" структурно невозможен
public record ProtocolData(List<ProtocolEffectEntry> effects) {

    public static final ProtocolData EMPTY = new ProtocolData(List.of());

    public static final Codec<ProtocolData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    ProtocolEffectEntry.CODEC.listOf().fieldOf("effects").forGetter(ProtocolData::effects)
            ).apply(instance, ProtocolData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ProtocolData> STREAM_CODEC = StreamCodec.composite(
            ProtocolEffectEntry.STREAM_CODEC.apply(ByteBufCodecs.list(16)), //16 флагов на стак с запасом
            ProtocolData::effects,
            ProtocolData::new);

}