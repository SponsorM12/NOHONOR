
package zver.nohonor.protocol.effect.custom;

import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.effect.EffectDurationExtendOnHitProtocolEffect;

public class CurseDurationExtendOnHitProtocolEffect
        extends EffectDurationExtendOnHitProtocolEffect {

    public CurseDurationExtendOnHitProtocolEffect() {
        super(() -> ModEffects.CURSE);
    }

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.curse_duration_extend_on_hit.desc";
    }

}