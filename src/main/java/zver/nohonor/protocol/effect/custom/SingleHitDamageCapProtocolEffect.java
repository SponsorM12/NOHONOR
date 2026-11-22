package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Single Hit Damage Cap: один удар не может отнять больше N% максимального здоровья.
//Потолок ставится в самом конце расчёта урона: ПОСЛЕ брони, Сопротивления и чар Защиты и ДО золотых сердец (Поглощения) и Стойкости -
//так решил Max. Поэтому золотые сердца и Стойкость работают уже с урезанным уроном.
//Режет любой урон, который получает игрок за раз (удар, стрела, взрыв, падение, огонь за тик).
//Не режет: урон, пробивающий неуязвимость (/kill, Пустота) и Чистый урон (он обходит всё, что идёт после брони, как и Стойкость).
//Максимальное здоровье берётся актуальное (с протоколами и зельями).
//Параметры:
//  max_health_percent - потолок удара, % максимального здоровья. По умолчанию 30
//Несколько флагов: действует самый низкий потолок.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"single_hit_damage_cap",params:{max_health_percent:20f}}]}]
public class SingleHitDamageCapProtocolEffect implements ProtocolEffect {

    public static final ParamSpec MAX_HEALTH_PERCENT = ParamSpec.number("max_health_percent", 30.0f, 1.0f, 100.0f);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.single_hit_damage_cap.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(MAX_HEALTH_PERCENT);
    }

    @Override
    public float capIncomingDamage(ServerPlayer victim, DamageSource source, float damage,
                                   List<ProtocolEffectEntry> entries) {
        for (ProtocolEffectEntry entry : entries) {
            damage = Math.min(damage, victim.getMaxHealth() * entry.number(MAX_HEALTH_PERCENT) / 100.0f);
        }
        return damage;
    }

}
