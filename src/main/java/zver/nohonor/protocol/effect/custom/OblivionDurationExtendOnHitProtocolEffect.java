
package zver.nohonor.protocol.effect.custom;

import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.effect.EffectDurationExtendOnHitProtocolEffect;

public class OblivionDurationExtendOnHitProtocolEffect
        extends EffectDurationExtendOnHitProtocolEffect {

    public OblivionDurationExtendOnHitProtocolEffect() {
        super(() -> ModEffects.OBLIVION);
    }

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.oblivion_duration_extend_on_hit.desc";
    }
}
