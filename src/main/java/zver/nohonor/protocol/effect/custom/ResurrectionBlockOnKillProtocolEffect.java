package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.TotemUse;

import java.util.List;

//Resurrection Block On Kill: если удар владельца был смертельным и у жертвы сработал Тотем бессмертия, жертва получает Блок воскрешения
//(NO_REVIVE) на duration_seconds. Сработавший тотем не отменяется (жертва уже спасена) - блок мешает СЛЕДУЮЩЕМУ тотему.
//"Смертельный удар владельца" - тот, у кого DamageSource.getEntity() это владелец: для стрелы - стрелок, для оружия - тот, кто бьёт.
//Работает против любых существ с тотемом, не только игроков. Иммунитеты к Блоку воскрешения у жертвы действуют как обычно.
//Параметры:
//  duration_seconds - длительность блока в секундах (по умолчанию 30)
//Несколько флагов - блок накладывается по каждому; в итоге у жертвы самый длинный.
//Пример (60 секунд): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"resurrection_block_on_kill",params:{duration_seconds:60f}}]}]
public class ResurrectionBlockOnKillProtocolEffect implements ProtocolEffect {

    public static final ParamSpec DURATION_SECONDS = ParamSpec.number("duration_seconds", 30.0f, 0.0f, 3600.0f);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.resurrection_block_on_kill.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(DURATION_SECONDS);
    }

    @Override
    public void onTotemUsed(ServerPlayer owner, TotemUse use, List<ProtocolEffectEntry> entries) {
        LivingEntity victim = use.user();
        if (victim == owner || use.killingBlow().getEntity() != owner) {
            return;
        }
        for (ProtocolEffectEntry entry : entries) {
            int ticks = Math.round(entry.number(DURATION_SECONDS) * 20.0f);
            if (ticks > 0) {
                victim.addEffect(new MobEffectInstance(ModEffects.NO_REVIVE, ticks, 0), owner);
            }
        }
    }

}
