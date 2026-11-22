package zver.nohonor.protocol.effect.util;

import net.minecraft.server.level.ServerPlayer;

import java.lang.ref.WeakReference;

//Заряд атаки игрока в момент удара (то самое "полоска перезарядки заполнена на N%").
//Зачем это нужно: пока урон доходит до hurtServer, ваниль уже обнулила счётчик перезарядки (Player.attack),
//и узнать "насколько заряжен был удар" снаружи нельзя. Поэтому PlayerAttackChargeMixin запоминает заряд
//в самом начале Player.attack (AttackCharge.begin), а эффекты читают его отсюда (AttackCharge.of).
//Запись действует только для того же игрока и только в тот же игровой тик: старая запись (например, атаку отменили)
//никому не мешает. Для урона НЕ от Player.attack (стрела, трезубец в полёте, взрыв) заряда нет - тогда 1.0 (полный).
//Только серверный поток (как и вся логика протоколов).
public final class AttackCharge {

    private static WeakReference<ServerPlayer> attacker = new WeakReference<>(null);
    private static float charge = 1.0f;
    private static long tick = Long.MIN_VALUE;

    private AttackCharge() {
    }

    //Вызывает PlayerAttackChargeMixin в начале Player.attack
    public static void begin(ServerPlayer player, float chargeNow) {
        attacker = new WeakReference<>(player);
        charge = chargeNow;
        tick = player.level().getGameTime();
    }

    //Заряд удара этого игрока прямо сейчас: 0..1. Вне Player.attack - 1.0
    public static float of(ServerPlayer player) {
        if (attacker.get() != player || tick != player.level().getGameTime()) {
            return 1.0f;
        }
        return charge;
    }

    //Множитель для "плоской" прибавки к урону - так, как ваниль считает базовый урон (и Силу):
    //0.2 + 0.8 * заряд^2. Полный заряд - 1.0 (прибавка целиком), удар "с руки" без заряда - 0.2
    public static float flatFactor(ServerPlayer player) {
        float c = of(player);
        return 0.2f + 0.8f * c * c;
    }

}
