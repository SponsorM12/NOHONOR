package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.CombatUtil;

import java.util.List;

//Armor Penetration: твои атаки игнорируют часть брони цели.
//Как ванильное зачарование Пролом (Breach): броня считается как обычно, а потом снижение урона бронёй ослабляется
//на этот процент (см. ProtocolEffect.armorPenetration, миксин на LivingEntity.getDamageAfterArmorAbsorb).
//Игнорируется именно броня (очки брони и Твёрдость): чары Защиты, Сопротивление и Стойкость цели работают как обычно.
//Действует на атаки игрока: ближний удар и снаряды (стрела, трезубец). Взрывы, огонь и зелья - нет.
//Параметры:
//  armor_penetration_percent - сколько процентов действия брони цели игнорируется. По умолчанию 20
//Несколько флагов (и Pickaxe Damage And Armor Penetration, и Пролом на оружии) объединяются по остаткам:
//20% и 25% дают 1 - 0.8 * 0.75 = 40%, а не 45%.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"armor_penetration",params:{armor_penetration_percent:50f}}]}]
public class ArmorPenetrationProtocolEffect implements ProtocolEffect {

    public static final ParamSpec ARMOR_PENETRATION_PERCENT =
            ParamSpec.number("armor_penetration_percent", 20.0f, 0.0f, 100.0f);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.armor_penetration.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(ARMOR_PENETRATION_PERCENT);
    }

    @Override
    public float armorPenetration(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                  List<ProtocolEffectEntry> entries) {
        if (!CombatUtil.isAttack(attacker, source)) {
            return 0.0f;
        }
        float kept = 1.0f;
        for (ProtocolEffectEntry entry : entries) {
            kept *= 1.0f - entry.number(ARMOR_PENETRATION_PERCENT) / 100.0f;
        }
        return 1.0f - kept;
    }

}
