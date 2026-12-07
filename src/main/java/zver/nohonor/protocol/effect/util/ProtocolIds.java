package zver.nohonor.protocol.effect.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import zver.nohonor.NOHONOR;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

//Разбор строковых параметров эффектов в id и теги.
//Строка из /give может быть какой угодно, а Identifier.fromNamespaceAndPath на кривом id бросает исключение -
//поэтому формат проверяется заранее, а неверная строка даёт null и ОДНО предупреждение в лог (а не краш и не спам)
public final class ProtocolIds {

    private static final Pattern NAMESPACE = Pattern.compile("[a-z0-9_.-]+");
    private static final Pattern PATH = Pattern.compile("[a-z0-9_./-]+");

    //Разобранные теги биомов: строка -> тег (Optional.empty = строка неверная, уже ругались)
    private static final Map<String, Optional<TagKey<Biome>>> BIOME_TAGS = new ConcurrentHashMap<>();

    private ProtocolIds() {
    }

    //"minecraft:swords" или просто "swords" (без пространства имён = minecraft) -> Identifier.
    //Неверный формат -> null
    public static Identifier parse(String text) {
        String trimmed = text.trim();
        int colon = trimmed.indexOf(':');
        String namespace = colon < 0 ? "minecraft" : trimmed.substring(0, colon);
        String path = colon < 0 ? trimmed : trimmed.substring(colon + 1);
        if (!NAMESPACE.matcher(namespace).matches() || !PATH.matcher(path).matches()) {
            return null;
        }
        return Identifier.fromNamespaceAndPath(namespace, path);
    }

    //Тег биомов из строки: "nohonor:forest_biomes" (решётка в начале допустима: "#minecraft:is_forest").
    //Неверная строка -> null (бонус просто не сработает)
    public static TagKey<Biome> biomeTag(String text) {
        return BIOME_TAGS.computeIfAbsent(text, ProtocolIds::buildBiomeTag).orElse(null);
    }

    private static Optional<TagKey<Biome>> buildBiomeTag(String text) {
        String cleaned = text.startsWith("#") ? text.substring(1) : text;
        Identifier id = parse(cleaned);
        if (id == null) {
            NOHONOR.LOGGER.warn("Protocol param: '{}' is not a valid biome tag id (expected like \"nohonor:forest_biomes\")", text);
            return Optional.empty();
        }
        return Optional.of(TagKey.create(Registries.BIOME, id));
    }

}
