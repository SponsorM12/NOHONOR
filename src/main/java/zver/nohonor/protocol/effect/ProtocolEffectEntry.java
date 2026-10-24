package zver.nohonor.protocol.effect;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

//Один "флаг" протокола внутри стака. effectId - строковый ключ в ModProtocols
//(намеренно String, а не Identifier - в этой версии есть риск с Codec/StreamCodec
//у Identifier, который мы нигде в проекте ещё не проверяли; ModProtocols - наш
//собственный реестр, не datapack-расширяемый регистр, так что namespace тут не
//несёт пользы, только лишний риск)
//
//  value  - главное число флага (сила: +урон, доля защиты и т.п.). 0 = "не задано": берётся defaultValue эффекта
//  params - необязательные именованные настройки конкретного эффекта: {sunburn:false, min_charge:0.0f}.
//           Ключа нет = у эффекта своё значение по умолчанию (поведение "как без настроек").
//           Переключатели - тоже числа: 0 = выключено, любое другое = включено (в /give можно писать false / true).
//           В отличие от value, в params честный 0 допустим
public record ProtocolEffectEntry(String effectId, float value, Map<String, Float> params) {

    //Сколько params уходит клиенту (хватает с запасом; остальные только на сервере, клиенту они не нужны)
    private static final int MAX_SYNCED_PARAMS = 32;

    public ProtocolEffectEntry {
        //Компонент предмета не должен меняться "на лету" - карта неизменяема
        params = Map.copyOf(params);
    }

    //Флаг без настроек - как раньше
    public ProtocolEffectEntry(String effectId, float value) {
        this(effectId, value, Map.of());
    }

    //Число-настройка из params. Ключа нет - fallback (значение эффекта по умолчанию)
    public float number(String key, float fallback) {
        Float found = this.params.get(key);
        return found != null ? found : fallback;
    }

    //Переключатель из params: 0 = выключен, любое другое число = включён. Ключа нет - fallback
    public boolean toggle(String key, boolean fallback) {
        Float found = this.params.get(key);
        return found != null ? found != 0.0f : fallback;
    }

    //Включён ли переключатель хотя бы у одного из флагов (несколько флагов одного эффекта складываются по ИЛИ)
    public static boolean anyToggle(List<ProtocolEffectEntry> entries, String key, boolean fallback) {
        for (ProtocolEffectEntry entry : entries) {
            if (entry.toggle(key, fallback)) {
                return true;
            }
        }
        return false;
    }

    //Значение настройки: число. В NBT (/give) false/true - это байты 0b/1b, число читает их само;
    //в JSON (датапаки) true/false числом не читаются, поэтому второй вариант - логический
    private static final Codec<Float> PARAM_VALUE = Codec.either(Codec.FLOAT, Codec.BOOL)
            .xmap(either -> either.map(number -> number, bool -> bool ? 1.0f : 0.0f), Either::left);

    public static final Codec<ProtocolEffectEntry> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.fieldOf("effect").forGetter(ProtocolEffectEntry::effectId),
                    Codec.FLOAT.optionalFieldOf("value", 0.0f).forGetter(ProtocolEffectEntry::value),
                    Codec.unboundedMap(Codec.STRING, PARAM_VALUE).optionalFieldOf("params", Map.of())
                            .forGetter(ProtocolEffectEntry::params)
            ).apply(instance, ProtocolEffectEntry::new));

    //По сети params идут списком пар (имя, число): так хватает кодеков, которые уже проверены в проекте
    private record Param(String key, float value) {

        static final StreamCodec<RegistryFriendlyByteBuf, Param> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Param::key,
                ByteBufCodecs.FLOAT, Param::value,
                Param::new);
    }

    private List<Param> paramList() {
        return this.params.entrySet().stream()
                .limit(MAX_SYNCED_PARAMS)
                .map(entry -> new Param(entry.getKey(), entry.getValue()))
                .toList();
    }

    private static Map<String, Float> paramMap(List<Param> list) {
        Map<String, Float> map = new HashMap<>();
        for (Param param : list) {
            map.put(param.key(), param.value());
        }
        return map;
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, ProtocolEffectEntry> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ProtocolEffectEntry::effectId,
            ByteBufCodecs.FLOAT, ProtocolEffectEntry::value,
            Param.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_SYNCED_PARAMS)), ProtocolEffectEntry::paramList,
            (effectId, value, params) -> new ProtocolEffectEntry(effectId, value, paramMap(params)));

}
