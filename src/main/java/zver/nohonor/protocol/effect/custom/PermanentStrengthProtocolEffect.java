package zver.nohonor.protocol.effect.custom;

import net.minecraft.world.effect.MobEffects;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.PermanentEffectProtocolEffect;

//Permanent Strength: пока протокол надет, на игроке постоянно висит ванильная Сила (MobEffects.STRENGTH).
//Протокол сняли - эффект пропал. Эффект бессрочный; снятый (молоко, смерть, /effect clear) возвращается в течение тика.
//Своя Сила из зелья работает по правилам ваниля: сильнее и короче - перекрывает нашу на время действия, слабее - наша остаётся.
//Параметры:
//  amplifier      - уровень с нуля, как в ванили: 0 = Сила I, 1 = Сила II (по умолчанию 1)
//  show_particles - показывать частицы (по умолчанию да; для постоянного эффекта удобно поставить false)
//  show_icon      - показывать значок эффекта в интерфейсе (по умолчанию да)
//Несколько флагов: берётся наибольший уровень.
//Пример (Сила III без частиц): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"permanent_strength",params:{amplifier:2f,show_particles:false}}]}]
public class PermanentStrengthProtocolEffect extends PermanentEffectProtocolEffect {

    public static final ParamSpec AMPLIFIER = ParamSpec.number("amplifier", 1.0f, 0.0f, 255.0f);

    public PermanentStrengthProtocolEffect() {
        super(() -> MobEffects.STRENGTH, AMPLIFIER);
    }

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.permanent_strength.desc";
    }

}
