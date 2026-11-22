package zver.nohonor.protocol.effect.util;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import zver.nohonor.NOHONOR;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

//Контекст ОДНОГО ближнего удара игрока (Player.attack): кто бьёт, кого бьёт, был ли удар критическим
//и очередь "после удара" - действия, которые нельзя делать посреди удара.
//Заполняет PlayerAttackChargeMixin: begin - в начале Player.attack, setCritical - когда решено, крит это или нет,
//finish - в самом конце Player.attack. Вне удара (стрела, эффект, любой другой урон) контекста нет: isCritical = false.
//
//Зачем очередь "после удара": после урона ваниль ещё отбрасывает цель (спринт, чары) и для цели-ИГРОКА возвращает ей
//прежнюю скорость (Player.causeExtraKnockback: setDeltaMovement(oldMovement)). Всё, что эффект меняет в движении цели
//посреди урона, ваниль затрёт или исказит, поэтому толчки делаются в afterAttack - после всей ванильной обработки удара.
//
//Состояние одно на весь сервер: удар игрока выполняется целиком в одном вызове серверного потока, вложенных ударов нет.
//Контекст привязан к игровому тику (как AttackCharge): оборванный удар не оставляет "висящего" состояния дольше тика.
public final class AttackContext {

    private static WeakReference<ServerPlayer> attacker = new WeakReference<>(null);
    private static WeakReference<Entity> target = new WeakReference<>(null);
    private static boolean active;
    private static boolean critical;
    private static long tick = Long.MIN_VALUE;
    private static final List<Runnable> AFTER_ATTACK = new ArrayList<>();

    private AttackContext() {
    }

    //Начало Player.attack. Старый контекст (и недовыполненная очередь, если прошлый удар прервали) выбрасывается
    public static void begin(ServerPlayer player, Entity victim) {
        AFTER_ATTACK.clear();
        attacker = new WeakReference<>(player);
        target = new WeakReference<>(victim);
        active = true;
        critical = false;
        tick = player.level().getGameTime();
    }

    //Идёт ли сейчас удар этого игрока. Контекст живёт только в тот же игровой тик, в котором начат удар: если удар прервали
    //(другой миксин отменил Player.attack после begin) и finish не вызвался, "висящий" контекст на следующем тике уже не считается
    public static boolean isActive(ServerPlayer player) {
        return active && attacker.get() == player && tick == player.level().getGameTime();
    }

    //Цель текущего удара этого игрока или null, если удара нет
    public static Entity targetOf(ServerPlayer player) {
        return isActive(player) ? target.get() : null;
    }

    //Решено, критический ли текущий удар (ваниль с учётом протоколов)
    public static void setCritical(ServerPlayer player, boolean value) {
        if (isActive(player)) {
            critical = value;
        }
    }

    //Текущий удар этого игрока по ЭТОЙ цели - критический?
    public static boolean isCritical(ServerPlayer player, Entity victim) {
        return isActive(player) && critical && target.get() == victim;
    }

    //Выполнить действие, когда ваниль закончит удар (в конце Player.attack). Вне удара - сразу
    public static void afterAttack(ServerPlayer player, Runnable action) {
        if (isActive(player)) {
            AFTER_ATTACK.add(action);
        } else {
            action.run();
        }
    }

    //Конец Player.attack: контекст закрывается, потом по порядку выполняется очередь "после удара".
    //Ошибка одного действия не мешает остальным и не ломает сам удар - пишется в лог
    public static void finish(ServerPlayer player) {
        if (!isActive(player)) {
            return;
        }
        List<Runnable> actions = new ArrayList<>(AFTER_ATTACK);
        AFTER_ATTACK.clear();
        active = false;
        critical = false;
        target = new WeakReference<>(null);
        for (Runnable action : actions) {
            try {
                action.run();
            } catch (RuntimeException e) {
                NOHONOR.LOGGER.error("Protocol: after-attack action failed", e);
            }
        }
    }

}
