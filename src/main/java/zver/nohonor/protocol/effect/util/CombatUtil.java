package zver.nohonor.protocol.effect.util;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

//Мелкие помощники для протоколов, которые меняют урон
public final class CombatUtil {

    private CombatUtil() {
    }

    //Чем нанесён удар. Берётся у прямого виновника урона (Entity.getWeaponItem):
    //  - ближний удар - предмет в основной руке бьющего (при ударе второй рукой от протокола Ambidextrous руки на время удара
    //    меняются местами, поэтому здесь тоже оружие, которым реально бьют);
    //  - снаряд - предмет, из которого он выпущен (трезубец, лук).
    //Оружия нет (null в ванили) - пустой стак
    public static ItemStack weaponOf(DamageSource source) {
        Entity direct = source.getDirectEntity();
        ItemStack weapon = direct != null ? direct.getWeaponItem() : null;
        return weapon != null ? weapon : ItemStack.EMPTY;
    }

    //Ближний удар самого игрока: прямой виновник урона - он сам (удар рукой или оружием, взмах по площади, рывок Тритона).
    //Стрелы, трезубец в полёте, взрывы сюда не попадают. Урон от шипов исключён: у него виновник тоже "сам носитель шипов"
    public static boolean isMelee(ServerPlayer attacker, DamageSource source) {
        return source.getDirectEntity() == attacker && !source.is(DamageTypes.THORNS);
    }

    //"Атака" игрока: ближний удар или снаряд (стрела, трезубец, снежок и т.п. - ванильный тег is_projectile),
    //выпущенный им. Взрывы, огонь, зелья и шипы не считаются
    public static boolean isAttack(ServerPlayer attacker, DamageSource source) {
        return source.getEntity() == attacker
                && (isMelee(attacker, source) || source.is(DamageTypeTags.IS_PROJECTILE));
    }

}
