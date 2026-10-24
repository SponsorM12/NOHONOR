package zver.nohonor.mixin.custom_mechanics.protocol.effects.ambidextrous;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import zver.nohonor.custom_mechanics.protocol.AttackTickerAccess;

@Mixin(LivingEntity.class)
public abstract class LivingEntityAttackTickerMixin implements AttackTickerAccess {

    @Shadow
    protected int attackStrengthTicker;

    @Override
    public int nohonor$getAttackStrengthTicker() {
        return this.attackStrengthTicker;
    }

    @Override
    public void nohonor$setAttackStrengthTicker(int value) {
        this.attackStrengthTicker = value;
    }

}