
package zver.nohonor.protocol.effect.custom;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.effect.ImmunityProtocolEffect;

import java.util.List;

// Good Memory:
// Иммунитет к Забвению.
//give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"oblivion_immunity"}]}] 1
public class OblivionImmunityProtocolEffect extends ImmunityProtocolEffect {

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.oblivion_immunity.desc";
    }

    @Override
    protected List<Holder<MobEffect>> blockedEffects() {
        return List.of(ModEffects.OBLIVION);
    }

}
