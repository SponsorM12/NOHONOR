package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Thorns Damage Immunity: игрок не получает урон от шипов и от сладких ягодных кустов.
//Урон отменяется ЦЕЛИКОМ (хук allowIncomingDamage, самое начало hurtServer): нет ни потери здоровья, ни красной вспышки,
//ни отбрасывания, ни окна неуязвимости. Ягодный куст по-прежнему замедляет (это не урон).
//Типы урона: minecraft:thorns и minecraft:sweet_berry_bush.
//Заметка: у ванили тип thorns используют не только чары Шипы, но и шипы Стражей (Guardian) - от них протокол тоже защищает.
//Параметров нет.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"thorns_damage_immunity"}]}]
public class ThornsDamageImmunityProtocolEffect implements ProtocolEffect {

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.thorns_damage_immunity.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of();
    }

    @Override
    public boolean allowIncomingDamage(ServerPlayer victim, DamageSource source,
                                       float damage, List<ProtocolEffectEntry> entries) {
        return !(source.is(DamageTypes.THORNS) || source.is(DamageTypes.SWEET_BERRY_BUSH));
    }

}
