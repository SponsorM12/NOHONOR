package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.ItemMatcher;

import java.util.List;

//Axe Critical Damage Bonus: критический удар топором бьёт сильнее, если цель не прикрыта.
//"Не прикрыта" = во ВТОРОЙ руке цели нет щита и Тотема бессмертия (список offhand_blockers).
//Множит КРИТ-множитель ванили (x1.5), как Critical Damage Bonus: при +100% крит-множитель x1.5 становится x3.0.
//Бонусы критов ПЕРЕМНОЖАЮТСЯ с Critical Damage Bonus и Critical Hit Chance Bonus - вместе это очень большой прирост (так и задумано).
//Работает только для критов (прыжок, Airborne Critical Hits, шанс от Critical Hit Chance Bonus) и только когда в руке бьющего
//топор (предмет из списка weapons). Вторая рука цели без щита и тотема - в том числе пустая (моб без предметов, стойка для брони) - бонус есть.
//Параметры:
//  weapons           - подходящие предметы (строка: ID и #теги через запятую). По умолчанию "#minecraft:axes" (все топоры)
//  bonus_percent     - прибавка к крит-множителю, %. По умолчанию 100
//  offhand_blockers  - что во второй руке цели отключает бонус (строка: ID и #теги). По умолчанию "minecraft:shield,minecraft:totem_of_undying"
//Несколько флагов перемножаются.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"axe_critical_damage_bonus",params:{bonus_percent:50f}}]}]
public class AxeCriticalDamageBonusProtocolEffect implements ProtocolEffect {

    public static final ParamSpec WEAPONS = ParamSpec.text("weapons", "#minecraft:axes");
    public static final ParamSpec BONUS_PERCENT = ParamSpec.number("bonus_percent", 100.0f, 0.0f, 1000.0f);
    public static final ParamSpec OFFHAND_BLOCKERS =
            ParamSpec.text("offhand_blockers", "minecraft:shield,minecraft:totem_of_undying");

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.axe_critical_damage_bonus.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(WEAPONS, BONUS_PERCENT, OFFHAND_BLOCKERS);
    }

    @Override
    public float criticalMultiplier(ServerPlayer attacker, Entity target, List<ProtocolEffectEntry> entries) {
        ItemStack weapon = attacker.getWeaponItem();
        ItemStack offhand = target instanceof LivingEntity living ? living.getOffhandItem() : ItemStack.EMPTY;
        float factor = 1.0f;
        for (ProtocolEffectEntry entry : entries) {
            if (ItemMatcher.parse(entry.text(WEAPONS)).matches(weapon)
                    && !ItemMatcher.parse(entry.text(OFFHAND_BLOCKERS)).matches(offhand)) {
                factor *= 1.0f + entry.number(BONUS_PERCENT) / 100.0f;
            }
        }
        return factor;
    }

}
