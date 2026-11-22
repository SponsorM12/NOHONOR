package zver.nohonor.mixin.custom_mechanics.protocol.effects;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zver.nohonor.custom_mechanics.protocol.LongJumpData;

//ПРЫЖОК В ДЛИНУ: два синхронизируемых числа игрока (блоки дальности) - см. LongJumpData.
//Те же приёмы, что у Стойкости (PlayerTenacityMixin). В NBT не пишутся: сервер пересчитывает их каждый тик по надетым протоколам
@Mixin(Player.class)
public abstract class PlayerLongJumpMixin implements LongJumpData {

    @Unique
    private static final EntityDataAccessor<Float> LONG_JUMP_SPRINT =
            SynchedEntityData.defineId(Player.class, EntityDataSerializers.FLOAT);

    @Unique
    private static final EntityDataAccessor<Float> LONG_JUMP_ALWAYS =
            SynchedEntityData.defineId(Player.class, EntityDataSerializers.FLOAT);

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void nohonor$defineLongJumpData(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(LONG_JUMP_SPRINT, 0f);
        builder.define(LONG_JUMP_ALWAYS, 0f);
    }

    @Override
    public float getLongJumpSprint() {
        Player self = (Player) (Object) this;
        return self.getEntityData().get(LONG_JUMP_SPRINT);
    }

    @Override
    public void setLongJumpSprint(float blocks) {
        Player self = (Player) (Object) this;
        self.getEntityData().set(LONG_JUMP_SPRINT, blocks);
    }

    @Override
    public float getLongJumpAlways() {
        Player self = (Player) (Object) this;
        return self.getEntityData().get(LONG_JUMP_ALWAYS);
    }

    @Override
    public void setLongJumpAlways(float blocks) {
        Player self = (Player) (Object) this;
        self.getEntityData().set(LONG_JUMP_ALWAYS, blocks);
    }

}
