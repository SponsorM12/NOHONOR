package zver.nohonor.mixin.effect.bomb;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zver.nohonor.custom_mechanics.avatar_layers.bomb.BombData;

@Mixin(Player.class)
public abstract class PlayerBombMixin implements BombData {

    //Синхронизируемое поле игрока: уровень эффекта Бомба (0 - нет). Сервер ставит его через BombSync, клиент читает при отрисовке.
    //Сохранять в NBT не нужно: после загрузки мира BombSync выставит его по эффекту
    @Unique
    private static final EntityDataAccessor<Integer> BOMB_LEVEL =
            SynchedEntityData.defineId(Player.class, EntityDataSerializers.INT);

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void nohonor$defineBombData(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(BOMB_LEVEL, 0);
    }

    @Override
    public int getBombLevel() {
        Player self = (Player) (Object) this;
        return self.getEntityData().get(BOMB_LEVEL);
    }

    @Override
    public void setBombLevel(int level) {
        Player self = (Player) (Object) this;
        self.getEntityData().set(BOMB_LEVEL, level);
    }

}
