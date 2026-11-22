package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.EffectUtil;
import zver.nohonor.protocol.effect.util.PlayerState;

import java.util.List;

//Stationary Healing: если игрок стоит на месте stationary_time_seconds секунд, он начинает лечиться на heal_per_second
//здоровья в секунду (первое лечение - ровно через stationary_time_seconds, дальше раз в секунду, пока стоит).
//"Стоит на месте" = смотрим ТОЛЬКО на позицию (решение Max): можно крутить камерой, копать, бить, использовать предметы,
//сидеть/приседать - лечение идёт. Любой сдвиг (шаг, прыжок, толчок, телепорт, смена измерения) сбрасывает отсчёт.
//Допуск на дрожание: смещение до 0.05 блока от точки отсчёта сдвигом не считается (медленное течение, ползущая платформа
//всё равно рано или поздно выйдет за допуск и сбросит отсчёт, потому что точка отсчёта не "едет" вместе с игроком).
//Отсчёт стартует заново при надевании протокола, входе в мир и респауне.
//Параметры:
//  stationary_time_seconds - сколько секунд стоять до начала лечения (по умолчанию 10)
//  heal_per_second         - сколько здоровья в секунду (по умолчанию 1.0 = пол-сердца)
//Несколько флагов: у каждого свои числа при общем отсчёте неподвижности (лечение суммируется).
//Пример (стоять 3 секунды, лечить по 2 в секунду): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"stationary_healing",params:{stationary_time_seconds:3f,heal_per_second:2f}}]}]
public class StationaryHealingProtocolEffect implements ProtocolEffect {

    public static final ParamSpec STATIONARY_TIME_SECONDS = ParamSpec.number("stationary_time_seconds", 10.0f, 0.0f, 3600.0f);
    public static final ParamSpec HEAL_PER_SECOND = ParamSpec.number("heal_per_second", 1.0f, 0.0f, 1000.0f);

    //Смещение от точки отсчёта, меньше которого игрок "стоит" (в блоках), и его квадрат
    private static final double TOLERANCE = 0.05;
    private static final double TOLERANCE_SQUARED = TOLERANCE * TOLERANCE;

    private static final PlayerState<Stillness> STATE = new PlayerState<>(Stillness::new);

    //Точка отсчёта и сколько тиков игрок от неё не отходил
    private static final class Stillness {
        Level level;
        double x;
        double y;
        double z;
        int ticks;
    }

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.stationary_healing.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(STATIONARY_TIME_SECONDS, HEAL_PER_SECOND);
    }

    @Override
    public void onEquipped(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        STATE.remove(player);
    }

    @Override
    public void onTick(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        Stillness state = STATE.get(player);
        Level level = player.level();
        double dx = player.getX() - state.x;
        double dy = player.getY() - state.y;
        double dz = player.getZ() - state.z;
        if (state.level != level || dx * dx + dy * dy + dz * dz > TOLERANCE_SQUARED) {
            //Сдвинулся (или первый тик): новая точка отсчёта
            state.level = level;
            state.x = player.getX();
            state.y = player.getY();
            state.z = player.getZ();
            state.ticks = 0;
            return;
        }

        state.ticks++;
        float heal = 0.0f;
        for (ProtocolEffectEntry entry : entries) {
            int delay = EffectUtil.ticks(entry.number(STATIONARY_TIME_SECONDS));
            if (state.ticks >= delay && (state.ticks - delay) % 20 == 0) {
                heal += entry.number(HEAL_PER_SECOND);
            }
        }
        if (heal > 0.0f) {
            player.heal(heal);
        }
    }

}
