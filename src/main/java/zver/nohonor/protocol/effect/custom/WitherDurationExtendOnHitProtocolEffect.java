
package zver.nohonor.protocol.effect.custom;

import net.minecraft.world.effect.MobEffects;
import zver.nohonor.protocol.effect.EffectDurationExtendOnHitProtocolEffect;

public class WitherDurationExtendOnHitProtocolEffect
        extends EffectDurationExtendOnHitProtocolEffect {

    public WitherDurationExtendOnHitProtocolEffect() {
        super(() -> MobEffects.WITHER);
    }

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.wither_duration_extend_on_hit.desc";
    }

}