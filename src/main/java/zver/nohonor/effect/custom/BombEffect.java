package zver.nohonor.effect.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import zver.nohonor.effect.ModEffects;

public class BombEffect extends MobEffect {
    //БОМБА - таймер: когда время эффекта выходит, носитель взрывается. Блоки взрыв не трогает (ни разрушения, ни огня),
    //а существа вокруг (и сам носитель) получают урон и отбрасывание, как от обычного взрыва.
    //Сила взрыва = 1.5 за уровень, то есть уровень I = ПОЛОВИНА взрыва крипера (у крипера сила 3), II = 3.0 (целый крипер) и так далее.
    //Таймер - это длительность эффекта: взрыв происходит на последнем тике. Эффект сняли раньше (молоко, /effect clear, Тотем) - взрыва нет.
    //Бессрочная бомба никогда не взрывается.
    //Над головой игрока-носителя крутится модель бомбы (клиентский слой BombLayer, данные - BombData/BombSync)
    public static final float POWER_PER_LEVEL = 1.5f;

    public BombEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    //tickCount для эффекта с конечным временем = сколько тиков ему осталось; 1 - последнее применение перед истечением
    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplifier) {
        return tickCount == 1;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        MobEffectInstance bomb = entity.getEffect(ModEffects.BOMB);
        //Бессрочный эффект получает в tickCount возраст существа (а не остаток времени): взрывать его нельзя
        if (bomb == null || bomb.isInfiniteDuration()) {
            return true;
        }
        //Источник взрыва = null: пострадать должен и сам носитель (с источником-существом ваниль его бы не задела)
        level.explode(null, entity.getX(), entity.getY(0.5D), entity.getZ(),
                POWER_PER_LEVEL * (amplifier + 1), false, Level.ExplosionInteraction.NONE);
        return true;
    }
}
