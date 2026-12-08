
package zver.nohonor.protocol.effect.custom;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import zver.nohonor.protocol.effect.ImmunityProtocolEffect;

import java.util.List;

// Fighting Blindly:
// Иммунитет к Ослеплению и Тьме.
//give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"blindness_and_darkness_immunity"}]}] 1
public class BlindnessAndDarknessImmunityProtocolEffect extends ImmunityProtocolEffect {

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.blindness_and_darkness_immunity.desc";
    }

    @Override
    protected List<Holder<MobEffect>> blockedEffects() {
        return List.of(
                MobEffects.BLINDNESS,
                MobEffects.DARKNESS
        );
    }

}
