package zver.nohonor.mixin.custom_mechanics.protocol.effects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zver.nohonor.custom_mechanics.protocol.ProtocolManager;
import zver.nohonor.protocol.ModProtocols;

//Протокол Inventory Preservation: при смерти игрок сохраняет инвентарь и опыт - как с gamerule keepInventory=true, но только для него.
//Ваниль при смерти читает это правило в двух местах Player: dropEquipment (выбрасывает инвентарь и сжигает предметы с Проклятием утраты)
//и getBaseExperienceReward (шары опыта). Здесь для таких игроков оба места работают так, будто правило включено.
//Сам перенос инвентаря и опыта на нового игрока делает протокол (InventoryPreservationProtocolEffect.onRespawn): ванильное keepInventory
//в ServerPlayer.restoreFrom проверяет настоящее правило, а не наше.
//Void Curse (на смерти очищает инвентарь) главнее: он опустошает инвентарь раньше, сохранять уже нечего.
@Mixin(Player.class)
public abstract class PlayerKeepInventoryMixin {

    @Inject(method = "dropEquipment", at = @At("HEAD"), cancellable = true)
    private void nohonor$keepInventoryDrops(ServerLevel level, CallbackInfo ci) {
        if (this.nohonor$keepsInventory()) {
            ci.cancel();
        }
    }

    @Inject(method = "getBaseExperienceReward", at = @At("HEAD"), cancellable = true)
    private void nohonor$keepInventoryExperience(ServerLevel level, CallbackInfoReturnable<Integer> cir) {
        if (this.nohonor$keepsInventory()) {
            cir.setReturnValue(0);
        }
    }

    @Unique
    private boolean nohonor$keepsInventory() {
        return (Object) this instanceof ServerPlayer player && ProtocolManager.isActive(player, ModProtocols.INVENTORY_PRESERVATION);
    }

}
