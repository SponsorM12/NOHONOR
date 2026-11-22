package zver.nohonor.client.mixin.custom_mechanics.protocols;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zver.nohonor.custom_mechanics.protocol.LongJumpHandler;

@Mixin(LivingEntity.class)
public abstract class LivingEntityLongJumpMixin {
    //ПРЫЖОК В ДЛИНУ (Forward Sprint Jump Bonus): толчок вперёд сразу после ванильного прыжка, ТОЛЬКО у локального игрока.
    //Движение игрока считает его клиент, поэтому толчок прибавляется здесь, а не на сервере (подробности - в LongJumpHandler).
    //Player.jumpFromGround не переопределён - прыжок игрока это LivingEntity.jumpFromGround (как и в LivingEntityNoJumpMixin).
    //TAIL, а не RETURN: метод заканчивается одним return. Если Бесприжковость отменила прыжок в HEAD, сюда управление не доходит.
    //Если сила прыжка <= 1.0E-5, ванильное тело ничего не делает, но до TAIL управление всё равно доходит: это проверяет LongJumpHandler
    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void nohonor$longJump(CallbackInfo ci) {
        if ((Object) this instanceof LocalPlayer player) {
            LongJumpHandler.onJump(player);
        }
    }

}
