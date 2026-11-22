package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Airborne Target Damage Bonus: +N% урона по целям, которые не касаются земли.
//Что считается "в воздухе" (решение Max):
//  - в прыжке или в падении - да; на элитрах - да (цель планирует);
//  - в воде - НЕТ, даже если цель при этом на элитрах (вода важнее).
//  Дополнительно (моё уточнение, на случай если не то, что нужно - скажи): не считаются цели, которые едут верхом / в лодке /
//  в вагонетке, и цели, которые лезут по лестнице, лианам и т.п.: они не "в воздухе", хоть игра и не считает их стоящими на земле.
//  Летающие мобы (Фантом, Векс, Алле, Летучая мышь, Блейз...) под правило подпадают: они не касаются земли.
//Параметры:
//  damage_bonus_percent - прибавка к урону, %. По умолчанию 250 (урон x3.5)
//Действует на любой урон игрока (ближний, стрелы и т.д.), кроме урона самому себе. Несколько флагов ПЕРЕМНОЖАЮТСЯ.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"airborne_target_damage_bonus",params:{damage_bonus_percent:100f}}]}]
public class AirborneTargetDamageBonusProtocolEffect implements ProtocolEffect {

    public static final ParamSpec DAMAGE_BONUS_PERCENT =
            ParamSpec.number("damage_bonus_percent", 250.0f, -100.0f, 10000.0f);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.airborne_target_damage_bonus.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(DAMAGE_BONUS_PERCENT);
    }

    //Цель "в воздухе"? (см. описание класса)
    static boolean isAirborne(LivingEntity target) {
        return !target.onGround() && !target.isInWater() && !target.isPassenger() && !target.onClimbable();
    }

    @Override
    public float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                   float damage, List<ProtocolEffectEntry> entries) {
        if (!isAirborne(victim)) {
            return damage;
        }
        for (ProtocolEffectEntry entry : entries) {
            damage *= 1.0f + entry.number(DAMAGE_BONUS_PERCENT) / 100.0f;
        }
        return damage;
    }

}
