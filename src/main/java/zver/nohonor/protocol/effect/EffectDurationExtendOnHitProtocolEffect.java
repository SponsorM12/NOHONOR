
package zver.nohonor.protocol.effect;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.function.Supplier;

public abstract class EffectDurationExtendOnHitProtocolEffect implements ProtocolEffect {

    private static final int TARGET_DURATION_TICKS = 18 * 20;

    private final Supplier<Holder<MobEffect>> effectSupplier;

    protected EffectDurationExtendOnHitProtocolEffect(
            Supplier<Holder<MobEffect>> effectSupplier
    ) {
        this.effectSupplier = effectSupplier;
    }

    @Override
    public List<zver.nohonor.protocol.effect.ParamSpec> params() {
        return List.of();
    }

    @Override
    public void afterDamageDealt(
            ServerPlayer attacker,
            LivingEntity victim,
            DamageSource source,
            float damage,
            float dealt,
            List<ProtocolEffectEntry> entries
    ) {
        if (!victim.isAlive()) {
            return;
        }

        Holder<MobEffect> effect = effectSupplier.get();

        MobEffectInstance currentEffect = victim.getEffect(effect);

        if (currentEffect == null) {
            return;
        }

        if (currentEffect.getDuration() >= TARGET_DURATION_TICKS) {
            return;
        }

        MobEffectInstance extendedEffect = new MobEffectInstance(
                effect,
                TARGET_DURATION_TICKS,
                currentEffect.getAmplifier(),
                currentEffect.isAmbient(),
                currentEffect.isVisible(),
                currentEffect.showIcon()
        );

        victim.addEffect(extendedEffect, attacker);
    }
}
