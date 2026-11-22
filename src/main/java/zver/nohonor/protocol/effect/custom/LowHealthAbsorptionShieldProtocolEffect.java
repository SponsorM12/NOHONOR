package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.PlayerState;

import java.util.List;

//Low Health Absorption Shield: когда здоровье игрока ПЕРЕСТУПАЕТ порог (опускается до health_threshold_percent % максимума
//или ниже, будучи выше), он получает щит Поглощения (золотые сердца) до max_absorption здоровья.
//"Каждый раз, когда переступает порог": вылечился выше порога и снова упал - щит снова. Перезарядки нет (так решил Max).
//Если золотых сердец уже не меньше щита - ничего не меняется (щит не складывается с имеющимся, а доводит до max_absorption).
//Не срабатывает "задним числом": если протокол надели, зашли в мир или возродились, когда здоровье уже ниже порога -
//щита нет, пока игрок не поднимется выше порога и не переступит его снова.
//Как устроено: пока протокол надет, потолок Поглощения (MAX_ABSORPTION, ADD_VALUE) выше на max_absorption -
//иначе ваниль не даст иметь больше золотых сердец (а 20 из них - это 10 сердец). Остальные источники Поглощения
//(золотое яблоко, эффект) работают как обычно и делят этот потолок.
//Параметры:
//  health_threshold_percent - порог здоровья, % максимума (по умолчанию 25)
//  max_absorption           - размер щита и потолок Поглощения, в единицах здоровья (по умолчанию 20 = 10 сердец)
//Несколько флагов: берутся наибольший порог и наибольший щит (как один общий).
//Пример (порог 40%, щит 12): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"low_health_absorption_shield",params:{health_threshold_percent:40f,max_absorption:12f}}]}]
public class LowHealthAbsorptionShieldProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec HEALTH_THRESHOLD_PERCENT = ParamSpec.number("health_threshold_percent", 25.0f, 0.0f, 100.0f);
    public static final ParamSpec MAX_ABSORPTION = ParamSpec.number("max_absorption", 20.0f, 0.0f, 2048.0f);

    private static final Slot CAPACITY = slot(Attributes.MAX_ABSORPTION, "protocol_low_health_absorption_shield_capacity",
            AttributeModifier.Operation.ADD_VALUE);
    private static final List<Slot> SLOTS = List.of(CAPACITY);

    //Было ли здоровье ниже порога в прошлый тик (на объект игрока). initialized = false: первый тик только запоминает
    private static final PlayerState<State> STATE = new PlayerState<>(State::new);

    private static final class State {
        boolean initialized;
        boolean low;
    }

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.low_health_absorption_shield.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(HEALTH_THRESHOLD_PERCENT, MAX_ABSORPTION);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of(CAPACITY.with(largest(entries, MAX_ABSORPTION)));
    }

    //Протокол стал активным (надели, вошли в мир, возродились): прошлое состояние забываем, первый тик его запишет молча
    @Override
    public void onEquipped(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        STATE.remove(player);
    }

    @Override
    public void onTick(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        float shield = largest(entries, MAX_ABSORPTION);
        float threshold = largest(entries, HEALTH_THRESHOLD_PERCENT) / 100.0f;
        boolean low = player.getHealth() <= player.getMaxHealth() * threshold;

        State state = STATE.get(player);
        boolean crossed = state.initialized && low && !state.low;
        state.initialized = true;
        state.low = low;

        if (crossed && player.getAbsorptionAmount() < shield) {
            player.setAbsorptionAmount(shield);
        }
    }

    private static float largest(List<ProtocolEffectEntry> entries, ParamSpec spec) {
        float best = 0.0f;
        for (ProtocolEffectEntry entry : entries) {
            best = Math.max(best, entry.number(spec));
        }
        return best;
    }

}
