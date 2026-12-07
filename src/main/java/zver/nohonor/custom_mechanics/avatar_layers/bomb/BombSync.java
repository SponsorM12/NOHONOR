package zver.nohonor.custom_mechanics.avatar_layers.bomb;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import zver.nohonor.effect.ModEffects;

//Каждый тик сервера приводит синхронизируемое поле игрока (BombData) в соответствие с тем, есть ли на нём эффект Бомба.
//Так поле всегда верное при ЛЮБОМ способе появления и пропажи эффекта: наложили, истёк, взорвался, молоко, /effect clear,
//Тотем, смерть, вход в мир с эффектом в сохранении. Отдельных обработчиков "эффект снят" не нужно.
//Поле меняется только когда значение другое - лишний трафик не создаётся
public final class BombSync {

    private BombSync() {
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                sync(player);
            }
        });
    }

    public static void sync(ServerPlayer player) {
        MobEffectInstance bomb = player.getEffect(ModEffects.BOMB);
        int level = bomb == null ? 0 : bomb.getAmplifier() + 1;
        BombData data = (BombData) player;
        if (data.getBombLevel() != level) {
            data.setBombLevel(level);
        }
    }

}
