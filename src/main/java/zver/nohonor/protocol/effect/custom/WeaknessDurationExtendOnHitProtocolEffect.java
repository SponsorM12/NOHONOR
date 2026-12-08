
package zver.nohonor.protocol.effect.custom;

import net.minecraft.world.effect.MobEffects;
import zver.nohonor.protocol.effect.EffectDurationExtendOnHitProtocolEffect;

public class WeaknessDurationExtendOnHitProtocolEffect extends EffectDurationExtendOnHitProtocolEffect {

    public WeaknessDurationExtendOnHitProtocolEffect() {
        super(() -> MobEffects.WEAKNESS);
    }

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.weakness_duration_extend_on_hit.desc";
    }

}
