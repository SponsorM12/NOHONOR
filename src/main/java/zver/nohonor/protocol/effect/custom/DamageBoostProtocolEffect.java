package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

public class DamageBoostProtocolEffect implements ProtocolEffect {

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.damage_boost.desc";
    }

    //+1 к урону за один флаг, если в /give не указано value
    @Override
    public float defaultValue() {
        return 1.0f;
    }

    @Override
    public float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                   float damage, List<ProtocolEffectEntry> entries) {
        //"Ближний бой" = удар самим игроком, а не снарядом/магией:
        //прямая причина урона совпадает с атакующим (то же условие, что у Nosferatu)
        if (source.getDirectEntity() != attacker) {
            return damage;
        }
        //Все флаги складываются: два протокола +3 и +2 дают +5
        float bonus = 0.0f;
        for (ProtocolEffectEntry entry : entries) {
            bonus += valueOf(entry);
        }
        return damage + bonus;
    }

}