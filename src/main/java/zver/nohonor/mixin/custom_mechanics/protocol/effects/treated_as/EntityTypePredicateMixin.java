package zver.nohonor.mixin.custom_mechanics.protocol.effects.treated_as;

import net.minecraft.advancements.predicates.entity.EntityTypePredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zver.nohonor.custom_mechanics.protocol.ProtocolManager;

//Через EntityTypePredicate проходят ВСЕ data-driven проверки типа сущности, в т.ч. Небесная кара и Бич
//членистоногих (и урон, и замедление). Ничего не отменяем: только отвечаем "да" там, где ваниль сказала "нет"
@Mixin(EntityTypePredicate.class)
public abstract class EntityTypePredicateMixin {

    @Inject(method = "matches(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;)Z",
            at = @At("RETURN"), cancellable = true)
    private void nohonor$matchTreatedAs(Entity entity, ServerLevel level, Vec3 position,
                                        CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && entity instanceof ServerPlayer player
                && ProtocolManager.isTreatedAs(player, ((EntityTypePredicate) (Object) this).types())) {
            cir.setReturnValue(true);
        }
    }

}