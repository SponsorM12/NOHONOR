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
//  params - необязательные именованные настройки конкретного эффекта: {sunburn:false, bonus_percent:8f, biome_tag:"nohonor:forest_biomes"}.
//           Ключа нет = у эффекта своё значение по умолчанию (поведение "как без настроек").
//           Числа и переключатели лежат в params (переключатель - число: 0 = выключено, любое другое = включено;
//           в /give можно писать false / true). Строки - в texts. В NBT/JSON это ОДИН словарь params:
//           что число, а что строка, определяется по значению, поэтому в /give ничего отдельно писать не нужно.
//           В отличие от value, в params честный 0 допустим
public record ProtocolEffectEntry(String effectId, float value, Map<String, Float> params, Map<String, String> texts) {

    //Сколько params (отдельно чисел и отдельно строк) уходит клиенту.
    //Хватает с запасом; клиент получает ВСЕ настройки стака, иначе в креативе они терялись бы при перекладывании предмета
    private static final int MAX_SYNCED_PARAMS = 32;

    public ProtocolEffectEntry {
        //Компонент предмета не должен меняться "на лету" - карты неизменяемы
        params = Map.copyOf(params);
        texts = Map.copyOf(texts);
    }

    //Флаг без настроек - как раньше
    public ProtocolEffectEntry(String effectId, float value) {
        this(effectId, value, Map.of(), Map.of());
    }

    //Флаг только с числовыми настройками - как раньше
    public ProtocolEffectEntry(String effectId, float value, Map<String, Float> params) {
        this(effectId, value, params, Map.of());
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

    //Строка-настройка из texts. Ключа нет - fallback
    public String text(String key, String fallback) {
        String found = this.texts.get(key);
        return found != null ? found : fallback;
    }

    //То же по описанию параметра: значение по умолчанию и границы берутся из ParamSpec
    public float number(ParamSpec spec) {
        return spec.clamp(number(spec.key(), spec.defaultNumber()));
    }

    public boolean toggle(ParamSpec spec) {
        return toggle(spec.key(), spec.defaultToggle());
    }

    public String text(ParamSpec spec) {
        return text(spec.key(), spec.defaultText());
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

    public static boolean anyToggle(List<ProtocolEffectEntry> entries, ParamSpec spec) {
        return anyToggle(entries, spec.key(), spec.defaultToggle());
    }

    //Значение настройки: число. В NBT (/give) false/true - это байты 0b/1b, число читает их само;
    //в JSON (датапаки) true/false числом не читаются, поэтому второй вариант - логический
    private static final Codec<Float> NUMBER_PARAM = Codec.either(Codec.FLOAT, Codec.BOOL)
            .xmap(either -> either.map(number -> number, bool -> bool ? 1.0f : 0.0f), Either::left);

    //Любая настройка: число/переключатель ИЛИ строка. Число пробуется первым, строка в число не превращается
    private static final Codec<Either<Float, String>> ANY_PARAM = Codec.either(NUMBER_PARAM, Codec.STRING);

    public static final Codec<ProtocolEffectEntry> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.fieldOf("effect").forGetter(ProtocolEffectEntry::effectId),
                    Codec.FLOAT.optionalFieldOf("value", 0.0f).forGetter(ProtocolEffectEntry::value),
                    Codec.unboundedMap(Codec.STRING, ANY_PARAM)
                            .optionalFieldOf("params", Map.<String, Either<Float, String>>of())
                            .forGetter(ProtocolEffectEntry::mergedParams)
            ).apply(instance, ProtocolEffectEntry::fromMerged));

    //Числа и строки одним словарём - так они лежат в NBT/JSON
    private Map<String, Either<Float, String>> mergedParams() {
        Map<String, Either<Float, String>> merged = new HashMap<>();
        this.params.forEach((key, number) -> merged.put(key, Either.left(number)));
        this.texts.forEach((key, text) -> merged.put(key, Either.right(text)));
        return merged;
    }

    private static ProtocolEffectEntry fromMerged(String effectId, float value, Map<String, Either<Float, String>> merged) {
        Map<String, Float> numbers = new HashMap<>();
        Map<String, String> strings = new HashMap<>();
        for (Map.Entry<String, Either<Float, String>> parameter : merged.entrySet()) {
            String key = parameter.getKey();
            parameter.getValue()
                    .ifLeft(number -> numbers.put(key, number))
                    .ifRight(text -> strings.put(key, text));
        }
        return new ProtocolEffectEntry(effectId, value, numbers, strings);
    }

    //По сети настройки идут списками пар (имя, значение): так хватает кодеков, которые уже проверены в проекте
    private record Param(String key, float value) {

        static final StreamCodec<RegistryFriendlyByteBuf, Param> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Param::key,
                ByteBufCodecs.FLOAT, Param::value,
                Param::new);
    }

    private record TextParam(String key, String value) {

        static final StreamCodec<RegistryFriendlyByteBuf, TextParam> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, TextParam::key,
                ByteBufCodecs.STRING_UTF8, TextParam::value,
                TextParam::new);
    }

    private List<Param> paramList() {
        return this.params.entrySet().stream()
                .limit(MAX_SYNCED_PARAMS)
                .map(entry -> new Param(entry.getKey(), entry.getValue()))
                .toList();
    }

    private List<TextParam> textList() {
        return this.texts.entrySet().stream()
                .limit(MAX_SYNCED_PARAMS)
                .map(entry -> new TextParam(entry.getKey(), entry.getValue()))
                .toList();
    }

    private static Map<String, Float> paramMap(List<Param> list) {
        Map<String, Float> map = new HashMap<>();
        for (Param param : list) {
            map.put(param.key(), param.value());
        }
        return map;
    }

    private static Map<String, String> textMap(List<TextParam> list) {
        Map<String, String> map = new HashMap<>();
        for (TextParam param : list) {
            map.put(param.key(), param.value());
        }
        return map;
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, ProtocolEffectEntry> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ProtocolEffectEntry::effectId,
            ByteBufCodecs.FLOAT, ProtocolEffectEntry::value,
            Param.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_SYNCED_PARAMS)), ProtocolEffectEntry::paramList,
            TextParam.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_SYNCED_PARAMS)), ProtocolEffectEntry::textList,
            (effectId, value, params, texts) -> new ProtocolEffectEntry(effectId, value, paramMap(params), textMap(texts)));

}
