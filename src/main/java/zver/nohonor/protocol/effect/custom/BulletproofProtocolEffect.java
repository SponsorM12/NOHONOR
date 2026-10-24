package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

public class BulletproofProtocolEffect implements ProtocolEffect {

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.bulletproof.desc";
    }

    //value = доля срезаемого урона: 0.5 = -50%. Другое значение можно задать флагом value в /give
    @Override
    public float defaultValue() {
        return 0.5f;
    }

    @Override
    public float modifyIncomingDamage(ServerPlayer victim, DamageSource source,
                                      float damage, List<ProtocolEffectEntry> entries) {
        //"Снаряд" = ванильный тег minecraft:is_projectile (стрелы, трезубец, снаряды мобов, огненные шары...)
        if (!source.is(DamageTypeTags.IS_PROJECTILE)) {
            return damage;
        }
        //Дубликаты перемножаются: два протокола по 50% дают 25% урона,
        //а не неуязвимость, как было бы при сложении
        float multiplier = 1.0f;
        for (ProtocolEffectEntry entry : entries) {
            multiplier *= 1.0f - Mth.clamp(valueOf(entry), 0.0f, 1.0f);
        }
        return damage * multiplier;
    }

}