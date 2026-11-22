package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.PermanentEffectProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Shatter Aura: владелец накладывает Раскол на ВСЕХ игроков в радиусе, включая себя.
//Только игроки (мобы не затрагиваются). Живые игроки, не наблюдатели.
//Как работает (ваниль-маяк так же): раз в refresh_ticks тиков протокол ищет игроков в радиусе и накладывает им Раскол
//короткой длительности (refresh_ticks + 20 тиков). Пока игрок в радиусе - эффект постоянно обновляется и не кончается.
//Вышел из радиуса - Раскол остаётся ещё до (refresh_ticks + 20) тиков (по умолчанию до 1.5 с) и сам пропадает.
//Поиск раз в refresh_ticks, а не каждый тик: радиус считается по списку игроков измерения, это дёшево, а 10 тиков
//неотличимы от "всегда". Нужен более резкий край ауры - уменьши refresh_ticks (минимум 1 = проверка каждый тик).
//Расстояние - от ног до ног (как в ванили). С Расколом из зелья ваниль-правила: если у цели уже есть более сильный Раскол,
//он действует как обычно, а аурный возвращается после него; слабый зельный не мешает ауре.
//Иммунитет к Расколу (shatter_immunity) у цели ауру отменяет: ALLOW_ADD не пускает эффект.
//Параметры:
//  radius         - радиус ауры в блоках (по умолчанию 4)
//  amplifier      - уровень Раскола с нуля, как в ванили: 1 = Раскол II (по умолчанию 1)
//  refresh_ticks  - как часто обновлять ауру, в тиках (по умолчанию 10; 20 тиков = 1 секунда)
//  show_particles - показывать частицы Раскола (по умолчанию да)
//  show_icon      - показывать значок (по умолчанию да)
//Несколько флагов - несколько аур, каждая со своими числами (у цели остаётся самый сильный Раскол).
//Пример (радиус 8, Раскол III): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"shatter_aura",params:{radius:8f,amplifier:2f}}]}]
public class ShatterAuraProtocolEffect implements ProtocolEffect {

    public static final ParamSpec RADIUS = ParamSpec.number("radius", 4.0f, 0.0f, 128.0f);
    public static final ParamSpec AMPLIFIER = ParamSpec.number("amplifier", 1.0f, 0.0f, 255.0f);
    public static final ParamSpec REFRESH_TICKS = ParamSpec.number("refresh_ticks", 10.0f, 1.0f, 200.0f);

    //Запас длительности поверх интервала: пропущенный из-за лага такт не обрывает эффект
    private static final int BUFFER_TICKS = 20;

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.shatter_aura.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(RADIUS, AMPLIFIER, REFRESH_TICKS,
                PermanentEffectProtocolEffect.SHOW_PARTICLES, PermanentEffectProtocolEffect.SHOW_ICON);
    }

    @Override
    public void onTick(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        for (ProtocolEffectEntry entry : entries) {
            int refresh = Math.max(1, Math.round(entry.number(REFRESH_TICKS)));
            if (player.tickCount % refresh == 0) {
                pulse(player, level, entry, refresh);
            }
        }
    }

    //Один такт одной ауры: Раскол всем живым игрокам в радиусе (владелец - расстояние 0 - тоже внутри)
    private static void pulse(ServerPlayer owner, ServerLevel level, ProtocolEffectEntry entry, int refresh) {
        double radius = entry.number(RADIUS);
        double radiusSquared = radius * radius;
        int amplifier = Math.round(entry.number(AMPLIFIER));
        int duration = refresh + BUFFER_TICKS;
        boolean particles = entry.toggle(PermanentEffectProtocolEffect.SHOW_PARTICLES);
        boolean icon = entry.toggle(PermanentEffectProtocolEffect.SHOW_ICON);

        //Player, а не ServerPlayer в заголовке цикла: так код не зависит от точного типа списка (List<ServerPlayer> или List<? extends Player>)
        for (Player target : level.players()) {
            if (!target.isAlive() || target.isSpectator() || target.distanceToSqr(owner) > radiusSquared) {
                continue;
            }
            //ambient = true: "аурный" вид эффекта, как у маяка (рамка значка и мелкие частицы)
            target.addEffect(new MobEffectInstance(ModEffects.SHATTER, duration, amplifier, true, particles, icon), owner);
        }
    }

}
