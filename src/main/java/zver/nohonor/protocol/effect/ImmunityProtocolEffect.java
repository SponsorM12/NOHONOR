package zver.nohonor.protocol.effect;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.List;

//База для протоколов-иммунитетов: "на игрока нельзя наложить эффект(ы) X".
//
//Как писать новый иммунитет (5-10 строк):
//  1. descriptionKey()  - ключ описания;
//  2. blockedEffects()  - вернуть List.of(ModEffects.SHATTER) (список собирается при вызове, а не в static-поле:
//                         так класс эффекта не трогает реестр эффектов раньше времени).
//Если нужно "все вредные" или другое правило - переопредели blocks() и removeBlocked() (см. HarmfulEffectImmunityProtocolEffect).
//
//Что делает база за тебя (так же, как Undead):
//  - allowEffect: новый эффект не накладывается (Fabric-событие ServerMobEffectEvents.ALLOW_ADD, оно уже подключено в ProtocolManager);
//  - onTick: эффект, который УЖЕ висел (протокол надели позже, игрок зашёл в мир с эффектом), снимается.
//Параметров у иммунитетов нет: params() пустой, поэтому опечатка в params в /give попадёт в лог.
public abstract class ImmunityProtocolEffect implements ProtocolEffect {

    //Какие эффекты зелий блокирует протокол. Каждый вызов должен возвращать один и тот же список
    protected abstract List<Holder<MobEffect>> blockedEffects();

    //Блокирует ли протокол именно этот экземпляр эффекта. По умолчанию - любой из blockedEffects()
    protected boolean blocks(MobEffectInstance effect) {
        for (Holder<MobEffect> blocked : blockedEffects()) {
            if (effect.is(blocked)) {
                return true;
            }
        }
        return false;
    }

    //Снять с игрока всё, что протокол блокирует и что уже висит на нём
    protected void removeBlocked(ServerPlayer player) {
        for (Holder<MobEffect> blocked : blockedEffects()) {
            if (player.hasEffect(blocked)) {
                player.removeEffect(blocked);
            }
        }
    }

    @Override
    public List<ParamSpec> params() {
        return List.of();
    }

    @Override
    public boolean allowEffect(ServerPlayer player, MobEffectInstance effect, List<ProtocolEffectEntry> entries) {
        return !blocks(effect);
    }

    @Override
    public void onTick(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        removeBlocked(player);
    }

}
