package zver.nohonor.protocol.effect.custom;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.effect.ImmunityProtocolEffect;

import java.util.List;

//Shatter Immunity: на игрока нельзя наложить Раскол (ModEffects.SHATTER).
//Новый Раскол не накладывается, уже висящий снимается в течение тика (протокол надели позже).
//Параметров нет.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"shatter_immunity"}]}]
public class ShatterImmunityProtocolEffect extends ImmunityProtocolEffect {

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.shatter_immunity.desc";
    }

    @Override
    protected List<Holder<MobEffect>> blockedEffects() {
        return List.of(ModEffects.SHATTER);
    }

}