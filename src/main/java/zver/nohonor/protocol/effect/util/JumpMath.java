package zver.nohonor.protocol.effect.util;

//Математика прыжка: перевод "выше на N блоков" в силу прыжка (атрибут JUMP_STRENGTH) и "дальше на N блоков" в горизонтальный толчок.
//
//ВЫСОТА. Прыжок в ваниле: в тик прыжка скорость вверх = JUMP_STRENGTH (0.42), и дальше каждый тик
//  скорость = (скорость - 0.08) * 0.98       (гравитация и сопротивление воздуха)
//Высота прыжка = сумма положительных скоростей. Для 0.42 это 1.2522 блока (то самое известное число).
//Сила и высота связаны НЕ линейно (высота растёт быстрее силы), поэтому "+1 блок" нельзя получить
//простым прибавлением к силе - высота считается численно, а сила подбирается обратно делением пополам.
//
//ДАЛЬНОСТЬ. Горизонтальная скорость в LivingEntity.travelInAir: игрок сначала двигается на всю скорость, потом она умножается
//на трение. В тик прыжка игрок ещё "на земле" (трение блока 0.6 * воздух 0.91 = 0.546), во всех следующих тиках он в воздухе (0.91).
//Значит, толчок v на тике прыжка даёт дальность v * (1 + 0.546 + 0.546*0.91 + 0.546*0.91^2 + ...) за все тики полёта.
//Число тиков полёта зависит от силы прыжка (flightTicks), поэтому "+N блоков" считается под реальную силу прыжка.
public final class JumpMath {

    //Ванильная сила прыжка (базовое значение атрибута JUMP_STRENGTH у игрока)
    public static final double BASE_STRENGTH = 0.42;

    //Верхняя граница самого атрибута (RangedAttribute JUMP_STRENGTH: 0..32)
    private static final double MAX_STRENGTH = 32.0;

    private static final double GRAVITY = 0.08;
    private static final double DRAG = 0.98;

    //Трение горизонтальной скорости в тик прыжка (блок под ногами 0.6, ванильное значение; воздух 0.91)
    private static final double JUMP_TICK_FRICTION = 0.6 * 0.91;

    //Трение горизонтальной скорости в воздухе
    private static final double AIR_FRICTION = 0.91;

    //Страховка от бесконечного цикла в flightTicks (при силе 32 полёт идёт заметно меньше)
    private static final int MAX_FLIGHT_TICKS = 1000;

    private JumpMath() {
    }

    //Высота прыжка в блоках при данной силе (без эффекта Прыгучести и особых блоков)
    public static double heightOf(double strength) {
        double height = 0.0;
        double velocity = strength;
        //Предел 1000 тиков - страховка от бесконечного цикла; даже сила 32 заканчивает подъём за ~110 тиков
        for (int tick = 0; tick < 1000 && velocity > 0.0; tick++) {
            height += velocity;
            velocity = (velocity - GRAVITY) * DRAG;
        }
        return height;
    }

    //Какая сила даёт прыжок заданной высоты (в блоках). Выше предела атрибута не бывает - вернётся предел
    public static double strengthFor(double height) {
        if (height <= 0.0) {
            return 0.0;
        }
        if (height >= heightOf(MAX_STRENGTH)) {
            return MAX_STRENGTH;
        }
        double low = 0.0;
        double high = MAX_STRENGTH;
        for (int step = 0; step < 60; step++) {
            double middle = (low + high) / 2.0;
            if (heightOf(middle) < height) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return (low + high) / 2.0;
    }

    //Сколько прибавить к JUMP_STRENGTH (ADD_VALUE), чтобы прыжок стал выше ванильного на bonusHeight блоков
    public static double strengthBonus(double bonusHeight) {
        if (bonusHeight <= 0.0) {
            return 0.0;
        }
        return strengthFor(heightOf(BASE_STRENGTH) + bonusHeight) - BASE_STRENGTH;
    }

    //Сколько тиков игрок проводит в воздухе после прыжка с данной начальной вертикальной скоростью (на ровном месте).
    //Тик прыжка - первый; последний тик - тот, в котором игрок возвращается на высоту прыжка (в нём он ещё проходит по горизонтали)
    public static int flightTicks(double launchSpeed) {
        if (launchSpeed <= 0.0) {
            return 1;
        }
        double height = 0.0;
        double velocity = launchSpeed;
        for (int tick = 1; tick <= MAX_FLIGHT_TICKS; tick++) {
            height += velocity;
            if (tick > 1 && height <= 0.0) {
                return tick;
            }
            velocity = (velocity - GRAVITY) * DRAG;
        }
        return MAX_FLIGHT_TICKS;
    }

    //Сколько блоков дальности даёт горизонтальный толчок 1.0 блок/тик, приложенный в тик прыжка, за flightTicks тиков полёта
    public static double distancePerImpulse(int flightTicks) {
        int ticks = Math.max(1, flightTicks);
        return 1.0 + JUMP_TICK_FRICTION * (1.0 - Math.pow(AIR_FRICTION, ticks - 1)) / (1.0 - AIR_FRICTION);
    }

    //Какой горизонтальный толчок (блок/тик) удлиняет прыжок с данной вертикальной скоростью взлёта на blocks блоков
    public static double impulseForDistance(double blocks, double launchSpeed) {
        if (blocks <= 0.0) {
            return 0.0;
        }
        return blocks / distancePerImpulse(flightTicks(launchSpeed));
    }

}
