
package zver.nohonor.protocol.effect.custom;

import net.minecraft.world.effect.MobEffects;
import zver.nohonor.protocol.effect.PermanentEffectProtocolEffect;

// Batman:
// Пока протокол надет, на игроке постоянно висит Ночное Зрение.
// Уровня у этого эффекта нет.
//give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"batman"}]}] 1
public class PermanentNightVisionProtocolEffect extends PermanentEffectProtocolEffect {

    public PermanentNightVisionProtocolEffect() {
        super(() -> MobEffects.NIGHT_VISION, null);
    }

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.permanent_night_vision.desc";
    }

}
