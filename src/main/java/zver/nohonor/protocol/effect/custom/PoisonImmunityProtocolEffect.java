package zver.nohonor.protocol.effect.custom;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import zver.nohonor.protocol.effect.ImmunityProtocolEffect;

import java.util.List;

//Poison Immunity: на игрока нельзя наложить Яд (MobEffects.POISON).
//Новый Яд не накладывается, уже висящий снимается в течение тика.
//Параметров нет. (У Undead иммунитет к Яду - отдельная часть Undead, этот протокол от него не зависит.)
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"poison_immunity"}]}]
public class PoisonImmunityProtocolEffect extends ImmunityProtocolEffect {

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.poison_immunity.desc";
    }

    @Override
    protected List<Holder<MobEffect>> blockedEffects() {
        return List.of(MobEffects.POISON);
    }

}
