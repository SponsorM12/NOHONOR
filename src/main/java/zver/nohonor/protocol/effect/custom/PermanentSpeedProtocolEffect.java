package zver.nohonor.protocol.effect.custom;

import net.minecraft.world.effect.MobEffects;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.PermanentEffectProtocolEffect;

//Permanent Speed: пока протокол надет, на игроке постоянно висит ванильная Скорость (MobEffects.SPEED).
//Протокол сняли - эффект пропал. Эффект бессрочный; снятый (молоко, смерть, /effect clear) возвращается в течение тика.
//Своя Скорость из зелья работает по правилам ваниля: сильнее и короче - перекрывает нашу на время действия, слабее - наша остаётся.
//Параметры:
//  amplifier      - уровень с нуля, как в ванили: 0 = Скорость I, 1 = Скорость II (по умолчанию 1)
//  show_particles - показывать частицы (по умолчанию да; для постоянного эффекта удобно поставить false)
//  show_icon      - показывать значок эффекта в интерфейсе (по умолчанию да)
//Несколько флагов: берётся наибольший уровень.
//Пример (Скорость I без частиц): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"permanent_speed",params:{amplifier:0f,show_particles:false}}]}]
public class PermanentSpeedProtocolEffect extends PermanentEffectProtocolEffect {

    public static final ParamSpec AMPLIFIER = ParamSpec.number("amplifier", 1.0f, 0.0f, 255.0f);

    public PermanentSpeedProtocolEffect() {
        super(() -> MobEffects.SPEED, AMPLIFIER);
    }

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.permanent_speed.desc";
    }

}
