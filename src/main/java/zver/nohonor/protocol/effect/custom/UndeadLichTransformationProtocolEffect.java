package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.ArrayList;
import java.util.List;

//Undead Lich Transformation ("Лич"): игра считает игрока нежитью, но он не горит на солнце, а урон и лечение у него вдвое слабее.
//Основа - Undead (UndeadProtocolEffect): те же "черты" со своими значениями по умолчанию, их можно переключать в params, как у Undead:
//  smite            (да)  - игра считает игрока нежитью: Небесная кара бьёт по нему
//  drowning         (да)  - иммунитет к утоплению
//  hunger           (да)  - иммунитет к Голоду
//  poison           (да)  - иммунитет к Яду
//  regeneration     (НЕТ) - иммунитет к Регенерации. По умолчанию выключен: Регенерация у Лича работает, но лечит слабее
//  inverted_healing (да)  - Мгновенное исцеление вредит, Мгновенный урон лечит
//  sunburn          (НЕТ) - горение на солнце без шлема. По умолчанию выключено: Лич на солнце не горит
//Одно число управляет сразу двумя вещами - так решил Max:
//  resistance_percent - на сколько "вдвое": 100 (по умолчанию) = получаемый урон И получаемое лечение делятся на 2 (x0.5);
//                       50 = делятся на 1.5 (x0.667); 0 = без изменений. Формула: x 1 / (1 + resistance_percent / 100)
//Урон режется в начале hurtServer (до брони и чар, как у Full Health Damage Reduction) и от ЛЮБЫХ источников, включая Пустоту.
//Лечение режется во всём, что лечит через LivingEntity.heal (Регенерация, еда, золотые яблоки, лечение протоколов).
//Тотем бессмертия: воскрешение (здоровье сразу в 1) не меняется, его Регенерация лечит вдвое слабее.
//Несколько флагов Лича и множители лечения других протоколов (Healing Effectiveness Bonus) перемножаются.
//Пример (нежить, которая не горит на солнце, но получает урон и лечение без изменений): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"undead_lich_transformation",params:{resistance_percent:0f}}]}]
public class UndeadLichTransformationProtocolEffect extends UndeadProtocolEffect {

    public static final ParamSpec RESISTANCE_PERCENT = ParamSpec.number("resistance_percent", 100.0f, 0.0f, 1000.0f);

    private static final ParamSpec SMITE = ParamSpec.toggle(PARAM_SMITE, true);
    private static final ParamSpec DROWNING = ParamSpec.toggle(PARAM_DROWNING, true);
    private static final ParamSpec HUNGER = ParamSpec.toggle(PARAM_HUNGER, true);
    private static final ParamSpec POISON = ParamSpec.toggle(PARAM_POISON, true);
    private static final ParamSpec REGENERATION = ParamSpec.toggle(PARAM_REGENERATION, false);
    private static final ParamSpec INVERTED_HEALING = ParamSpec.toggle(PARAM_INVERTED_HEALING, true);
    private static final ParamSpec SUNBURN = ParamSpec.toggle(PARAM_SUNBURN, false);
    private static final List<ParamSpec> TRAITS =
            List.of(SMITE, DROWNING, HUNGER, POISON, REGENERATION, INVERTED_HEALING, SUNBURN);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.undead_lich_transformation.desc";
    }

    @Override
    public List<ParamSpec> params() {
        List<ParamSpec> all = new ArrayList<>(TRAITS);
        all.add(RESISTANCE_PERCENT);
        return all;
    }

    @Override
    protected boolean defaultOn(String param) {
        for (ParamSpec spec : TRAITS) {
            if (spec.key().equals(param)) {
                return spec.defaultToggle();
            }
        }
        return false;
    }

    //Во сколько раз Лич меняет урон и лечение: 1 / (1 + p/100) для каждого флага
    private static float factor(List<ProtocolEffectEntry> entries) {
        float factor = 1.0f;
        for (ProtocolEffectEntry entry : entries) {
            factor /= 1.0f + entry.number(RESISTANCE_PERCENT) / 100.0f;
        }
        return factor;
    }

    @Override
    public float modifyIncomingDamage(ServerPlayer victim, DamageSource source,
                                      float damage, List<ProtocolEffectEntry> entries) {
        return damage * factor(entries);
    }

    @Override
    public float modifyHealing(ServerPlayer player, float amount, List<ProtocolEffectEntry> entries) {
        return amount * factor(entries);
    }

}
