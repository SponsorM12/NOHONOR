
package zver.nohonor.protocol.effect.custom;

import net.minecraft.world.effect.MobEffects;
import zver.nohonor.protocol.effect.EffectDurationExtendOnHitProtocolEffect;

public class PoisonDurationExtendOnHitProtocolEffect
        extends EffectDurationExtendOnHitProtocolEffect {

    public PoisonDurationExtendOnHitProtocolEffect() {
        super(() -> MobEffects.POISON);
    }

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.poison_duration_extend_on_hit.desc";
    }
}
