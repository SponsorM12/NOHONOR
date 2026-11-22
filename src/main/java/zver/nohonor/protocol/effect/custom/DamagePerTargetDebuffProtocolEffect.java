package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.EffectUtil;

import java.util.List;

//Damage Per Target Debuff: +N% урона за каждый ВРЕДНЫЙ эффект на цели.
//"Вредный" = категория эффекта MobEffectCategory.HARMFUL (так решил Max): и ванильные (Яд, Слабость, Замедление...),
//и модовые (Раскол, Ожог, Проклятие...). Считается КОЛИЧЕСТВО эффектов, а не их уровни: Яд V - это один дебафф.
//Три дебаффа при 10% = +30% урона (x1.3).
//Параметры:
//  bonus_per_debuff_percent - прибавка за один вредный эффект, %. По умолчанию 10
//Действует на любой урон игрока (ближний, стрелы и т.д.) по любой живой цели, кроме самого игрока.
//Несколько флагов ПЕРЕМНОЖАЮТСЯ (каждый со своим процентом).
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"damage_per_target_debuff",params:{bonus_per_debuff_percent:25f}}]}]
public class DamagePerTargetDebuffProtocolEffect implements ProtocolEffect {

    public static final ParamSpec BONUS_PER_DEBUFF_PERCENT =
            ParamSpec.number("bonus_per_debuff_percent", 10.0f, -100.0f, 10000.0f);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.damage_per_target_debuff.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(BONUS_PER_DEBUFF_PERCENT);
    }

    @Override
    public float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                   float damage, List<ProtocolEffectEntry> entries) {
        int debuffs = 0;
        for (MobEffectInstance effect : victim.getActiveEffects()) {
            if (EffectUtil.isHarmful(effect)) {
                debuffs++;
            }
        }
        if (debuffs == 0) {
            return damage;
        }
        for (ProtocolEffectEntry entry : entries) {
            damage *= 1.0f + debuffs * entry.number(BONUS_PER_DEBUFF_PERCENT) / 100.0f;
        }
        return damage;
    }

}
