package zver.nohonor.protocol.effect.custom;

import net.minecraft.world.effect.MobEffects;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.PermanentEffectProtocolEffect;

//Permanent Regeneration: пока протокол надет, на игроке постоянно висит ванильная Регенерация (MobEffects.REGENERATION).
//Протокол сняли - эффект пропал. Эффект бессрочный; снятый (молоко, смерть, /effect clear) возвращается в течение тика.
//Своя Регенерация из зелья работает по правилам ваниля: сильнее и короче - перекрывает нашу на время действия, слабее - наша остаётся.
//Лечит как ванильная Регенерация: уровень I - 1 HP (полсердца) раз в 2,5 секунды, II - раз в 1,25 секунды и так далее.
//Вместе с Undead не работает: у Undead по умолчанию включён иммунитет к Регенерации (параметр regeneration). Выключить: params:{regeneration:false} у Undead.
//Параметры:
//  amplifier      - уровень с нуля, как в ванили: 0 = Регенерация I, 1 = Регенерация II (по умолчанию 0)
//  show_particles - показывать частицы (по умолчанию да; для постоянного эффекта удобно поставить false)
//  show_icon      - показывать значок эффекта в интерфейсе (по умолчанию да)
//Несколько флагов: берётся наибольший уровень.
//Пример (Регенерация II без частиц): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"permanent_regeneration",params:{amplifier:1f,show_particles:false}}]}]
public class PermanentRegenerationProtocolEffect extends PermanentEffectProtocolEffect {

    public static final ParamSpec AMPLIFIER = ParamSpec.number("amplifier", 0.0f, 0.0f, 255.0f);

    public PermanentRegenerationProtocolEffect() {
        super(() -> MobEffects.REGENERATION, AMPLIFIER);
    }

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.permanent_regeneration.desc";
    }

}
