package zver.nohonor.mixin.custom_mechanics.protocol;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zver.nohonor.custom_mechanics.protocol.ProtocolManager;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerProtocolMixin {

    //ПРОТОКОЛЫ: хуки смерти игрока (Void Curse и т.п.).
    //HEAD метода die: Тотем бессмертия уже НЕ спас игрока (иначе die не вызывался бы),
    //лут ещё не выпал, инвентарь ещё не скопирован новому игроку
    @Inject(method = "die", at = @At("HEAD"))
    private void nohonor$onProtocolDeath(DamageSource source, CallbackInfo ci) {
        ProtocolManager.onPlayerDeath((ServerPlayer) (Object) this, source);
    }

}