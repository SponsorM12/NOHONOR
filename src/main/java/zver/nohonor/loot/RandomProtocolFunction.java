package zver.nohonor.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import zver.nohonor.NOHONOR;
import zver.nohonor.protocol.ModProtocols;
import zver.nohonor.protocol.ProtocolRegistration;

import java.util.List;

//Функция лута "nohonor:random_protocol": превращает заготовку в случайный протокол нужной редкости.
//Пример записи в таблице лута (протокол Неистовства, 2 звезды):
//  { "type": "minecraft:item", "name": "nohonor:protocol_fury", "weight": 23,
//    "functions": [ { "function": "nohonor:random_protocol", "stars": 2 } ] }
//  stars    - сколько звёзд у протокола (1-3), обязательное поле;
//  elements - необязательный список предметов-стихий, из которых берётся протокол
//             (["nohonor:protocol_fury", "nohonor:protocol_calm"]). Не указан - стихия берётся у самой заготовки (в примере - Неистовство).
//Все подходящие протоколы равновероятны (см. ProtocolPicker). Регистрация функции - ModLootFunctions.
public class RandomProtocolFunction extends LootItemConditionalFunction {

    public static final MapCodec<RandomProtocolFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
            commonFields(instance).and(instance.group(
                    ExtraCodecs.intRange(1, 3).fieldOf("stars").forGetter(function -> function.stars),
                    BuiltInRegistries.ITEM.byNameCodec().listOf().optionalFieldOf("elements", List.of()).forGetter(function -> function.elements)
            )).apply(instance, RandomProtocolFunction::new));

    private final int stars;
    private final List<Item> elements;

    private RandomProtocolFunction(List<LootItemCondition> predicates, int stars, List<Item> elements) {
        super(predicates);
        this.stars = stars;
        this.elements = elements;
    }

    @Override
    public MapCodec<RandomProtocolFunction> codec() {
        return MAP_CODEC;
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        List<Item> pool = this.elements.isEmpty() ? List.of(stack.getItem()) : this.elements;
        ProtocolRegistration protocol = ProtocolPicker.pick(ModProtocols.all(), pool, this.stars, context.getRandom());
        if (protocol == null) {
            NOHONOR.LOGGER.warn("random_protocol: не нашёл протокол ({} зв.) для {} - заготовка выдана как есть", this.stars, pool);
            return stack;
        }
        return protocol.createStack();
    }

}
