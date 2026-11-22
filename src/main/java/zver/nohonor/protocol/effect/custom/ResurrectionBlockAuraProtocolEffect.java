package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.TotemUse;

import java.util.List;

//Resurrection Block Aura: если игрок в радиусе владельца активирует Тотем бессмертия, ВСЕ игроки в этом радиусе, кроме владельца,
//получают Блок воскрешения (NO_REVIVE) на duration_seconds. Сработавшие тотемы не отменяются - блок мешает СЛЕДУЮЩИМ.
//Подробности:
//  - радиус считается от владельца протокола (от ног до ног), и "игрок активировал тотем" тоже проверяется в этом радиусе;
//  - блок получает и сам активировавший (если он не владелец): его тотем уже сработал, а следующий не сработает;
//  - тотем самого владельца тоже запускает ауру: все остальные игроки вокруг получают блок, сам владелец - никогда;
//  - срабатывает на тотемы игроков (не мобов); наблюдатели и мёртвые не затрагиваются;
//  - иммунитеты к Блоку воскрешения (Resurrection Block Immunity, True Immortality) у цели действуют как обычно.
//Параметры:
//  radius           - радиус ауры в блоках (по умолчанию 32)
//  duration_seconds - длительность блока в секундах (по умолчанию 8)
//Несколько флагов - несколько аур, каждая со своими числами.
//Пример (радиус 16, 12 секунд): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"resurrection_block_aura",params:{radius:16f,duration_seconds:12f}}]}]
public class ResurrectionBlockAuraProtocolEffect implements ProtocolEffect {

    public static final ParamSpec RADIUS = ParamSpec.number("radius", 32.0f, 0.0f, 256.0f);
    public static final ParamSpec DURATION_SECONDS = ParamSpec.number("duration_seconds", 8.0f, 0.0f, 3600.0f);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.resurrection_block_aura.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(RADIUS, DURATION_SECONDS);
    }

    @Override
    public void onTotemUsed(ServerPlayer owner, TotemUse use, List<ProtocolEffectEntry> entries) {
        if (!(use.user() instanceof ServerPlayer activator) || !(owner.level() instanceof ServerLevel level)) {
            return;
        }
        for (ProtocolEffectEntry entry : entries) {
            double radius = entry.number(RADIUS);
            double radiusSquared = radius * radius;
            int ticks = Math.round(entry.number(DURATION_SECONDS) * 20.0f);
            if (ticks <= 0 || owner.distanceToSqr(activator) > radiusSquared) {
                continue;
            }
            //Player, а не ServerPlayer в заголовке цикла: так код не зависит от точного типа списка (List<ServerPlayer> или List<? extends Player>)
            for (Player target : level.players()) {
                if (target == owner || !target.isAlive() || target.isSpectator() || target.distanceToSqr(owner) > radiusSquared) {
                    continue;
                }
                target.addEffect(new MobEffectInstance(ModEffects.NO_REVIVE, ticks, 0), owner);
            }
        }
    }

}
