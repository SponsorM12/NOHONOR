package zver.nohonor.mixin.custom_mechanics.protocol.effects.ambidextrous;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zver.nohonor.custom_mechanics.protocol.OffhandAttackManager;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeAmbidextrousMixin {

    //AMBIDEXTROUS: результат использования предмета во второй руке (ПКМ).
    //Клиент шлёт UseItem только для НЕпустой руки и только после Interact, который ничего не дал.
    //Если предмету применить нечего (результат PASS: меч, блок, не еда/лук/щит и т.п.) - бьём им
    @Inject(method = "useItem", at = @At("RETURN"))
    private void nohonor$offhandUseResult(ServerPlayer player, Level level, ItemStack stack, InteractionHand hand,
                                          CallbackInfoReturnable<InteractionResult> cir) {
        if (hand == InteractionHand.OFF_HAND) {
            OffhandAttackManager.onOffhandUse(player, cir.getReturnValue());
        }
    }

}