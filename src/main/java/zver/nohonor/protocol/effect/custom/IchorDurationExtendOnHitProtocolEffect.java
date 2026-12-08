
package zver.nohonor.protocol.effect.custom;

import net.minecraft.world.effect.MobEffects;
import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.effect.EffectDurationExtendOnHitProtocolEffect;

public class IchorDurationExtendOnHitProtocolEffect
        extends EffectDurationExtendOnHitProtocolEffect {

    public IchorDurationExtendOnHitProtocolEffect() {

        super(() -> ModEffects.ICHOR);
    }

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.ichor_duration_extend_on_hit.desc";
    }

}