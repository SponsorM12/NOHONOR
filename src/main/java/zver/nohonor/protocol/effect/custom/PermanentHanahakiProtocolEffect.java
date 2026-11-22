package zver.nohonor.protocol.effect.custom;

import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.effect.PermanentEffectProtocolEffect;

//Permanent Hanahaki: пока протокол надет, на игроке постоянно висит эффект Ханахаки (ModEffects.HANAHAKI,
//косметический: цветок на аватаре). Протокол сняли - эффект пропал.
//Эффект бессрочный (в интерфейсе значок вместо таймера); если его сняли (молоко, смерть, /effect clear),
//он вернётся в течение тика. Сам по себе Ханахаки уровней не имеет - параметра amplifier нет.
//Параметры (общие для всех "постоянных" протоколов):
//  show_particles - показывать частицы эффекта (по умолчанию да)
//  show_icon      - показывать значок эффекта в интерфейсе (по умолчанию да)
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"permanent_hanahaki"}]}]
public class PermanentHanahakiProtocolEffect extends PermanentEffectProtocolEffect {

    public PermanentHanahakiProtocolEffect() {
        super(() -> ModEffects.HANAHAKI, null);
    }

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.permanent_hanahaki.desc";
    }

}
