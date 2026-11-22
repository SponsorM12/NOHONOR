package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.TotemUse;

import java.util.List;

//Totem Effect Amplification: когда СВОЙ Тотем бессмертия сработал, игрок вместе с эффектами тотема получает ещё
//Сопротивление (ванильный тотем его не даёт - только Регенерацию, Поглощение и Сопротивление огню) и +absorption_bonus золотых сердец поверх ванильных.
//Хук срабатывает ПОСЛЕ ванильных эффектов тотема (тот очищает все эффекты и накладывает свои), поэтому наше Сопротивление не стирается.
//Как устроено Поглощение: пока протокол надет, потолок Поглощения (MAX_ABSORPTION, ADD_VALUE) выше на absorption_bonus - иначе ваниль
//обрежет золотые сердца до своих 8 (Поглощение II от тотема). Бонус не привязан ко времени: щит держится, пока его не снесут уроном.
//Параметры:
//  resistance_amplifier - уровень Сопротивления с нуля, как в ваниле: 0 = Сопротивление I (по умолчанию 0)
//  resistance_seconds   - длительность Сопротивления в секундах (по умолчанию 45, как у Регенерации тотема; 0 = не давать)
//  absorption_bonus     - прибавка к Поглощению в единицах здоровья (по умолчанию 16 = 8 сердец; 0 = не давать)
//Несколько флагов: Сопротивление накладывается по каждому (в итоге остаётся сильнейшее), Поглощение и его потолок складываются.
//Пример (Сопротивление II на 30 секунд, +10 щита): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"totem_effect_amplification",params:{resistance_amplifier:1f,resistance_seconds:30f,absorption_bonus:10f}}]}]
public class TotemEffectAmplificationProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec RESISTANCE_AMPLIFIER = ParamSpec.number("resistance_amplifier", 0.0f, 0.0f, 255.0f);
    public static final ParamSpec RESISTANCE_SECONDS = ParamSpec.number("resistance_seconds", 45.0f, 0.0f, 3600.0f);
    public static final ParamSpec ABSORPTION_BONUS = ParamSpec.number("absorption_bonus", 16.0f, 0.0f, 2048.0f);

    private static final Slot CAPACITY = slot(Attributes.MAX_ABSORPTION, "protocol_totem_effect_amplification_capacity",
            AttributeModifier.Operation.ADD_VALUE);
    private static final List<Slot> SLOTS = List.of(CAPACITY);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.totem_effect_amplification.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(RESISTANCE_AMPLIFIER, RESISTANCE_SECONDS, ABSORPTION_BONUS);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of(CAPACITY.with(sum(entries, ABSORPTION_BONUS)));
    }

    @Override
    public void onTotemUsed(ServerPlayer owner, TotemUse use, List<ProtocolEffectEntry> entries) {
        if (use.user() != owner) {
            return;
        }
        for (ProtocolEffectEntry entry : entries) {
            int ticks = Math.round(entry.number(RESISTANCE_SECONDS) * 20.0f);
            if (ticks > 0) {
                owner.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, ticks, Math.round(entry.number(RESISTANCE_AMPLIFIER))));
            }
        }
        float bonus = (float) sum(entries, ABSORPTION_BONUS);
        if (bonus > 0.0f) {
            owner.setAbsorptionAmount(owner.getAbsorptionAmount() + bonus);
        }
    }

}
