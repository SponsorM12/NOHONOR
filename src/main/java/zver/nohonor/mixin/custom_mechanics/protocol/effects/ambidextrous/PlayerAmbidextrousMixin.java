package zver.nohonor.mixin.custom_mechanics.protocol.effects.ambidextrous;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zver.nohonor.custom_mechanics.protocol.OffhandAttackManager;

@Mixin(Player.class)
public abstract class PlayerAmbidextrousMixin {

    //AMBIDEXTROUS: ПКМ по сущности. Клиент шлёт пакет Interact сначала для основной руки, затем для второй.
    //Если вторая рука с сущностью не взаимодействовала (результат не "потрачено") - применения на этой цели у неё нет,
    //и OffhandAttackManager решает, бить ли ей (пустая рука - сразу, непустая - после проверки UseItem)
    @Inject(method = "interactOn", at = @At("RETURN"))
    private void nohonor$offhandInteractPass(Entity entity, InteractionHand hand, Vec3 location,
                                             CallbackInfoReturnable<InteractionResult> cir) {
        if (hand == InteractionHand.OFF_HAND
                && (Object) this instanceof ServerPlayer player
                && !cir.getReturnValue().consumesAction()) {
            OffhandAttackManager.onOffhandInteractPass(player, entity);
        }
    }

}