package zver.nohonor.protocol.effect.custom;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.effect.ImmunityProtocolEffect;

import java.util.List;

//Resurrection Block Immunity: на игрока нельзя наложить блок воскрешения (ModEffects.NO_REVIVE, он отключает Тотем бессмертия).
//Новый эффект не накладывается, уже висящий снимается в течение тика.
//Параметров нет.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"resurrection_block_immunity"}]}]
public class ResurrectionBlockImmunityProtocolEffect extends ImmunityProtocolEffect {

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.resurrection_block_immunity.desc";
    }

    @Override
    protected List<Holder<MobEffect>> blockedEffects() {
        return List.of(ModEffects.NO_REVIVE);
    }

}
