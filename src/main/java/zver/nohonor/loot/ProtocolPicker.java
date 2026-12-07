package zver.nohonor.loot;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import zver.nohonor.protocol.ProtocolRegistration;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

//Выбор протокола для лута. Вся логика вынесена из функции лута (RandomProtocolFunction),
//чтобы её можно было проверять отдельно от Minecraft.
public final class ProtocolPicker {

    private ProtocolPicker() {
    }

    //Случайный протокол с ровно stars звёздами среди протоколов, чей предмет входит в elements
    //(предмет = стихия: protocol_fury, protocol_calm, protocol_freedom ...).
    //Все подходящие протоколы равновероятны.
    //Если таких нет (например, у Свободы пока нет протоколов 3★) - берётся уровень ниже (3 -> 2 -> 1), чтобы вольт не выдал пустышку.
    //Если нет вообще ничего - null (функция лута тогда оставляет заготовку как есть и пишет предупреждение в лог).
    public static ProtocolRegistration pick(Collection<ProtocolRegistration> all, Collection<Item> elements, int stars, RandomSource random) {
        for (int level = stars; level >= 1; level--) {
            List<ProtocolRegistration> candidates = new ArrayList<>();
            for (ProtocolRegistration registration : all) {
                if (registration.stars() == level && elements.contains(registration.item().get())) {
                    candidates.add(registration);
                }
            }
            if (!candidates.isEmpty()) {
                return candidates.get(random.nextInt(candidates.size()));
            }
        }
        return null;
    }

}
