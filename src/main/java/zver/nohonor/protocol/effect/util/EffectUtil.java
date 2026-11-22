package zver.nohonor.protocol.effect.util;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;

//Мелкие помощники для протоколов, которые работают с эффектами зелий
public final class EffectUtil {

    //Длительность "бессрочно" (как /effect give @s minecraft:speed infinite). В ваниле это MobEffectInstance.INFINITE_DURATION
    public static final int INFINITE_DURATION = -1;

    private EffectUtil() {
    }

    public static boolean isInfinite(MobEffectInstance effect) {
        return effect.getDuration() == INFINITE_DURATION;
    }

    //"Вредный" = категория эффекта MobEffectCategory.HARMFUL (так решил Max: именно категория, не тег).
    //Сюда попадают и модовые вредные эффекты: Раскол, Ожог, Проклятие, Разоружение и т.д.
    public static boolean isHarmful(MobEffectInstance effect) {
        return effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL;
    }

    //Копия списка вредных эффектов сущности: по ней можно спокойно снимать и менять эффекты,
    //не боясь ConcurrentModificationException (getActiveEffects() отдаёт живую коллекцию)
    public static List<MobEffectInstance> harmfulEffects(LivingEntity entity) {
        List<MobEffectInstance> result = new ArrayList<>();
        for (MobEffectInstance effect : entity.getActiveEffects()) {
            if (isHarmful(effect)) {
                result.add(effect);
            }
        }
        return result;
    }

    //Секунды -> тики (округление до ближайшего, не меньше 0)
    public static int ticks(float seconds) {
        return Math.max(0, Math.round(seconds * 20.0f));
    }

}
