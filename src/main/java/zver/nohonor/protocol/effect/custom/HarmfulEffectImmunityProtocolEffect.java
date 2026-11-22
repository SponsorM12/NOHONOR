package zver.nohonor.protocol.effect.custom;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import zver.nohonor.protocol.effect.ImmunityProtocolEffect;
import zver.nohonor.protocol.effect.util.EffectUtil;

import java.util.List;

//Harmful Effect Immunity: полный иммунитет ко ВСЕМ вредным эффектам.
//"Вредный" = категория эффекта MobEffectCategory.HARMFUL (так решил Max: категория, не тег) - это и ванильные
//(Яд, Иссушение, Слабость, Замедление, Тьма, ...), и модовые (Раскол, Ожог, Проклятие, Разоружение, блок воскрешения, ...).
//Новые вредные эффекты не накладываются, уже висящие снимаются в течение тика (в том числе бессрочные).
//Нейтральные и полезные эффекты не затрагиваются.
//Ограничение: мгновенные эффекты (Мгновенный урон от зелья) не проходят через наложение эффекта
//и этим протоколом не блокируются - это урон, а не эффект на игроке.
//Параметров нет.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"harmful_effect_immunity"}]}]
public class HarmfulEffectImmunityProtocolEffect extends ImmunityProtocolEffect {

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.harmful_effect_immunity.desc";
    }

    //Список не нужен: правило задано категорией (см. blocks)
    @Override
    protected List<Holder<MobEffect>> blockedEffects() {
        return List.of();
    }

    @Override
    protected boolean blocks(MobEffectInstance effect) {
        return EffectUtil.isHarmful(effect);
    }

    @Override
    protected void removeBlocked(ServerPlayer player) {
        for (MobEffectInstance effect : EffectUtil.harmfulEffects(player)) {
            player.removeEffect(effect.getEffect());
        }
    }

}
