package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.TotemUse;

import java.util.List;

//Death Explosion: при смерти игрок взрывается с силой заряженного крипера. Взрыв:
//  - без огня;
//  - не бьёт и не отбрасывает самого владельца (владелец - источник взрыва, а ваниль не считает урон по источнику);
//  - происходит ДО выпадения вещей (хук onDeath стоит в самом начале ServerPlayer.die), так что вещи взрывом не задеты;
//  - происходит и после срабатывания Тотема бессмертия (в этот момент владелец уже спасён и не страдает от своего взрыва).
//Сила 6 = как у заряженного крипера (радиус 3, удвоенный зарядом).
//Блоки ломаются как от TNT: правило mobGriefing не спрашивается (breaks_blocks=false - взрыв только бьёт существ и отбрасывает их).
//Параметры:
//  power               - сила взрыва (по умолчанию 6; 4 = TNT, 0 = взрыва нет)
//  breaks_blocks       - ломает ли взрыв блоки (по умолчанию да)
//  explode_after_totem - взрываться ли после срабатывания тотема (по умолчанию да)
//Несколько флагов - несколько взрывов подряд, каждый со своими числами.
//Пример (без разрушения блоков): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"death_explosion",params:{breaks_blocks:false}}]}]
public class DeathExplosionProtocolEffect implements ProtocolEffect {

    public static final ParamSpec POWER = ParamSpec.number("power", 6.0f, 0.0f, 64.0f);
    public static final ParamSpec BREAKS_BLOCKS = ParamSpec.toggle("breaks_blocks", true);
    public static final ParamSpec EXPLODE_AFTER_TOTEM = ParamSpec.toggle("explode_after_totem", true);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.death_explosion.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(POWER, BREAKS_BLOCKS, EXPLODE_AFTER_TOTEM);
    }

    //Смерть: инвентарь ещё цел, лут ещё не выпал
    @Override
    public void onDeath(ServerPlayer player, DamageSource source, List<ProtocolEffectEntry> entries) {
        for (ProtocolEffectEntry entry : entries) {
            explode(player, entry);
        }
    }

    //Тотем владельца сработал (чужие тотемы нас не касаются)
    @Override
    public void onTotemUsed(ServerPlayer owner, TotemUse use, List<ProtocolEffectEntry> entries) {
        if (use.user() != owner) {
            return;
        }
        for (ProtocolEffectEntry entry : entries) {
            if (entry.toggle(EXPLODE_AFTER_TOTEM)) {
                explode(owner, entry);
            }
        }
    }

    //Взрыв в точке ног владельца (так же взрывается крипер). source = сам игрок: ваниль исключает источник из списка пострадавших
    private static void explode(ServerPlayer player, ProtocolEffectEntry entry) {
        float power = entry.number(POWER);
        if (power <= 0.0f) {
            return;
        }
        Level.ExplosionInteraction interaction = entry.toggle(BREAKS_BLOCKS)
                ? Level.ExplosionInteraction.TNT
                : Level.ExplosionInteraction.NONE;
        player.level().explode(player, player.getX(), player.getY(), player.getZ(), power, false, interaction);
    }

}
