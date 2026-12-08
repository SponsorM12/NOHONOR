
package zver.nohonor.protocol.effect.custom;

import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.effect.EffectDurationExtendOnHitProtocolEffect;

public class ShatterDurationExtendOnHitProtocolEffect
        extends EffectDurationExtendOnHitProtocolEffect {

    public ShatterDurationExtendOnHitProtocolEffect() {
        super(() -> ModEffects.SHATTER);
    }

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.shatter_duration_extend_on_hit.desc";
    }

}