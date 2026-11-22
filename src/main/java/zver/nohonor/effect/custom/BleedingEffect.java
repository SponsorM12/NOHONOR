package zver.nohonor.effect.custom;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class BleedingEffect extends MobEffect {
    //КРОВОТЕЧЕНИЕ - уменьшает эффективность лечения
    public BleedingEffect(MobEffectCategory category, int color) {
        super(category, color);
    }
}