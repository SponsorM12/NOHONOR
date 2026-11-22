package zver.nohonor.protocol.effect.custom;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import zver.nohonor.protocol.effect.ImmunityProtocolEffect;

import java.util.List;

//Slowness Immunity: на игрока нельзя наложить ванильное Замедление (MobEffects.SLOWNESS).
//Новое Замедление не накладывается, уже висящее снимается в течение тика.
//Это именно эффект зелья: замедление от паутины, мёда, рыхлого снега, приседания и т.п. остаётся.
//Параметров нет.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"slowness_immunity"}]}]
public class SlownessImmunityProtocolEffect extends ImmunityProtocolEffect {

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.slowness_immunity.desc";
    }

    @Override
    protected List<Holder<MobEffect>> blockedEffects() {
        return List.of(MobEffects.SLOWNESS);
    }

}
