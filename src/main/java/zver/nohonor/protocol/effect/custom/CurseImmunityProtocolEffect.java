package zver.nohonor.protocol.effect.custom;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.effect.ImmunityProtocolEffect;

import java.util.List;

//Curse Immunity: на игрока нельзя наложить Проклятие (ModEffects.CURSE, оно запрещает положительные эффекты).
//Новое Проклятие не накладывается, уже висящее снимается в течение тика.
//Параметров нет.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"curse_immunity"}]}]
public class CurseImmunityProtocolEffect extends ImmunityProtocolEffect {

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.curse_immunity.desc";
    }

    @Override
    protected List<Holder<MobEffect>> blockedEffects() {
        return List.of(ModEffects.CURSE);
    }

}
