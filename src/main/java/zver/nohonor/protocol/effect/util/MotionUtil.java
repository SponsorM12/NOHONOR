package zver.nohonor.protocol.effect.util;

import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

//Толчки сущностей для протоколов
public final class MotionUtil {

    private MotionUtil() {
    }

    //Добавляет сущности скорость (блоков за тик). Для игрока-цели скорость сразу отправляется ему на клиент:
    //движение игрока считает его клиент, и без пакета он толчка не заметит. Так толкает ванильная булава (MaceItem.knockback).
    //Для мобов достаточно самого push: он помечает сущность "нужна синхронизация", и сервер сам разошлёт скорость
    public static void push(LivingEntity entity, double x, double y, double z) {
        entity.push(x, y, z);
        if (entity instanceof ServerPlayer player) {
            player.connection.send(new ClientboundSetEntityMotionPacket(player));
        }
    }

}
