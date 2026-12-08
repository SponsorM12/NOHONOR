
package zver.nohonor.protocol.effect.custom;

import net.minecraft.world.effect.MobEffects;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.PermanentEffectProtocolEffect;

// Permanent Resistance:
// Пока протокол надет, на игроке постоянно висит ванильное Сопротивление.
// После снятия протокола эффект исчезает.
//
// Параметры:
// amplifier - уровень эффекта с нуля.
// 0 = Сопротивление I.
// По умолчанию 0.
//give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"resistance"}]}] 1
public class PermanentResistanceProtocolEffect extends PermanentEffectProtocolEffect {

    public static final ParamSpec AMPLIFIER =
            ParamSpec.number("amplifier", 0.0f, 0.0f, 255.0f);

    public PermanentResistanceProtocolEffect() {
        super(() -> MobEffects.RESISTANCE, AMPLIFIER);
    }

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.permanent_resistance.desc";
    }

}
