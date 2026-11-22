package zver.nohonor.custom_mechanics.protocol;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import zver.nohonor.protocol.effect.util.JumpMath;

//Прыжок в длину (протокол Forward Sprint Jump Bonus): в момент прыжка игрока толкает вперёд по ходу его движения.
//Это ЧИСТЫЙ горизонтальный толчок: вертикальная скорость и высота прыжка не меняются ни атрибутом, ни иначе.
//
//Почему на клиенте. Игрока двигает его клиент (сервер лишь проверяет итоговые позиции), и ванильный толчок бега (+0.2)
//тоже часть клиентского LivingEntity.jumpFromGround. Наш толчок прибавляется там же и в тот же тик: без задержки на пинг,
//без откатов и без пакетов. Клиентский миксин LivingEntityLongJumpMixin зовёт onJump только для локального игрока.
//Величину клиенту передаёт сервер через LongJumpData (слоты протоколов на клиенте пусты).
//
//Размер толчка считается так, чтобы прыжок на ровном месте стал длиннее ровно на заданное число БЛОКОВ (JumpMath):
//учитывается реальная сила прыжка (Прыгучесть, Jump Height Bonus, мёд...), поэтому "+3 блока" остаются +3 блока.
//Направление - горизонтальная скорость игрока в момент прыжка (с уже добавленным ванильным толчком бега): бежишь по диагонали -
//толкает по диагонали. Если игрок почти стоит (< MIN_SPEED), направления нет и толчка нет.
public final class LongJumpHandler {

    //Ниже этой горизонтальной скорости (блок/тик) "направления движения" нет: игрок стоит, толкать некуда
    public static final double MIN_SPEED = 0.05;

    //Потолок толчка, блок/тик. Защита от опечатки в params (лишний ноль): сервер откатывает игрока, который за тик проходит
    //слишком много. 3 блока/тик - это около 15 дополнительных блоков дальности при ванильном прыжке
    public static final double MAX_IMPULSE = 3.0;

    private LongJumpHandler() {
    }

    //Сколько блоков дальности протокол добавляет к прыжку прямо сейчас. Спринт игрока клиент знает сам
    public static double bonusBlocks(Player player, LongJumpData data) {
        double blocks = data.getLongJumpAlways();
        if (player.isSprinting()) {
            blocks += data.getLongJumpSprint();
        }
        return Math.max(0.0, blocks);
    }

    //Зовётся ПОСЛЕ ванильного LivingEntity.jumpFromGround: вертикальная скорость и ванильный толчок бега уже выставлены
    public static void onJump(Player player) {
        if (!(player instanceof LongJumpData data)) {
            return;
        }
        double blocks = bonusBlocks(player, data);
        if (blocks <= 0.0) {
            return;
        }
        Vec3 velocity = player.getDeltaMovement();
        //Если сила прыжка <= 1.0E-5, ваниль ничего не делает, но управление всё равно доходит сюда (TAIL). Прыжка тогда не было,
        //а вертикальная скорость на земле не положительна - по ней это и отличаем
        if (velocity.y <= 1.0E-5) {
            return;
        }
        double horizontalSqr = velocity.horizontalDistanceSqr();
        if (horizontalSqr < MIN_SPEED * MIN_SPEED) {
            return;
        }
        double horizontal = Math.sqrt(horizontalSqr);
        //Вертикальная скорость сейчас - это скорость взлёта: по ней считается, сколько тиков игрок пробудет в воздухе
        double impulse = Math.min(MAX_IMPULSE, JumpMath.impulseForDistance(blocks, velocity.y));
        double scale = impulse / horizontal;
        player.setDeltaMovement(velocity.x + velocity.x * scale, velocity.y, velocity.z + velocity.z * scale);
    }

}
