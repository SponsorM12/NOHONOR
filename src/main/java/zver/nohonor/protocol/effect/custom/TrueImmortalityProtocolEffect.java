package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//True Immortality: "тотем без предмета". Когда игрок получает смертельный удар, он забирает здоровье у всех остальных существ
//в радиусе и выживает, если хоть что-то забрал. Тотемы в руках и инвентаре при этом остаются целыми.
//Как забирается здоровье (десять процентов - с КАЖДОГО, поэтому вокруг много народу = можно вылечиться полностью):
//  - донор: любой другой моб (Mob) или игрок (не наблюдатель и не в творческом режиме) в радиусе radius;
//  - у каждого донора забирается steal_percent % его здоровья (см. basis), но здоровье донора не опускается ниже порога
//    minimum_target_health_percent % его максимума и ниже 1 - донора это никогда не убивает;
//  - у тех, у кого здоровья уже не больше порога (30% и меньше), забрать нельзя совсем;
//  - всё забранное становится здоровьем владельца (не больше его максимума). Забрать нечего - эффект не спасает, дальше работают тотемы.
//Здоровье отнимается напрямую (не уроном): броня, поглощение и иммунитеты донора не участвуют, получение лечения владельцем не множится
//(Healing Effectiveness Bonus и Undead Lich Transformation тут не действуют - это не лечение, а перенос).
//При спасении игрок видит анимацию тотема (пустую руку ваниль заменяет значком тотема).
//Не спасает от ударов, пробивающих неуязвимость (/kill, Пустота), и под Блоком воскрешения (NO_REVIVE) - как обычный тотем.
//С Блоком воскрешения: immune_to_resurrection_block = да (по умолчанию) делает владельца невосприимчивым к нему вообще.
//Это спасение тотемом не считается: Auto Totem Equip, Nearby Totem Theft, Resurrection Block On Kill / Aura,
//Totem Effect Amplification и взрыв Death Explosion "после тотема" от него не срабатывают.
//Параметры:
//  radius                        - радиус поиска доноров в блоках (по умолчанию 20)
//  steal_percent                 - сколько процентов забирать у каждого донора (по умолчанию 10)
//  minimum_target_health_percent - порог: у донора с таким процентом максимума здоровья или меньше не забирают (по умолчанию 30)
//  basis                         - от чего считать steal_percent: 0 = от ТЕКУЩЕГО здоровья донора (по умолчанию),
//                                  1 = от его МАКСИМАЛЬНОГО здоровья, 2 = от максимального здоровья владельца
//  immune_to_resurrection_block  - иммунитет владельца к Блоку воскрешения (по умолчанию да)
//Несколько флагов - несколько сборов подряд, каждый со своими числами (пока здоровья не набрано на полный максимум).
//Пример (20% от максимума донора): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"true_immortality",params:{steal_percent:20f,basis:1f}}]}]
public class TrueImmortalityProtocolEffect implements ProtocolEffect {

    public static final ParamSpec RADIUS = ParamSpec.number("radius", 20.0f, 0.0f, 128.0f);
    public static final ParamSpec STEAL_PERCENT = ParamSpec.number("steal_percent", 10.0f, 0.0f, 100.0f);
    public static final ParamSpec MINIMUM_TARGET_HEALTH_PERCENT = ParamSpec.number("minimum_target_health_percent", 30.0f, 0.0f, 100.0f);
    public static final ParamSpec BASIS = ParamSpec.number("basis", 0.0f, 0.0f, 2.0f);
    public static final ParamSpec IMMUNE_TO_RESURRECTION_BLOCK = ParamSpec.toggle("immune_to_resurrection_block", true);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.true_immortality.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(RADIUS, STEAL_PERCENT, MINIMUM_TARGET_HEALTH_PERCENT, BASIS, IMMUNE_TO_RESURRECTION_BLOCK);
    }

    //Смертельный удар: собираем здоровье с окружающих
    @Override
    public boolean preventDeath(ServerPlayer player, DamageSource source, List<ProtocolEffectEntry> entries) {
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        float maxHealth = player.getMaxHealth();
        float gained = 0.0f;
        for (ProtocolEffectEntry entry : entries) {
            gained += drain(player, level, entry);
            if (gained >= maxHealth) {
                break;
            }
        }
        if (gained <= 0.0f) {
            return false;
        }
        player.setHealth(Math.min(maxHealth, gained));
        //Анимация и звук тотема (событие 35): клиент рисует значок тотема, даже если в руках его нет
        level.broadcastEntityEvent(player, (byte) 35);
        return true;
    }

    //Один сбор по одному флагу: возвращает, сколько здоровья забрано у доноров
    private static float drain(ServerPlayer owner, ServerLevel level, ProtocolEffectEntry entry) {
        double radius = entry.number(RADIUS);
        double radiusSquared = radius * radius;
        float stealFraction = entry.number(STEAL_PERCENT) / 100.0f;
        float minimumFraction = entry.number(MINIMUM_TARGET_HEALTH_PERCENT) / 100.0f;
        int basis = Math.round(entry.number(BASIS));

        float gained = 0.0f;
        AABB area = owner.getBoundingBox().inflate(radius);
        for (LivingEntity donor : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (!isDonor(owner, donor) || donor.distanceToSqr(owner) > radiusSquared) {
                continue;
            }
            float health = donor.getHealth();
            float maxHealth = donor.getMaxHealth();
            //Ниже этого здоровья донора не опускаем (и никогда не убиваем: не меньше 1)
            float floor = Math.max(maxHealth * minimumFraction, 1.0f);
            if (health <= floor) {
                continue;
            }
            float base = switch (basis) {
                case 1 -> maxHealth;
                case 2 -> owner.getMaxHealth();
                default -> health;
            };
            float taken = Math.min(base * stealFraction, health - floor);
            if (taken <= 0.0f) {
                continue;
            }
            donor.setHealth(health - taken);
            gained += taken;
        }
        return gained;
    }

    //Донор - другой живой моб или игрок. Стойки для брони, манекены и прочие LivingEntity, не являющиеся мобами, - не доноры
    private static boolean isDonor(ServerPlayer owner, LivingEntity candidate) {
        if (candidate == owner || !candidate.isAlive()) {
            return false;
        }
        if (candidate instanceof Player other) {
            return !other.isSpectator() && !other.isCreative();
        }
        return candidate instanceof Mob;
    }

    //Иммунитет к Блоку воскрешения: новый не накладывается...
    @Override
    public boolean allowEffect(ServerPlayer player, MobEffectInstance effect, List<ProtocolEffectEntry> entries) {
        return !(ProtocolEffectEntry.anyToggle(entries, IMMUNE_TO_RESURRECTION_BLOCK) && effect.is(ModEffects.NO_REVIVE));
    }

    //...а уже висящий (протокол надели позже, игрок зашёл с эффектом) снимается
    @Override
    public void onTick(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        if (ProtocolEffectEntry.anyToggle(entries, IMMUNE_TO_RESURRECTION_BLOCK) && player.hasEffect(ModEffects.NO_REVIVE)) {
            player.removeEffect(ModEffects.NO_REVIVE);
        }
    }

}
