package zver.nohonor.client.mixin.avatar_layers.custom.bomb;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import zver.nohonor.client.avatar_layers.bomb.BombRenderStateAccessor;

@Mixin(AvatarRenderState.class)
public abstract class BombRenderStateMixin implements BombRenderStateAccessor {

    @Unique
    private int nohonor$bombLevel = 0;

    @Override
    public int nohonor$getBombLevel() {
        return this.nohonor$bombLevel;
    }

    @Override
    public void nohonor$setBombLevel(int level) {
        this.nohonor$bombLevel = level;
    }

}
