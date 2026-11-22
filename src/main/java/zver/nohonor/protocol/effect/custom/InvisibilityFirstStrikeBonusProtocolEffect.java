package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.CombatUtil;
import zver.nohonor.protocol.effect.util.PlayerState;

import java.util.List;

//Invisibility First Strike Bonus: в невидимости игрок быстрее, а его ПЕРВАЯ атака из невидимости - намного сильнее.
//  1. Пока игрок невидим (эффект Невидимости или любой другой источник): +movement_speed_bonus_percent% к скорости
//     (MOVEMENT_SPEED, ADD_MULTIPLIED_BASE, как у Скорости/Movement Speed Bonus). Обновляется раз в тик.
//  2. Первая атака, нанесённая невидимым игроком, наносит x(1 + first_attack_damage_bonus_percent / 100) урона.
//     "Атака" = ближний удар или снаряд игрока (стрела, трезубец, снежок...); взрывы, огонь, зелья и шипы не считаются.
//     "Первая" расходуется только ПРОШЕДШЕЙ атакой (цель не неуязвима, удар не отбит щитом целиком): промах по неуязвимой цели её не тратит.
//     Заряжается заново, когда игрок перестаёт быть невидимым и снова становится им.
//  3. remove_invisibility_after_attack: после этой первой атаки эффект Невидимости снимается (по умолчанию - да, так решил Max).
//Параметры:
//  movement_speed_bonus_percent       - прибавка к скорости в невидимости, %. По умолчанию 25
//  first_attack_damage_bonus_percent  - прибавка к урону первой атаки, %. По умолчанию 500 (урон x6)
//  remove_invisibility_after_attack   - 1 (по умолчанию): снять Невидимость после первой атаки; 0: оставить
//Если Невидимость остаётся (0), следующие атаки в ту же невидимость уже обычные: усиленная атака одна на каждую невидимость.
//Несколько флагов: скорость складывается, прибавки урона ПЕРЕМНОЖАЮТСЯ, Невидимость снимается, если так хочет хотя бы один флаг.
//Состояние ("первая атака потрачена") привязано к объекту игрока и сбрасывается при снятии протокола и респауне.
//Пример (без снятия невидимости, x3 урона): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"invisibility_first_strike_bonus",params:{first_attack_damage_bonus_percent:200f,remove_invisibility_after_attack:false}}]}]
public class InvisibilityFirstStrikeBonusProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec MOVEMENT_SPEED_BONUS_PERCENT =
            ParamSpec.number("movement_speed_bonus_percent", 25.0f, -100.0f, 1000.0f);
    public static final ParamSpec FIRST_ATTACK_DAMAGE_BONUS_PERCENT =
            ParamSpec.number("first_attack_damage_bonus_percent", 500.0f, -100.0f, 100000.0f);
    public static final ParamSpec REMOVE_INVISIBILITY_AFTER_ATTACK =
            ParamSpec.toggle("remove_invisibility_after_attack", true);

    private static final Slot SPEED = slot(Attributes.MOVEMENT_SPEED, "protocol_invisibility_first_strike_bonus",
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    private static final List<Slot> SLOTS = List.of(SPEED);

    //"Первая атака этой невидимости уже потрачена"
    private static final class State {
        boolean spent;
    }

    private static final PlayerState<State> STATE = new PlayerState<>(State::new);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.invisibility_first_strike_bonus.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(MOVEMENT_SPEED_BONUS_PERCENT, FIRST_ATTACK_DAMAGE_BONUS_PERCENT, REMOVE_INVISIBILITY_AFTER_ATTACK);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of(SPEED.with(player.isInvisible() ? percentSum(entries, MOVEMENT_SPEED_BONUS_PERCENT) : 0.0));
    }

    //Пока игрок виден, следующая невидимость снова получит усиленную первую атаку
    @Override
    public void onTick(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        if (!player.isInvisible()) {
            State state = STATE.peek(player);
            if (state != null) {
                state.spent = false;
            }
        }
    }

    @Override
    public void onUnequipped(ServerPlayer player) {
        STATE.remove(player);
    }

    //Усилена ли сейчас атака: игрок невиден, атака настоящая (не самому себе) и ещё не потрачена
    private static boolean armed(ServerPlayer attacker, LivingEntity victim, DamageSource source) {
        return victim != attacker
                && attacker.isInvisible()
                && CombatUtil.isAttack(attacker, source)
                && !STATE.get(attacker).spent;
    }

    @Override
    public float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                   float damage, List<ProtocolEffectEntry> entries) {
        if (!armed(attacker, victim, source)) {
            return damage;
        }
        for (ProtocolEffectEntry entry : entries) {
            damage *= 1.0f + entry.number(FIRST_ATTACK_DAMAGE_BONUS_PERCENT) / 100.0f;
        }
        return damage;
    }

    //Удар прошёл: усиленная атака потрачена, при необходимости снимаем Невидимость
    @Override
    public void afterDamageDealt(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                 float damage, float dealt, List<ProtocolEffectEntry> entries) {
        if (!armed(attacker, victim, source)) {
            return;
        }
        STATE.get(attacker).spent = true;
        if (ProtocolEffectEntry.anyToggle(entries, REMOVE_INVISIBILITY_AFTER_ATTACK)) {
            attacker.removeEffect(MobEffects.INVISIBILITY);
        }
    }

}
