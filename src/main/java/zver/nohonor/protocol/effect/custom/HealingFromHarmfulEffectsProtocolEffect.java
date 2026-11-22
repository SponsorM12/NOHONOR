package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.EffectUtil;
import zver.nohonor.protocol.effect.util.PlayerState;

import java.util.List;

//Healing From Harmful Effects: пока на игроке висят вредные эффекты, раз в interval_seconds секунд
//  - у КАЖДОГО вредного эффекта длительность сокращается на duration_reduction_seconds секунд
//    (если остаток не больше сокращения - эффект снимается совсем);
//  - игрок лечится на heal_percent % максимального здоровья ЗА КАЖДЫЙ такой эффект (лечение суммируется).
//"Вредный" = категория MobEffectCategory.HARMFUL (решение Max), включая модовые эффекты.
//Отсчёт интервала идёт, пока вредные эффекты есть, и обнуляется, когда их нет: первый такт - через interval_seconds
//после появления первого вредного эффекта.
//Бессрочный вредный эффект не сокращается (нечего сокращать), но лечение за него идёт.
//Ограничение: сокращение заменяет экземпляр эффекта копией с меньшей длительностью - если под ним был спрятан
//более слабый эффект того же вида (так ваниль хранит наложенные друг на друга зелья), он теряется.
//Параметры:
//  interval_seconds           - интервал срабатывания (по умолчанию 5)
//  duration_reduction_seconds - сокращение длительности каждого вредного эффекта (по умолчанию 15)
//  heal_percent               - лечение за один эффект, % максимального здоровья (по умолчанию 5)
//Несколько флагов работают каждый по своим числам и общему отсчёту (эффект усиливается).
//Пример (раз в 2 секунды, -10 с, +10%): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"healing_from_harmful_effects",params:{interval_seconds:2f,duration_reduction_seconds:10f,heal_percent:10f}}]}]
public class HealingFromHarmfulEffectsProtocolEffect implements ProtocolEffect {

    public static final ParamSpec INTERVAL_SECONDS = ParamSpec.number("interval_seconds", 5.0f, 0.05f, 3600.0f);
    public static final ParamSpec DURATION_REDUCTION_SECONDS = ParamSpec.number("duration_reduction_seconds", 15.0f, 0.0f, 100000.0f);
    public static final ParamSpec HEAL_PERCENT = ParamSpec.number("heal_percent", 5.0f, 0.0f, 1000.0f);

    //Сколько тиков вредные эффекты уже висят подряд (на объект игрока)
    private static final PlayerState<int[]> HARMFUL_TICKS = new PlayerState<>(() -> new int[1]);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.healing_from_harmful_effects.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(INTERVAL_SECONDS, DURATION_REDUCTION_SECONDS, HEAL_PERCENT);
    }

    //Протокол стал активным (надели, вошли в мир, возродились): счётчик с прошлого раза не переносим
    @Override
    public void onEquipped(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        HARMFUL_TICKS.remove(player);
    }

    @Override
    public void onTick(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        int[] counter = HARMFUL_TICKS.get(player);
        List<MobEffectInstance> harmful = player.getActiveEffects().isEmpty() ? List.of() : EffectUtil.harmfulEffects(player);
        if (harmful.isEmpty()) {
            counter[0] = 0;
            return;
        }
        counter[0]++;

        for (ProtocolEffectEntry entry : entries) {
            int interval = Math.max(1, EffectUtil.ticks(entry.number(INTERVAL_SECONDS)));
            if (counter[0] % interval != 0) {
                continue;
            }
            pulse(player, harmful, EffectUtil.ticks(entry.number(DURATION_REDUCTION_SECONDS)), entry.number(HEAL_PERCENT));
        }
    }

    //Один такт одного флага. harmful - вредные эффекты на момент начала тика (список-копия)
    private static void pulse(ServerPlayer player, List<MobEffectInstance> harmful, int reductionTicks, float healPercent) {
        int count = 0;
        for (MobEffectInstance effect : harmful) {
            //Прошлый флаг этого же тика мог уже снять эффект
            MobEffectInstance current = player.getEffect(effect.getEffect());
            if (current == null || !EffectUtil.isHarmful(current)) {
                continue;
            }
            count++;
            shorten(player, current, reductionTicks);
        }
        if (count > 0 && healPercent > 0.0f) {
            player.heal(player.getMaxHealth() * healPercent / 100.0f * count);
        }
    }

    private static void shorten(ServerPlayer player, MobEffectInstance effect, int reductionTicks) {
        if (reductionTicks <= 0 || EffectUtil.isInfinite(effect)) {
            return;
        }
        int left = effect.getDuration() - reductionTicks;
        if (left <= 0) {
            player.removeEffect(effect.getEffect());
        } else {
            player.forceAddEffect(new MobEffectInstance(effect.getEffect(), left, effect.getAmplifier(),
                    effect.isAmbient(), effect.isVisible(), effect.showIcon()), null);
        }
    }

}
