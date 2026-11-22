package zver.nohonor.protocol.effect.util;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

//Условия критического удара из ванили (Player.canCriticalAttack, декомпил 26.2):
//  fallDistance > 0 && !onGround && !onClimbable && !isInWater && !isMobilityRestricted && !isPassenger
//  && цель LivingEntity && !isSprinting
//Протоколы, которые дают крит "без прыжка" (airborne_critical_hits, critical_hit_chance_bonus), снимают только требование
//"падать" и запрет спринта. Остальные ванильные запреты (лестница, вода, слепота, езда верхом, цель не живая) остаются.
//Полный заряд атаки (>90%) проверяет сама ваниль: canCriticalAttack вообще не вызывается при слабом ударе
public final class CritRules {

    private CritRules() {
    }

    //Можно ли сделать этот удар критическим, если не учитывать падение и спринт
    public static boolean allowedWithoutJump(ServerPlayer player, Entity target) {
        return target instanceof LivingEntity
                && !player.onClimbable()
                && !player.isInWater()
                && !player.isMobilityRestricted()
                && !player.isPassenger();
    }

}
